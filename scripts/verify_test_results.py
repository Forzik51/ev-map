"""Fail a required JUnit run when tests failed, were skipped, or never ran."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

totals = dict(tests=0, failures=0, errors=0, skipped=0)
for path in Path(sys.argv[1]).rglob("TEST-*.xml"):
    suite = ET.parse(path).getroot()
    for key in totals:
        totals[key] += int(suite.get(key, "0"))
print(totals)
if totals["tests"] == 0 or any(totals[key] for key in ("failures", "errors", "skipped")):
    raise SystemExit("Required tests must execute without failures or skips")
