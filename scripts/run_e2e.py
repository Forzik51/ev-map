"""Run the Android lifecycle test against a prepared local test_api.py fixture."""
import argparse
import json
import os
from pathlib import Path
import subprocess
import sys
from test_api import ROOT

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--state", type=Path, required=True)
args = parser.parse_args()
state = json.loads(args.state.read_text(encoding="utf-8"))
if state["database"] != "evmap_e2e_test" or not state["baseUrl"].startswith("http://127.0.0.1:"):
    parser.error("Expected a disposable local E2E API")
port = state["baseUrl"].rsplit(":",1)[1]
command = (["cmd", "/c", "gradlew.bat"] if os.name == "nt" else ["bash", "./gradlew"])
command += [":app:connectedDebugAndroidTest", "--console=plain"]
env = os.environ.copy()
env["EVMAP_DEBUG_API_URL"] = f"http://10.0.2.2:{port}/"
prefix = "ORG_GRADLE_PROJECT_android.testInstrumentationRunnerArguments."
env[prefix + "class"] = "com.evmap.mobileapp.e2e.EventLifecycleE2eTest"
env[prefix + "e2e"] = "true"
for name in ("Username","Password","UserId","LocationId","CategoryId","CategoryName"):
    key = name[0].lower()+name[1:]
    env[prefix + "fixture" + name] = str(state[key])
try:
    result = subprocess.run(command,cwd=ROOT/"mobileApp",env=env)
finally:
    # emulator-runner stops the device after this script returns.
    sdk = env.get("ANDROID_HOME") or env.get("ANDROID_SDK_ROOT")
    if not sdk and os.name == "nt":
        sdk = str(Path(env["LOCALAPPDATA"])/"Android/Sdk")
    adb = str(Path(sdk)/"platform-tools"/("adb.exe" if os.name == "nt" else "adb")) if sdk else "adb"
    with (args.state.parent/"logcat.txt").open("w",encoding="utf-8") as log:
        try:
            subprocess.run([adb,"logcat","-d"],stdout=log,stderr=subprocess.STDOUT,timeout=20)
        except (OSError,subprocess.TimeoutExpired):
            pass
if result.returncode:
    raise SystemExit(result.returncode)
raise SystemExit(subprocess.run([sys.executable, str(ROOT/"scripts/verify_test_results.py"),
    str(ROOT/"mobileApp/app/build/outputs/androidTest-results/connected/debug")]).returncode)
