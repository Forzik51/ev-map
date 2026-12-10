"""Prepare images, load a disposable EV Map database and verify the demonstration."""

import argparse
from collections import defaultdict
import csv
from datetime import date, datetime, time, timedelta, timezone
import hashlib
import io
import json
import os
from pathlib import Path
import random
import shutil
import subprocess
import sys
from tempfile import TemporaryDirectory
from urllib.parse import urlsplit
from urllib.request import Request, urlopen
from uuid import uuid4

from test_api import DEMO_DATABASE, demo_password_hash, pg_command, sql


USERS = 500
EVENTS_PER_USER = 3
EVENTS = USERS * EVENTS_PER_USER
GALLERIES = 50
USERNAME = "demo001"
PASSWORD = "EvmapDemo2026!"
DEFAULT_SEED = 17
NAMES = ("Олена", "Марко", "Софія", "Андрій", "Ірина", "Данило", "Оксана", "Юрій", "Анна", "Микола")
SURNAMES = ("Коваль", "Мельник", "Ткачук", "Гнатюк", "Бойко", "Лисенко", "Кравець", "Демчук", "Шевчук", "Савчук")
THEMES = {
    "Музика": ("Джазовий вечір", "Концерт просто неба", "Вечір живої музики"),
    "Спорт": ("Товариський матч", "Тренування на майданчику", "Суботній турнір"),
    "Мистецтво": ("Виставка світлин", "Майстерня міського рисунка", "Театр на вулиці"),
    "Освіта": ("Відкрита лекція", "Зустріч читацького клубу", "Майстер-клас"),
    "Волонтерство": ("Волонтерська зустріч", "Прибирання району", "Збір для громади"),
    "Зустрічі": ("Розмова за кавою", "Зустріч сусідів", "Вечір настільних ігор"),
    "Фестивалі": ("Фестиваль вуличної їжі", "Міський ярмарок", "Фестиваль культури"),
    "Для дітей": ("Родинна майстерня", "Дитячий ярмарок", "Ігри просто неба"),
    "Інше": ("Вечірня прогулянка", "День відкритих дверей", "Екскурсія районом"),
}
DISTRICTS = (
    ("Śródmieście", 52.2297, 21.0122), ("Wola", 52.2350, 20.9690),
    ("Praga", 52.2505, 21.0417), ("Mokotów", 52.1984, 21.0231),
    ("Żoliborz", 52.2692, 20.9818), ("Ursynów", 52.1450, 21.0450),
)
COMMENTS = (
    "Чи потрібно реєструватися заздалегідь?", "Дякую за анонс!",
    "Де саме буде зустріч?", "Збережу собі та поділюся з друзями.",
    "Цікава програма, спробую прийти.", "Чи буде ще одна така подія?",
)
MESSAGES = (
    "Привіт! Маєш плани на суботу?", "Ще ні. Є щось цікаве на мапі?",
    "Бачу кілька подій у центрі. Перешлю посилання.", "Добре, подивлюся ввечері.",
    "Можемо зустрітися біля входу.", "Домовилися, до зустрічі!",
)


