import json
import os
import pathlib
import re
import subprocess
import time
import urllib.error
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
PG = pathlib.Path(r"C:\Program Files\PostgreSQL\17\bin")
BASE = "http://127.0.0.1:18089"
DB = "evmap_audit_api"
DB_ARGS = ["-h", "127.0.0.1", "-p", "15439", "-U", "reset_test"]

def request(method, path, token=None, body=None):
    headers = {"X-Evmap-Client-Version": "2"}
    if token:
        headers["Authorization"] = "Bearer " + token
    data = None
    if body is not None:
        data = json.dumps(body).encode()
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=15) as response:
            status, raw = response.status, response.read()
    except urllib.error.HTTPError as error:
        status, raw = error.code, error.read()
    return status, json.loads(raw) if raw else None

subprocess.run([str(PG / "createdb.exe"), *DB_ARGS, DB], check=True, capture_output=True)
env = os.environ.copy()
env.update({
    "SPRING_PROFILES_ACTIVE": "local",
    "SPRING_DATASOURCE_URL": f"jdbc:postgresql://127.0.0.1:15439/{DB}",
    "SPRING_DATASOURCE_USERNAME": "reset_test",
    "SPRING_DATASOURCE_PASSWORD": "",
    "APP_MEDIA_ROOT": str(ROOT / "tmp" / "code-audit-media"),
    "APP_PASSWORD_RESET_SECRET": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
    "APP_JWT_SECRET": "isolated-code-audit-key-at-least-32-bytes",
    "MAIL_HOST": "127.0.0.1",
    "MAIL_PORT": "9",
    "MAIL_SMTP_AUTH": "false",
    "MAIL_SMTP_STARTTLS": "false",
})
for name in ("SPRING_FLYWAY_LOCATIONS", "SPRING_APPLICATION_JSON"):
    env.pop(name, None)

with (ROOT / "tmp" / "code-audit-api.log").open("w", encoding="utf-8") as log:
    process = subprocess.Popen([
        r"C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot\bin\java.exe",
        "-jar", str(ROOT / "serverApp/build/libs/serverApp-0.0.1-SNAPSHOT.jar"),
        "--server.address=127.0.0.1", "--server.port=18089",
    ], env=env, stdout=log, stderr=subprocess.STDOUT,
        creationflags=subprocess.CREATE_NO_WINDOW)
    try:
        deadline = time.monotonic() + 90
        while time.monotonic() < deadline:
            if process.poll() is not None:
                raise RuntimeError("Audit API exited; inspect tmp/code-audit-api.log")
            try:
                if request("GET", "/health")[0] == 200:
                    break
            except (OSError, urllib.error.URLError):
                pass
            time.sleep(0.5)
        else:
            raise RuntimeError("Audit API startup timed out")

        demo = (ROOT / "serverApp/scripts/demo.sql").read_text(encoding="utf-8")
        password_hash = re.search(r"\$2[aby]\$\d{2}\$[./A-Za-z0-9]{53}", demo).group()
        sql = """INSERT INTO evmap.app_user(name, surname, email, phone, birthdate,
            password_hash, username, page_description) VALUES
            ('Audit A','Fixture','audit_a@example.invalid','+48123456780','1995-04-12',
             '%s','audit_a','Fixture A'),
            ('Audit B','Fixture','audit_b@example.invalid','+48123456781','1996-05-13',
             '%s','audit_b','Fixture B');""" % (password_hash, password_hash)
        subprocess.run([str(PG / "psql.exe"), *DB_ARGS, "-d", DB, "-X", "-v", "ON_ERROR_STOP=1", "-c", sql],
                       check=True, capture_output=True)
        accounts = []
        for username in ("audit_a", "audit_b"):
            status, account = request("POST", "/api/auth/login", body={
                "usernameOrEmail": username, "password": "EvmapDemo2026!"})
            assert status == 200, (status, account)
            accounts.append(account)
        a, b = accounts
        status, profile = request("GET", f"/api/users/{a['userId']}", b["accessToken"])
        report = {"foreign_profile_status": status,
                  "foreign_profile_exposed_fields": [key for key in ("email", "phone", "birthdate") if profile.get(key)]}
        status, users = request("GET", "/api/users", b["accessToken"])
        report.update(all_users_status=status, all_users_count=len(users),
                      all_users_include_contact_data=all("email" in user for user in users))
        status, list_id = request("POST", "/api/lists", a["accessToken"], {"name": "Private audit list"})
        assert status == 201, (status, list_id)
        status, lists = request("GET", "/api/lists", b["accessToken"])
        report.update(all_lists_status=status,
                      foreign_private_list_visible=any(item["id"] == list_id for item in lists))
        status, chat_id = request("POST", f"/api/chats/direct/{b['userId']}", a["accessToken"])
        assert status == 200, (status, chat_id)
        report["direct_chat_peer_delete_status"] = request("DELETE", f"/api/chats/{chat_id}", b["accessToken"])[0]
        report["direct_chat_creator_delete_status"] = request("DELETE", f"/api/chats/{chat_id}", a["accessToken"])[0]
        report["peer_read_after_creator_delete_status"] = request("GET", f"/api/chats/{chat_id}", b["accessToken"])[0]
        report["failed_login_statuses"] = [request("POST", "/api/auth/login", body={
            "usernameOrEmail": "audit_a", "password": "wrong-fixture-password"})[0] for _ in range(8)]
        (ROOT / "tmp" / "code-audit-probe.json").write_text(json.dumps(report, indent=2), encoding="utf-8")
        print(json.dumps(report, indent=2), flush=True)
    finally:
        process.terminate()
        try:
            process.wait(timeout=20)
        except subprocess.TimeoutExpired:
            process.kill()
            process.wait(timeout=10)
