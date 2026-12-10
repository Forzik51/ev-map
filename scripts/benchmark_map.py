"""Measure the local spatial API on synthetic rows or an existing demo dataset."""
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
import urllib.parse
import urllib.request
from seed_demo import PASSWORD, USERNAME, load_state, login, seed_info
from test_api import DEMO_DATABASE, ROOT, sql


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--state", type=Path, required=True)
    parser.add_argument("--sizes", help="Synthetic fixture sizes (default: 1000,10000,100000)")
    parser.add_argument("--requests", type=int, default=30)
    parser.add_argument("--concurrency", type=int, default=5)
    parser.add_argument("--warmup", type=int, default=3)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    state = json.loads(args.state.read_text(encoding="utf-8"))
    is_demo = state["database"] == DEMO_DATABASE
    output = args.output or (args.state.parent / "benchmark/results.json" if is_demo else ROOT / "tmp/benchmark/results.json")
    if is_demo:
        state = load_state(args.state)
        if args.sizes:
            parser.error("The existing demo dataset has a fixed size; omit --sizes")
    elif state["database"] != "evmap_benchmark" or not state["baseUrl"].startswith("http://127.0.0.1:"):
        parser.error("Use a local evmap_benchmark or evmap_demo_test fixture")
    if args.requests < 1 or not 1 <= args.concurrency <= 100 or args.warmup < 0:
        parser.error("Invalid request count, concurrency or warm-up count")
    def query(statement):
        return sql(state["database"], state["pgPort"], state["pgUser"], "SET search_path TO evmap,public; " + statement)
    event_count = int(query("SELECT COUNT(*) FROM event;").splitlines()[-1])
    if is_demo:
        demo = seed_info(state)
        if not demo or event_count != demo["counts"]["event"]:
            parser.error("Seed the demo database and verify the number of events first")
        sizes = [event_count]
        dataset = {"type": "demo", "users": demo["counts"]["app_user"], "events": event_count,
                   "date": demo["date"], "counts": demo["counts"]}
        headers = login(state["baseUrl"], USERNAME, PASSWORD)
        gallery_url = f"{state['baseUrl']}/api/events/{int(demo['sampleGallery'])}/photos"
        with urllib.request.urlopen(urllib.request.Request(gallery_url, headers=headers), timeout=30) as response:
            gallery = json.load(response)
        if not gallery or not gallery[0]["imagePath"].startswith(f"/media/demo-seed/{demo['run']}/"):
            parser.error("The local API does not serve the selected demo database")
        category_id, tag = demo["categoryId"], demo["tag"]
    else:
        try:
            sizes = [int(value) for value in (args.sizes or "1000,10000,100000").split(",")]
        except ValueError:
            parser.error("Sizes must be comma-separated integers")
        if not sizes or sizes != sorted(set(sizes)) or sizes[0] < 1 or sizes[-1] > 1_000_000:
            parser.error("Sizes must be increasing, distinct and between 1 and 1000000")
        if event_count:
            parser.error("Benchmark database already has events; restart test_api.py with --reset")
        dataset = {"type": "synthetic", "sizes": sizes}
        headers = login(state["baseUrl"], state["username"], state["password"])
        category_id, tag = state["categoryId"], "benchmark"
    bounds = "minLat=52.20&minLng=20.98&maxLat=52.26&maxLng=21.05"
    paths = {
        "nearby": "/api/map/events/nearby?lat=52.2297&lng=21.0122&radiusMeters=5000&limit=100",
        "bounds": "/api/map/events/bounds?" + bounds + "&limit=100",
        "clusters": "/api/map/events/clusters?" + bounds + "&zoom=10",
        "filtered": "/api/map/events/bounds?" + bounds + "&" + urllib.parse.urlencode(
            {"limit": 100, "categoryIds": category_id, "tags": tag}),
    }
    if is_demo:
        search_params = {"query": demo["searchText"], "lat": 52.2297, "lng": 21.0122, "distanceKm": 5, "limit": 100}
        paths["search"] = "/api/map/events/search?" + urllib.parse.urlencode(search_params)
        paths["search_filtered"] = "/api/map/events/search?" + urllib.parse.urlencode(
            {**search_params, "categoryIds": category_id, "tags": tag, "ratingFrom": 3})
    def measure(path):
        start = time.perf_counter()
        try:
            with urllib.request.urlopen(urllib.request.Request(state["baseUrl"] + path, headers=headers), timeout=30) as response:
                data = json.load(response)
                if response.status != 200 or not isinstance(data,list) or not data:
                    return (time.perf_counter()-start)*1000, "invalid-or-empty-response", 0
                return (time.perf_counter()-start)*1000, None, len(data)
        except urllib.error.HTTPError as error:
            return (time.perf_counter()-start)*1000, f"HTTP {error.code}", 0
        except (OSError,ValueError) as error:
            return (time.perf_counter()-start)*1000, type(error).__name__, 0
    report = {"environment":{"platform":platform.platform(),"python":platform.python_version(),
              "processor":platform.processor(),"logicalCpus":os.cpu_count(),"warmupRequests":args.warmup,
              "postgres":query("SELECT version();").splitlines()[-1],"concurrency":args.concurrency,
              "requestsPerCase":args.requests,"seed":demo["seed"] if is_demo else 17,
              "generatedAt":time.strftime("%Y-%m-%dT%H:%M:%SZ",time.gmtime())},"dataset":dataset,"results":[]}
    jar = next(jar for jar in (ROOT/"serverApp/build/libs").glob("*.jar") if not jar.name.endswith("-plain.jar"))
    report["environment"]["jarSha256"] = hashlib.sha256(jar.read_bytes()).hexdigest()
    previous = 0
    output.parent.mkdir(parents=True, exist_ok=True)
    failed = False
    for size in sizes:
        if not is_demo:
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
            for _ in range(args.warmup):
                measure(path)
            start = time.perf_counter()
            with ThreadPoolExecutor(max_workers=args.concurrency) as executor:
                samples = list(executor.map(measure,[path]*args.requests))
            elapsed = time.perf_counter()-start
            values = sorted(value for value, error, _ in samples if not error)
            errors = [error for _, error, _ in samples if error]
            failed |= bool(errors)
            result = {"events":size,"case":name,"path":path,
                      "p50Ms":round(values[math.ceil(len(values)*.5)-1],2) if values else None,
                      "p95Ms":round(values[math.ceil(len(values)*.95)-1],2) if values else None,
                      "errorRate":len(errors)/len(samples),"successfulRequests":len(values),
                      "minResultCount":min((count for _, error, count in samples if not error), default=0),
                      "requestsPerSecond":round(len(samples)/elapsed,2),"errors":errors}
            report["results"].append(result)
            print(json.dumps(result),flush=True)
        plan = query("""EXPLAIN (ANALYZE,BUFFERS,FORMAT JSON) SELECT e.id FROM event e JOIN location l ON l.id=e.location_id
            WHERE ST_DWithin(l.shape::geography,ST_SetSRID(ST_MakePoint(21.0122,52.2297),4326)::geography,5000) LIMIT 100;""")
        (output.parent/f"explain-{size}.json").write_text(plan[plan.index('['):],encoding="utf-8")
        output.write_text(json.dumps(report,indent=2),encoding="utf-8")
    if failed:
        raise SystemExit("Benchmark had failed requests; inspect the report")


if __name__ == "__main__":
    main()