def sha256(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def prepare(args):
    from PIL import Image, ImageDraw, ImageOps

    source = args.photos.resolve()
    windows_prefix = "\\\\?\\"
    if os.name == "nt" and not str(source).startswith(windows_prefix):
        location = str(source)
        source = Path(windows_prefix + ("UNC\\" + location[2:] if location.startswith("\\\\") else location))
    if not source.is_dir():
        raise ValueError(f"Photo folder does not exist: {source}")
    assignments = {}
    if args.categories:
        with args.categories.open(encoding="utf-8-sig", newline="") as file:
            for entry in csv.DictReader(file):
                category = entry["category"].strip()
                if category not in THEMES and category != "exclude":
                    raise ValueError(f"Unknown photo category: {category}")
                assignments[entry["original"]] = (category, entry.get("source", ""))

    output = args.output.resolve()
    if output.exists():
        raise ValueError(f"Asset directory already exists: {output}")
    output.parent.mkdir(parents=True, exist_ok=True)
    seen = set()
    skipped = defaultdict(int)
    with TemporaryDirectory(prefix="demo-assets-", dir=output.parent) as temp:
        package = Path(temp) / "assets"
        (package / "events").mkdir(parents=True)
        (package / "avatars").mkdir()
        entries = []
        paths = sorted(source.iterdir(), key=lambda path: path.name.casefold())
        photo_names = {path.name for path in paths if path.is_file() and path.suffix.lower() in {".jpg", ".jpeg", ".png", ".webp"}}
        if assignments.keys() - photo_names:
            raise ValueError("The category CSV refers to files missing from the source directory")
        for path in paths:
            if path.name not in photo_names:
                continue
            category, origin = assignments.get(path.name, ("Інше", ""))
            if category == "exclude":
                skipped["excluded"] += 1
                continue
            try:
                with Image.open(path) as original:
                    photo = ImageOps.exif_transpose(original).convert("RGB")
            except OSError as error:
                raise ValueError(f"Unable to decode {path.name}: {error}") from error
            digest = hashlib.sha256(f"{photo.size}:".encode() + photo.tobytes()).hexdigest()
            if digest in seen:
                skipped["duplicates"] += 1
                continue
            seen.add(digest)
            photo.thumbnail((1440, 1080), Image.Resampling.LANCZOS)
            relative = f"events/{len(entries) + 1:03}.jpg"
            photo.save(package / relative, quality=82, optimize=True)
            entries.append({"file": relative, "category": category, "original": path.name,
                            "source": origin, "sha256": sha256(package / relative)})
        if not entries:
            raise ValueError("At least one usable event photo is required")
        rng = random.Random(args.seed)
        for user in range(1, USERS + 1):
            color = tuple(rng.randint(35, 155) for _ in range(3))
            accent = tuple(min(component + 70, 235) for component in color)
            avatar = Image.new("RGB", (256, 256), color)
            draw = ImageDraw.Draw(avatar)
            x = rng.randint(55, 190)
            draw.ellipse((x - 46, 34, x + 46, 126), fill=accent)
            draw.rounded_rectangle((x - 65, 142, x + 65, 295), radius=54, fill=accent)
            draw.text((14, 14), f"{user:03}", fill="white")
            avatar.save(package / f"avatars/{user:03}.png", optimize=True)
        with (package / "manifest.csv").open("w", encoding="utf-8", newline="") as file:
            writer = csv.DictWriter(file, fieldnames=entries[0].keys())
            writer.writeheader()
            writer.writerows(entries)
        package.rename(output)
    print(json.dumps({"assets": str(output), "eventPhotos": len(entries), "avatars": USERS, **skipped}, ensure_ascii=False))


def load_state(path):
    state = json.loads(path.read_text(encoding="utf-8"))
    address = urlsplit(state["baseUrl"])
    if (state["database"] != DEMO_DATABASE or address.scheme != "http" or address.hostname != "127.0.0.1"
            or address.username is not None or not address.port or address.path or address.query or address.fragment):
        raise ValueError(f"Use a local {DEMO_DATABASE} state from test_api.py")
    if Path(state["mediaRoot"]).resolve() != path.parent.resolve() / "media":
        raise ValueError("The demo media directory must be beside the local API state")
    return state


def query(state, statement):
    return sql(state["database"], state["pgPort"], state["pgUser"], "SET search_path TO evmap,public; " + statement).splitlines()[-1]


def seed_info(state):
    if query(state, "SELECT to_regclass('evmap.demo_seed_run') IS NOT NULL;") != "t":
        return None
    return json.loads(query(state, "SELECT data FROM demo_seed_run;"))


def read_assets(package):
    groups = defaultdict(list)
    with (package / "manifest.csv").open(encoding="utf-8", newline="") as file:
        for entry in csv.DictReader(file):
            relative = Path(entry["file"])
            if relative.parent != Path("events") or relative.suffix != ".jpg" or not relative.stem.isascii() or not relative.stem.isdigit():
                raise ValueError(f"Invalid photo path in manifest: {relative}")
            if sha256(package / relative) != entry["sha256"]:
                raise ValueError(f"Photo checksum does not match: {relative}")
            groups[entry["category"]].append(package / relative)
    if not groups:
        raise ValueError("No event photos in the package")
    avatars = [package / f"avatars/{user:03}.png" for user in range(1, USERS + 1)]
    if missing := [path.name for path in avatars if not path.is_file()]:
        raise ValueError(f"Missing avatars: {', '.join(missing)}")
    return groups, avatars


def copy_rows(statement, table, columns, rows, identity=False):
    statement.write(f"COPY {table} ({columns}) FROM STDIN WITH (FORMAT CSV);\n")
    writer = csv.writer(statement, lineterminator="\n")
    writer.writerows(rows)
    statement.write("\\.\n")
    if identity:
        statement.write(f"ALTER SEQUENCE {table}_id_seq RESTART WITH {len(rows) + 1};\n")


def build_fixture(args, catalog, groups, avatars, media_run, run_id):
    rng = random.Random(args.seed)
    anchor = datetime.combine(args.date, time(hour=12), timezone.utc)
    users = range(1, USERS + 1)
    event_ids = range(1, EVENTS + 1)
    categories = catalog["categories"]
    supported = [category for category in THEMES if category in categories]
    if not supported or not catalog["locationCategory"]:
        raise ValueError("Expected event and location categories from Flyway")
    all_photos = [path for paths in groups.values() for path in paths]
    photo_groups = {}
    for category in supported:
        options = list(groups.get(category) or groups.get("Інше") or all_photos)
        rng.shuffle(options)
        photo_groups[category] = options
    gallery_candidates = [event for event in event_ids if len(photo_groups[supported[(event - 1) % len(supported)]]) >= 3]
    galleries = set(rng.sample(gallery_candidates, min(GALLERIES, len(gallery_candidates))))
    if len(galleries) != GALLERIES:
        raise ValueError(f"Too few events with at least three photos available for {GALLERIES} galleries")

    def store(kind, owner, name, source):
        target = media_run / kind / str(owner) / name
        if not args.dry_run:
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(source, target)
        return f"/media/demo-seed/{run_id}/{kind}/{owner}/{name}"

    accounts = []
    digest = demo_password_hash()
    for user in users:
        name = NAMES[(user - 1) % len(NAMES)]
        surname = SURNAMES[((user - 1) // len(NAMES)) % len(SURNAMES)]
        username = f"demo{user:03}"
        accounts.append((user, name, surname, f"{username}@evmap.invalid", username, digest,
                         "Тестовий профіль EV Map", store("users", user, "profile.png", avatars[user - 1])))

    locations = []
    for location in range(1, 181):
        district, lat, lng = DISTRICTS[0 if location <= 90 else 1 + (location - 91) % (len(DISTRICTS) - 1)]
        point = f"SRID=4326;POINT({lng + rng.uniform(-0.02, 0.02):.6f} {lat + rng.uniform(-0.012, 0.012):.6f})"
        locations.append((location, f"Майданчик {location} · {district}", catalog["locationCategory"], point))

    events, links, event_tags, photos, used_sources = [], [], [], [], set()
    tag_names = ("варшава", "просто-неба", "вихідні")
    for event in event_ids:
        category = supported[(event - 1) % len(supported)]
        title = THEMES[category][((event - 1) // len(supported)) % len(THEMES[category])]
        location = rng.randrange(1, len(locations) + 1)
        start = anchor + timedelta(days=rng.choice((-1, 1, 1)) * rng.randint(1, 40), hours=rng.randint(1, 7))
        created = min(start, anchor) - timedelta(days=8)
        owner = (event - 1) // EVENTS_PER_USER + 1
        description = f"Демонстраційна подія у Варшаві. У програмі — {title.lower()}."
        events.append((event, f"{title} · {event:04}", description,
                       location, start, start + timedelta(hours=2), created, owner, "Europe/Warsaw"))
        links.append((event, categories[category]))
        event_tags.extend(((event, tag_names[0]), (event, tag_names[1 + event % 2])))
        options = photo_groups[category]
        offset = ((event - 1) // len(supported)) % len(options)
        for order in range(3 if event in galleries else 1):
            source = options[(offset + order) % len(options)]
            used_sources.add(source)
            path = store("events", event, f"{order}.jpg", source)
            photos.append((len(photos) + 1, event, path, order))

    comments, ratings, follows, reposts, lists, saved = [], [], [], [], [], []
    for user in users:
        # Map a sample from the remaining events back to IDs, skipping this user's events.
        own_first = (user - 1) * EVENTS_PER_USER + 1
        other = [event if event < own_first else event + EVENTS_PER_USER
                 for event in rng.sample(range(1, EVENTS - EVENTS_PER_USER + 1), rng.randint(2, 8) + 11)]
        for event in other[11:]:
            comments.append((rng.choice(COMMENTS), event, max(events[event - 1][6], anchor - timedelta(days=3)), user))
        ratings.extend((rng.randint(2, 5), event, user) for event in other[:5])
        reposts.extend((event, user) for event in other[5:7])
        follows.extend((user, target if target < user else target + 1)
                       for target in rng.sample(range(1, USERS), 6))
        lists.append((user, "Моя добірка", user))
        saved.extend((user, event) for event in other[7:11])

    chats, direct_chats, memberships, messages = [], [], [], []
    for chat, user in enumerate(range(1, USERS, 2), 1):
        chats.append((chat, "Приватний чат", user))
        direct_chats.append((chat, user, user + 1))
        joined = anchor - timedelta(days=2)
        memberships.extend(((chat, user, joined), (chat, user + 1, joined)))
        messages.extend((message, joined + timedelta(minutes=5 + idx), chat, user + idx % 2)
                        for idx, message in enumerate(MESSAGES))

    tables = [
        ("app_user", "id,name,surname,email,username,password_hash,page_description,path", accounts, True),
        ("location", "id,name,category_id,point", locations, True),
        ("event", "id,name,description,location_id,start_at,end_at,created_at,user_id,time_zone", events, True),
        ("category_event", "event_id,category_id", links, False),
        ("photo", "id,event_id,image_path,sort_order", photos, True),
        ("comment", "text,event_id,comment_at,user_id", comments, False),
        ("rating", "rating,event_id,user_id", ratings, False),
        ("follow", "follower_id,following_id", follows, False),
        ("repost", "event_id,user_id", reposts, False),
        ("user_list", "id,name,user_id", lists, True),
        ("event_list", "favourite_list_id,event_id", saved, False),
        ("chat", "id,name,created_by_user_id", chats, True),
        ("direct_chat", "chat_id,user_low,user_high", direct_chats, False),
        ("user_chat", "chat_id,user_id,joined_at", memberships, False),
        ("message", "text,sent_at,chat_id,user_id", messages, False),
    ]
    info = {"seed": args.seed, "date": args.date.isoformat(), "run": run_id,
            "counts": {table: len(rows) for table, _, rows, _ in tables}, "galleries": len(galleries),
            "photoSourcesUsed": len(used_sources), "availablePhotoSources": len(set(all_photos)),
            "mediaFiles": len(photos) + len(accounts), "sampleGallery": min(galleries),
            "categoryId": categories.get("Музика", categories[supported[0]]), "tag": tag_names[0],
            "searchText": "джаз" if "Музика" in supported else THEMES[supported[0]][0].split()[0]}

    statement = io.StringIO()
    statement.write(f"""BEGIN;
SET LOCAL search_path TO evmap,public;
SELECT pg_advisory_xact_lock(515001);
LOCK TABLE app_user, event, location IN SHARE ROW EXCLUSIVE MODE;
DO $$ BEGIN
  IF current_database() <> '{DEMO_DATABASE}' OR to_regclass('evmap.demo_seed_run') IS NOT NULL
     OR EXISTS (SELECT FROM app_user) OR EXISTS (SELECT FROM event) OR EXISTS (SELECT FROM location) THEN
    RAISE EXCEPTION 'Expected an empty demonstration database';
  END IF;
END $$;
""")
    for table, columns, rows, identity in tables:
        copy_rows(statement, table, columns, rows, identity)
    statement.write("CREATE TEMP TABLE stage_demo_tag(event_id bigint, name text) ON COMMIT DROP;\n")
    copy_rows(statement, "stage_demo_tag", "event_id,name", event_tags)
    statement.write("""INSERT INTO tag(name,normalized_name) SELECT DISTINCT name,name FROM stage_demo_tag ON CONFLICT DO NOTHING;
INSERT INTO event_tag(event_id,tag_id) SELECT s.event_id,t.id FROM stage_demo_tag s JOIN tag t ON t.normalized_name=s.name;
CREATE TABLE demo_seed_run (data jsonb NOT NULL);
""")
    copy_rows(statement, "demo_seed_run", "data", [(json.dumps(info, ensure_ascii=False),)])
    statement.write("ANALYZE event, location, category_event, event_tag, rating, comment, photo;\nCOMMIT;\n")
    return info, statement.getvalue()


def seed(args, state):
    if existing := seed_info(state):
        print(json.dumps({"status": "already seeded", **existing}, ensure_ascii=False))
        return
    if query(state, "SELECT NOT (EXISTS (SELECT FROM app_user) OR EXISTS (SELECT FROM event) OR EXISTS (SELECT FROM location));") != "t":
        raise ValueError("Refusing to seed a nonempty demonstration database")
    catalog = json.loads(query(state, """
        SELECT json_build_object('categories',(SELECT json_object_agg(name,id) FROM category),
                                 'locationCategory',(SELECT MIN(id) FROM location_category));
    """))
    groups, avatars = read_assets(args.assets)
    run_id = uuid4().hex
    media_run = Path(state["mediaRoot"]) / "demo-seed" / run_id
    if args.dry_run:
        info, _ = build_fixture(args, catalog, groups, avatars, media_run, run_id)
        print(json.dumps({"status": "preview", **info}, ensure_ascii=False))
        return

    # Publish files before committing their database paths. Never replace another run's files.
    media_run.mkdir(parents=True, exist_ok=False)
    try:
        info, statement = build_fixture(args, catalog, groups, avatars, media_run, run_id)
    except Exception:
        shutil.rmtree(media_run)
        raise
    result = subprocess.run([pg_command("psql"), "-h", "127.0.0.1", "-p", str(state["pgPort"]),
                             "-U", state["pgUser"], "-d", DEMO_DATABASE, "-X", "-w", "-q", "-v", "ON_ERROR_STOP=1", "-f", "-"],
                            input=statement.encode("utf-8"), capture_output=True,
                            env={**os.environ, "PGCLIENTENCODING": "UTF8"})
    if result.returncode:
        # A connection loss near COMMIT can leave the outcome unknown. Check before deleting files.
        committed = seed_info(state)
        if not committed or committed["run"] != run_id:
            shutil.rmtree(media_run)
            raise ValueError(result.stderr.decode("utf-8", errors="replace").strip())
    print(json.dumps({"status": "seeded", **info}, ensure_ascii=False))


def login(base, username, password):
    request = Request(base + "/api/auth/login", headers={"Content-Type": "application/json"},
                      data=json.dumps({"usernameOrEmail": username, "password": password}).encode())
    with urlopen(request, timeout=30) as response:
        return {"Authorization": "Bearer " + json.load(response)["accessToken"], "X-Evmap-Client-Version": "3"}


def verify(state):
    info = seed_info(state)
    if not info:
        raise ValueError("Seed the demonstration first")
    tables = ("app_user", "location", "event", "category_event", "photo", "comment", "rating", "follow",
              "repost", "user_list", "event_list", "chat", "direct_chat", "user_chat", "message")
    counts = json.loads(query(state, "SELECT json_build_object(" + ",".join(
        f"'{table}',(SELECT count(*) FROM {table})" for table in tables) + ");"))
    if counts != info["counts"]:
        raise ValueError(f"Fixture row counts changed: {counts}")
    coverage = json.loads(query(state, """
        SELECT json_build_object('eventsPerUser', (SELECT min(n) FROM (SELECT count(e.id) n FROM app_user u
            LEFT JOIN event e ON e.user_id=u.id GROUP BY u.id) counts),
            'commentsPerUser', (SELECT min(n) FROM (SELECT count(c.id) n FROM app_user u
            LEFT JOIN comment c ON c.user_id=u.id GROUP BY u.id) counts),
            'galleries', (SELECT count(*) FROM (SELECT event_id FROM photo GROUP BY event_id HAVING count(*)=3) galleries),
            'coveredEvents', (SELECT count(DISTINCT event_id) FROM photo),
            'selfInteractions', (SELECT count(*) FROM comment c JOIN event e ON e.id=c.event_id WHERE c.user_id=e.user_id));
    """))
    if (coverage["eventsPerUser"] != EVENTS_PER_USER or coverage["commentsPerUser"] < 2
            or coverage["galleries"] != GALLERIES or coverage["coveredEvents"] != EVENTS or coverage["selfInteractions"]):
        raise ValueError(f"Fixture coverage is incomplete: {coverage}")
    paths = json.loads(query(state, "SELECT json_agg(path) FROM (SELECT path FROM app_user UNION ALL SELECT image_path FROM photo) media;"))
    media_root = Path(state["mediaRoot"]).resolve()
    run_root = media_root / "demo-seed" / info["run"]
    if len(set(paths)) != info["mediaFiles"] or len(paths) != info["mediaFiles"]:
        raise ValueError("Expected a separate media path for each photo and avatar")
    for path in paths:
        relative = path.removeprefix("/media/")
        target = (media_root / relative).resolve()
        if relative == path or not target.is_relative_to(run_root) or not target.is_file() or not target.stat().st_size:
            raise ValueError(f"Missing or invalid media file: {path}")

    base = state["baseUrl"]
    headers = login(base, USERNAME, PASSWORD)

    def api(path):
        with urlopen(Request(base + path, headers=headers), timeout=30) as response:
            return json.load(response)

    profile = api("/api/users/me")
    photos = api(f"/api/events/{int(info['sampleGallery'])}/photos")
    chats = api("/api/chats")
    commented_event = int(query(state, "SELECT min(event_id) FROM comment;"))
    if (profile["username"] != USERNAME or not profile["path"] or len(photos) != 3 or not chats
            or not api(f"/api/chats/{chats[0]['id']}/messages")
            or not api(f"/api/events/{commented_event}/comments")):
        raise ValueError("Expected the demo profile, event photos, comments and chat messages through the API")
    checks = [(profile["path"], "image/png"), *((photo["imagePath"], "image/jpeg") for photo in photos)]
    for path, content_type in checks:
        local = media_root / path.removeprefix("/media/")
        with urlopen(Request(base + path, headers=headers), timeout=30) as response:
            if response.headers.get_content_type() != content_type or response.read() != local.read_bytes():
                raise ValueError(f"Unexpected HTTP media contents for {path}")
    return {"counts": counts, "coverage": coverage, "mediaFiles": len(paths), "mediaResponses": len(checks),
            "photoSourcesUsed": info["photoSourcesUsed"], "status": "verified"}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    subcommands = parser.add_subparsers(dest="command", required=True)
    prepare_cli = subcommands.add_parser("prepare", help="Build an image package from a folder")
    prepare_cli.add_argument("--photos", type=Path, required=True)
    prepare_cli.add_argument("--output", type=Path, required=True)
    prepare_cli.add_argument("--categories", type=Path, help="Optional CSV with original,category,source columns")
    prepare_cli.add_argument("--seed", type=int, default=DEFAULT_SEED)
    seed_cli = subcommands.add_parser("seed", help="Populate the migrated local demo database")
    seed_cli.add_argument("--state", type=Path, required=True)
    seed_cli.add_argument("--assets", type=Path, required=True)
    seed_cli.add_argument("--seed", type=int, default=DEFAULT_SEED)
    seed_cli.add_argument("--date", type=date.fromisoformat, default=date.today())
    seed_cli.add_argument("--dry-run", action="store_true")
    verify_cli = subcommands.add_parser("verify", help="Verify database, media and authenticated API responses")
    verify_cli.add_argument("--state", type=Path, required=True)
    verify_cli.add_argument("--output", type=Path)
    args = parser.parse_args()
    try:
        if args.command == "prepare":
            prepare(args)
        else:
            state = load_state(args.state)
            if args.command == "seed":
                seed(args, state)
            else:
                report = json.dumps(verify(state), ensure_ascii=False, indent=2)
                if args.output:
                    args.output.write_text(report + "\n", encoding="utf-8")
                print(report)
    except (OSError, RuntimeError, ValueError, KeyError, subprocess.CalledProcessError) as error:
        detail = error.stderr if isinstance(error, subprocess.CalledProcessError) else str(error)
        print(detail, file=sys.stderr)
        raise SystemExit(1) from error


if __name__ == "__main__":
    main()
