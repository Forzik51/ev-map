"""Deterministic spatial API benchmark; writes only to the disposable evmap_benchmark database."""
import argparse
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
import math
import os
from pathlib import Path
import platform
import subprocess
import time
import urllib.error
import urllib.request
from test_api import ROOT, sql


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--state", type=Path, required=True)
    parser.add_argument("--sizes", default="1000,10000,100000")
    parser.add_argument("--requests", type=int, default=30)
    parser.add_argument("--concurrency", type=int, default=5)
    parser.add_argument("--output", type=Path, default=ROOT / "tmp/benchmark/results.json")
    args = parser.parse_args()
    state = json.loads(args.state.read_text(encoding="utf-8"))
    if state["database"] != "evmap_benchmark" or not state["baseUrl"].startswith("http://127.0.0.1:"):
        parser.error("Only a local evmap_benchmark fixture is allowed")
    sizes = [int(value) for value in args.sizes.split(",")]
    if sizes != sorted(set(sizes)) or not sizes or sizes[0] < 1 or sizes[-1] > 1_000_000:
        parser.error("Sizes must be increasing, distinct and between 1 and 1000000")
    if args.requests < 1 or not 1 <= args.concurrency <= 100:
        parser.error("Invalid request count or concurrency")
    def query(statement):
        return sql(state["database"], state["pgPort"], state["pgUser"], "SET search_path TO evmap,public; " + statement)
    if int(query("SELECT COUNT(*) FROM event;").splitlines()[-1]) != 0:
        parser.error("Benchmark database already has events; restart test_api.py with --reset")
    login = urllib.request.Request(state["baseUrl"] + "/api/auth/login", method="POST",
        headers={"Content-Type":"application/json"}, data=json.dumps({"usernameOrEmail":state["username"],"password":state["password"]}).encode())
    with urllib.request.urlopen(login, timeout=30) as response:
        token = json.load(response)["accessToken"]
    headers = {"Authorization":"Bearer " + token, "X-Evmap-Client-Version":"3"}
    bounds = "minLat=52.20&minLng=20.98&maxLat=52.26&maxLng=21.05"
    paths = {
        "nearby": "/api/map/events/nearby?lat=52.2297&lng=21.0122&radiusMeters=5000&limit=100",
        "bounds": "/api/map/events/bounds?" + bounds + "&limit=100",
        "clusters": "/api/map/events/clusters?" + bounds + "&zoom=10",
        "filtered": "/api/map/events/bounds?" + bounds + f"&limit=100&categoryIds={state['categoryId']}&tags=benchmark",
    }
    def measure(path):
        start = time.perf_counter()
        try:
            with urllib.request.urlopen(urllib.request.Request(state["baseUrl"] + path, headers=headers), timeout=30) as response:
                data = json.load(response)
                if response.status != 200 or not isinstance(data,list) or not data:
                    return (time.perf_counter()-start)*1000, "invalid-or-empty-response"
                return (time.perf_counter()-start)*1000, None
        except (OSError,ValueError) as error:
            return (time.perf_counter()-start)*1000, type(error).__name__
    report = {"environment":{"platform":platform.platform(),"python":platform.python_version(),
              "processor":platform.processor(),"logicalCpus":os.cpu_count(),"warmupRequests":3,
              "postgres":query("SELECT version();").splitlines()[-1],"concurrency":args.concurrency,
              "requestsPerCase":args.requests,"seed":17,"generatedAt":time.strftime("%Y-%m-%dT%H:%M:%SZ",time.gmtime())},"results":[]}
    jar = next(jar for jar in (ROOT/"serverApp/build/libs").glob("*.jar") if not jar.name.endswith("-plain.jar"))
    report["environment"]["jarSha256"] = hashlib.sha256(jar.read_bytes()).hexdigest()
    previous = 0
    args.output.parent.mkdir(parents=True, exist_ok=True)
    failed = False
    for size in sizes:
        query(f"""
            WITH positions AS (
                INSERT INTO location(name,category_id,point)
                SELECT 'Benchmark '||i, (SELECT MIN(id) FROM location_category),
                    ST_SetSRID(ST_MakePoint(21.0122+(((i*17)%1000)-500)*0.0001,
                                          52.2297+(((i*37)%997)-498)*0.0001),4326)
                FROM generate_series({previous+1},{size}) i RETURNING id,name
            )
            INSERT INTO event(name,description,location_id,start_at,end_at,created_at,user_id)
            SELECT name,'Deterministic benchmark fixture',id,TIMESTAMPTZ '2030-01-01 10:00:00Z',
                TIMESTAMPTZ '2030-01-01 12:00:00Z',TIMESTAMPTZ '2026-01-01 00:00:00Z', {state['userId']} FROM positions;
            INSERT INTO category_event(event_id,category_id) SELECT id,{state['categoryId']} FROM event ON CONFLICT DO NOTHING;
            INSERT INTO tag(name,normalized_name) VALUES ('benchmark','benchmark') ON CONFLICT DO NOTHING;
            INSERT INTO event_tag(event_id,tag_id) SELECT e.id,t.id FROM event e CROSS JOIN tag t
                WHERE t.normalized_name='benchmark' AND e.id%2=0 ON CONFLICT DO NOTHING;
            ANALYZE event; ANALYZE location; ANALYZE category_event; ANALYZE event_tag;
        """)
        previous = size
        for name,path in paths.items():
            for _ in range(3):
                measure(path)
            start = time.perf_counter()
            with ThreadPoolExecutor(max_workers=args.concurrency) as executor:
                samples = list(executor.map(measure,[path]*args.requests))
            elapsed = time.perf_counter()-start
            values = sorted(value for value,error in samples)
            errors = [error for value,error in samples if error]
            failed |= bool(errors)
            result = {"events":size,"case":name,"p50Ms":round(values[math.ceil(len(values)*.5)-1],2),
                      "p95Ms":round(values[math.ceil(len(values)*.95)-1],2),"errorRate":len(errors)/len(samples),
                      "requestsPerSecond":round(len(samples)/elapsed,2),"errors":errors}
            report["results"].append(result)
            print(json.dumps(result),flush=True)
        plan = query("""EXPLAIN (ANALYZE,BUFFERS,FORMAT JSON) SELECT e.id FROM event e JOIN location l ON l.id=e.location_id
            WHERE ST_DWithin(l.shape::geography,ST_SetSRID(ST_MakePoint(21.0122,52.2297),4326)::geography,5000) LIMIT 100;""")
        (args.output.parent/f"explain-{size}.json").write_text(plan[plan.index('['):],encoding="utf-8")
        args.output.write_text(json.dumps(report,indent=2),encoding="utf-8")
    if failed:
        raise SystemExit("Benchmark had failed requests; inspect the report")


if __name__ == "__main__":
    main()
