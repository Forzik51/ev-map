"""Start a disposable local API for Android E2E tests or spatial benchmarks."""
import argparse
import json
import os
from pathlib import Path
import re
import shutil
import signal
import subprocess
import time
import urllib.request

ROOT = Path(__file__).resolve().parents[1]
DEMO_DATABASE = "evmap_demo_test"


def pg_command(name):
    executable = shutil.which(name)
    if not executable and os.name == "nt":
        candidate = Path(r"C:\Program Files\PostgreSQL\17\bin") / (name + ".exe")
        if candidate.exists():
            executable = str(candidate)
    if not executable:
        raise RuntimeError(f"Put PostgreSQL {name} on PATH")
    return executable


def sql(database, port, user, statement):
    result = subprocess.run([pg_command("psql"), "-h", "127.0.0.1", "-p", str(port),
                             "-U", user, "-d", database, "-X", "-w", "-At", "-v", "ON_ERROR_STOP=1", "-c", statement],
                            capture_output=True, text=True, encoding="utf-8", check=True,
                            env={**os.environ, "PGCLIENTENCODING": "UTF8"})
    return result.stdout.strip()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--database", choices=["evmap_e2e_test", "evmap_benchmark", DEMO_DATABASE], required=True)
    parser.add_argument("--port", type=int, default=8080)
    parser.add_argument("--pg-port", type=int, default=5432)
    parser.add_argument("--pg-user", default="reset_test")
    parser.add_argument("--state", type=Path, default=ROOT / "tmp/test-api/state.json")
    parser.add_argument("--reset", action="store_true", help="Replace only the selected disposable local database")
    args = parser.parse_args()
    if not 1024 <= args.port <= 65535 or not 1 <= args.pg_port <= 65535:
        parser.error("Invalid port")
    jars = list((ROOT / "serverApp/build/libs").glob("*.jar"))
    jars = [jar for jar in jars if not jar.name.endswith("-plain.jar")]
    if len(jars) != 1:
        raise RuntimeError("Run serverApp/gradlew bootJar first; expected one executable JAR")
    common = ["-h", "127.0.0.1", "-p", str(args.pg_port), "-U", args.pg_user, "-w"]
    if args.reset:
        subprocess.run([pg_command("dropdb"), *common, "--if-exists", "--force", args.database], check=True)
    demo_exists = args.database == DEMO_DATABASE and sql(
        "postgres", args.pg_port, args.pg_user, f"SELECT 1 FROM pg_database WHERE datname = '{DEMO_DATABASE}'"
    ) == "1"
    if not demo_exists:
        subprocess.run([pg_command("createdb"), *common, args.database], check=True)
    args.state.parent.mkdir(parents=True, exist_ok=True)
    args.state.unlink(missing_ok=True)
    media_root = args.state.parent.resolve() / "media"
    env = os.environ.copy()
    env.update(SPRING_PROFILES_ACTIVE="local", SPRING_FLYWAY_LOCATIONS="classpath:db/migration,classpath:db/baseline",
               SPRING_DATASOURCE_URL=f"jdbc:postgresql://127.0.0.1:{args.pg_port}/{args.database}",
               SPRING_DATASOURCE_USERNAME=args.pg_user, SPRING_DATASOURCE_PASSWORD=os.environ.get("PGPASSWORD", ""),
               APP_MEDIA_ROOT=str(media_root), APP_MIN_CLIENT_VERSION="0",
               APP_JWT_SECRET="disposable-fixture-secret-at-least-32-bytes", MAIL_HOST="127.0.0.1", MAIL_PORT="9",
               APP_PASSWORD_RESET_SECRET="AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
               AUTH_LOGIN_IP_LIMIT="100000", AUTH_LOGIN_ACCOUNT_LIMIT="100000")
    env.pop("SPRING_APPLICATION_JSON", None)
    java = str(Path(env["JAVA_HOME"]) / "bin" / ("java.exe" if os.name == "nt" else "java")) if env.get("JAVA_HOME") else "java"
    base = f"http://127.0.0.1:{args.port}"
    log_name = f"{args.state.stem}.api.log" if args.database == DEMO_DATABASE and args.state.stem != "state" else "api.log"
    with (args.state.parent / log_name).open("w", encoding="utf-8") as log:
        process = subprocess.Popen([java, "-jar", str(jars[0]), "--server.address=127.0.0.1", f"--server.port={args.port}"],
                                   env=env, stdout=log, stderr=subprocess.STDOUT,
                                   creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0))
        try:
            deadline = time.monotonic() + 120
            while time.monotonic() < deadline:
                if process.poll() is not None:
                    raise RuntimeError(f"API exited; inspect {args.state.parent / log_name}")
                try:
                    with urllib.request.urlopen(base + "/health", timeout=2) as response:
                        if response.status == 200:
                            break
                except OSError:
                    pass
                time.sleep(0.5)
            else:
                raise RuntimeError("API did not become ready")
            state = {}
            if args.database != DEMO_DATABASE:
                state = create_fixture(args)
            state.update(baseUrl=base, database=args.database, pgPort=args.pg_port, pgUser=args.pg_user,
                         mediaRoot=str(media_root), pid=process.pid)
            args.state.write_text(json.dumps(state, ensure_ascii=False, indent=2), encoding="utf-8")
            print(f"Ready: {args.state}", flush=True)
            while process.poll() is None:
                time.sleep(1)
            raise RuntimeError(f"API stopped with code {process.returncode}")
        except KeyboardInterrupt:
            pass
        finally:
            process.terminate()
            try:
                process.wait(timeout=20)
            except subprocess.TimeoutExpired:
                process.kill()
                process.wait(timeout=10)


def create_fixture(args):
    fixture = sql(args.database, args.pg_port, args.pg_user, f"""
        SET search_path TO evmap,public;
        INSERT INTO app_user(name,email,username,password_hash,page_description)
        VALUES ('Fixture','fixture@evmap.invalid','fixture-user','{demo_password_hash()}','Disposable test account');
        INSERT INTO location(name,category_id,point)
        SELECT 'E2E Warsaw', MIN(id), ST_SetSRID(ST_MakePoint(21.0122,52.2297),4326) FROM location_category;
        SELECT json_build_object('userId',(SELECT id FROM app_user WHERE username='fixture-user'),
            'locationId',(SELECT id FROM location WHERE name='E2E Warsaw'),
            'categoryId',(SELECT MIN(id) FROM category),
            'categoryName',(SELECT name FROM category ORDER BY id LIMIT 1));
    """)
    state = json.loads(fixture.splitlines()[-1])
    state.update(username="fixture-user", password="EvmapDemo2026!")
    return state


def demo_password_hash():
    demo = (ROOT / "serverApp/scripts/demo.sql").read_text(encoding="utf-8")
    return re.search(r"\$2[aby]\$\d{2}\$[./A-Za-z0-9]{53}", demo).group()


if __name__ == "__main__":
    signal.signal(signal.SIGTERM, lambda *_: (_ for _ in ()).throw(KeyboardInterrupt()))
    main()
