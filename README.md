# ev-map

Android-застосунок і Spring Boot API для подій на карті.

## Версія 1.2: приватність і перевірки

Android має `versionCode=3`. Публічні `/api/users` і `/api/users/{id}` більше не містять email, телефону та дати народження; повний власний профіль доступний через `/api/users/me`. Загальний `/api/lists` доступний лише ADMIN, власні списки — `/api/lists/me`. Production за замовчуванням вимагає версію 3; якщо в середовищі вже задано `APP_MIN_CLIENT_VERSION`, змініть його на 3. Підготуйте й поширте новий APK перед оновленням сервера: клієнти версії 2 очікують стару структуру профілю. Локальний профіль не обмежує версію.

`POST /api/chats/{id}/hide` приховує чат лише для поточного учасника. Повідомлення та вкладення зберігаються; нове повідомлення або повторне відкриття через `POST /api/chats/direct/{peerId}` повертає чат до списку. Фізичне видалення — лише для ADMIN через `DELETE /api/chats/{id}/permanently`. Для старих клієнтів `DELETE /api/chats/{id}` також лише приховує чат. Новий клієнт використовує окремий маршрут `/hide`, тому старий сервер поверне помилку замість небажаного глобального видалення. Міграція V20 додає стан видимості без видалення наявних записів.

Репост — внутрішня дія з `POST/DELETE /api/events/{id}/shares`; деталі події повертають `myShared`. Повторне виконання не створює дубліката.

V21 додає атомарні лічильники спроб авторизації у PostgreSQL. Початкові ліміти за 300 секунд: 60 входів на IP та 10 на акаунт; реєстрація — 10 на IP за годину. Обидва маршрути реєстрації враховуються разом. Налаштування: `AUTH_LOGIN_IP_LIMIT`, `AUTH_LOGIN_ACCOUNT_LIMIT`, `AUTH_LOGIN_WINDOW_SECONDS`, `AUTH_REGISTRATION_IP_LIMIT`, `AUTH_REGISTRATION_WINDOW_SECONDS`. Відповідь 429 містить `AUTH_RATE_LIMITED` і `Retry-After`. Адреса береться з `remoteAddr`; production-конфігурація довіряє forwarded-заголовкам лише від локального reverse proxy. Ліміти мають фіксовані часові вікна, тому короткий сплеск на межі вікон може досягти подвійної квоти.

### Інтеграційні та Android E2E тести

Для серверних тестів потрібна **окрема локальна** `evmap_password_reset_test` з PostGIS і pg_trgm, користувачем із CREATEDB для перевірок міграцій та змінними `EVMAP_TEST_DB_URL`, `EVMAP_TEST_DB_USER`, `EVMAP_TEST_DB_PASSWORD`. Використовуйте `SPRING_PROFILES_ACTIVE=local,test-legacy` і `SPRING_FLYWAY_LOCATIONS=classpath:db/migration` для legacy-фікстур. Команда з `serverApp`: `gradlew test -PrequireIntegrationTests=true`. `python scripts/verify_test_results.py serverApp/build/test-results/test` перевіряє, що тести виконані без пропусків.

CI окремо запускає unit-тести/lint/release-компіляцію, UI-тести на емуляторі та E2E з реальним API. Для локального E2E спочатку зберіть `serverApp` через `gradlew bootJar`, запустіть PostgreSQL і Android-емулятор, додайте PostgreSQL CLI у PATH та задайте `JAVA_HOME` і, за потреби, `PGPASSWORD`. З кореня репозиторію в окремому терміналі:

```powershell
python scripts/test_api.py --database evmap_e2e_test --state tmp/e2e/state.json
```

Після повідомлення Ready:

```powershell
python scripts/run_e2e.py --state tmp/e2e/state.json
```

Сценарій проходить справжні екрани входу, створення, завантаження фото, репосту, карти, редагування й видалення. Відома локація підготовлена в локальній чернетці; результат системного вибору фото підставляє instrumentation-тест. HTTP API, БД та завантаження фото справжні. Локальний API за замовчуванням слухає 8080, Android використовує 10.0.2.2. Для UI-фікстур без API запускайте `gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.notClass=com.evmap.mobileapp.e2e.EventLifecycleE2eTest,com.evmap.mobileapp.e2e.UpgradeStateTest` у `mobileApp`. Gradle копіює знімки з `additionalTestOutputDir` у `mobileApp/app/build/outputs/connected_android_test_additional_output`; без цього аргументу використовується зовнішній `files/test-artifacts`. Logcat зберігається до зупинки емулятора. Навігаційні тести використовують dispatcher із чергою задач і очищення Lifecycle на головному потоці, зберігаючи звичайні перевірки екранів та HTTP-запитів.

`test_api.py` дозволяє створювати лише локальні `evmap_e2e_test` або `evmap_benchmark`. Параметр `--reset` видаляє і відтворює тільки вибрану тестову БД. Ctrl+C зупиняє API; тестова БД залишається для діагностики. Для окремого порту PostgreSQL передайте `--pg-port`, для іншої локальної ролі — `--pg-user` (типово `reset_test`). Цій ролі потрібні права створювати тестову БД й установлювати розширення. Облікові дані створених фікстур не призначені для production.

### Просторовий benchmark

```powershell
python scripts/test_api.py --database evmap_benchmark --port 18080 --state tmp/benchmark/state.json
# В іншому терміналі:
python scripts/benchmark_map.py --state tmp/benchmark/state.json --sizes 1000,10000,100000 --requests 30 --concurrency 5
```

Скрипт створює детерміновані точки, події, категорії й теги лише в `evmap_benchmark`, перевіряє непорожні успішні відповіді nearby/bounds/clusters/filters та зберігає p50, p95, частку помилок, throughput, параметри середовища й SHA-256 JAR. `tmp/benchmark/results.json` і `explain-*.json` дають дані для порівняння на однаковому обладнанні; це не універсальний SLA.

Збережені локальні вимірювання: [до зміни SQL](docs/benchmarks/map-before.json), [після зміни SQL](docs/benchmarks/map-after.json), [приклад просторового плану на 100 000 подіях](docs/benchmarks/map-plan-100000.json). Кожен прогін містить 360 запитів без помилок, concurrency 5 і три послідовні запити прогріву на сценарій. Дані складаються з точок без оцінок і фотографій; вимірювання не охоплюють області та велике число оцінок. Фонові збірки й емулятор впливають на час. На 100 000 подіях p95 після зміни: nearby 1656 мс, bounds 450 мс, clusters 393 мс, фільтри 910 мс; на 10 000 nearby має викид p95 7562 мс. Стабільне прискорення всіх сценаріїв цими результатами не підтверджене; перед визначенням SLA потрібен окремий прогін на цільовому сервері й аналіз повного запиту nearby. Приклад EXPLAIN містить просторовий фільтр і LIMIT, а не весь SQL API з сортуванням та рейтингом.

### Підписаний APK

Для нового локального ключа один раз виконайте `scripts/init_release_signing.ps1` у PowerShell 7.1+ з JDK 21 у `JAVA_HOME`. Він створює приватний `mobileApp/signing/local/evmap-release.jks` і `.env.release` з обмеженням доступу поточним Windows-користувачем. Скрипт відмовляється перезаписувати наявні файли. Збережіть обидва файли у приватній резервній копії: наступні оновлення потребують того самого ключа.

```powershell
.\scripts\build_release.ps1 -ApiUrl https://YOUR_API_ORIGIN/
```

Результат — `mobileApp/app/build/outputs/apk/release/app-release.apk` і файл SHA-256. Gradle отримує ключ лише зі змінних `EVMAP_KEYSTORE_PATH`, `EVMAP_STORE_PASSWORD`, `EVMAP_KEY_ALIAS`, `EVMAP_KEY_PASSWORD`; `-PevmapRequireReleaseSigning=true` забороняє непідписану фінальну збірку. Оновлення зі збереженням сесії та чернеток перевіряйте між APK з однаковим release-ключем. Звичайна debug-збірка підписана іншим ключем і потребує окремого переходу.

Після запуску локального E2E API перевірте збереження стану пакета:

```powershell
.\scripts\check_signed_update.ps1 -StatePath tmp/e2e/state.json -Serial emulator-5554 -ApiUrl https://YOUR_API_ORIGIN/
```

Сценарій допускає лише емулятор, перевстановлює в ньому тестові пакети й створює технічну debug-базу з поточного коду з `versionCode=2`, підписану release-ключем. Він зберігає справжню сесію локального API та чернетку, встановлює release 3 через `adb install -r` і перевіряє розшифрування сесії та вміст чернетки. Це перевірка збереження стану між підписаними пакетами; для міграції з конкретного історичного APK потрібно окремо використати саме той артефакт із відповідним ключем. Звіти двох фаз — `tmp/signed-update/prepare.txt` і `verify.txt`.

Workflow `Signed Android release` створює артефакт без публікації. Потрібні repository secrets `EVMAP_KEYSTORE_BASE64` та три змінні пароля/alias із переліку вище; `EVMAP_KEYSTORE_PATH` задається на runner. Ключ видаляється з runner після завершення. Файли ключів і `.env.release` виключені з Git.

## Локальний запуск

Потрібні JDK 21, Android SDK 35, PostgreSQL 17 з PostGIS і `pg_trgm`. Створіть локальні роль та БД `evmap`. Для локального профілю за замовчуванням пароль БД `evmap`. Інші параметри задаються через `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` та `SPRING_DATASOURCE_PASSWORD`. Роль міграцій має мати дозвіл створити схему `evmap` та розширення або адміністратор БД має завчасно встановити `postgis` і `pg_trgm` у `evmap` чи `public`.

Приклад початкового налаштування в `psql` від імені локального адміністратора PostgreSQL:

```sql
CREATE ROLE evmap LOGIN PASSWORD 'evmap';
CREATE DATABASE evmap OWNER evmap;
\connect evmap
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS pg_trgm;
```

```powershell
cd serverApp
$env:SPRING_PROFILES_ACTIVE = 'local'
.\gradlew.bat bootRun
```

Після першого запуску Flyway застосує `B12__schema.sql` і новіші міграції. Для локальної демонстрації можна явно завантажити один приклад події та акаунт `evmap-demo` з паролем `EvmapDemo2026!`.

```powershell
# З каталогу serverApp після запуску міграцій
psql -h localhost -U evmap -d evmap -v ON_ERROR_STOP=1 -f scripts/demo.sql
```

Для відновлення пароля запустіть локальний SMTP-перехоплювач на порту `1025` або задайте `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS` та `APP_MAIL_FROM`. Параметри й сценарій перевірки описані в [docs/password-reset.md](docs/password-reset.md).

Відкрийте `mobileApp` в Android Studio з Gradle JDK 21 або виконайте в каталозі `mobileApp`:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Debug використовує `http://10.0.2.2:8080/` для Android Emulator. Для телефона в тій самій мережі передайте, наприклад, `-PevmapDebugApiUrl=http://192.168.1.10:8080/`, підставивши IP комп’ютера. Альтернатива для підключення по USB — `adb reverse tcp:8080 tcp:8080` і `-PevmapDebugApiUrl=http://127.0.0.1:8080/`. Адресу також можна вказати в `EVMAP_DEBUG_API_URL`.

## Production

Запускайте сервер із `SPRING_PROFILES_ACTIVE=prod`. Задайте `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `MAIL_HOST` і `APP_MAIL_FROM`. Змінні `MAIL_PORT`, `MAIL_SMTP_AUTH` та `MAIL_SMTP_STARTTLS` за замовчуванням визначають SMTP на порту 587 з авторизацією і STARTTLS. Налаштуйте облікові дані SMTP у `MAIL_USERNAME` і `MAIL_PASSWORD`. Для `APP_JWT_SECRET` та `APP_PASSWORD_RESET_SECRET` використайте окремі стабільні випадкові ключі зі сховища секретів. Ключ відновлення має бути 32 байти в Base64. Каталог `APP_MEDIA_ROOT` має бути доступний для запису і зберігатися між розгортаннями.

Для підписаного Android release використовуйте сценарій із кореня репозиторію, де `api.example.com` потрібно замінити на ваш домен. Він завантажує локальну конфігурацію ключа, запускає release unit-тести й створює APK та SHA-256:

```powershell
.\scripts\build_release.ps1 -ApiUrl https://api.example.com/
```

### Оновлення бази

Flyway для нових БД починає з `B12`, для БД із застосованою V2 продовжує з наявної історії. Автоматичний baseline вимкнено. Якщо в старій БД очікує виконання V2, сервер зупиниться, оскільки цей демоскрипт містить `TRUNCATE`.

Для перевіреної **копії БД зі схемою V1** зупиніть застосунок, зробіть резервну копію й підтвердьте, що є вихідні таблиці V1 та немає частково застосованих V2 або V3. Якщо в копії є таблиця історії Flyway, перенесіть її разом з індексами в окрему схему:

```sql
CREATE SCHEMA evmap_migration_archive;
ALTER TABLE evmap.flyway_schema_history SET SCHEMA evmap_migration_archive;
```

Скеруйте Flyway CLI на цю копію через `FLYWAY_URL`, `FLYWAY_USER`, `FLYWAY_PASSWORD` і `FLYWAY_SCHEMAS=evmap`, потім виконайте `flyway -baselineVersion=2 baseline`. Запустіть сервер на копії, щоб він застосував V3 і новіші міграції. Перевірте кількість записів і основні сценарії перед перенесенням оновлення на робочу БД.

## Створення подій, версія 1.1

Форма підтримує фото без порожніх заповнювачів, необов’язкові дату й час, часовий пояс, вибір точки або власної області на карті, адресний пошук, категорії й теги. Назва обов’язкова до 100 символів, опис — до 2000; дозволено 1–3 категорії, до 5 тегів по 30 символів і до 10 фотографій по 5 МБ. Перше фото в заданому порядку є обкладинкою. Для минулої дати форма просить підтвердження.

Режими розкладу API: `UNSPECIFIED` — без дати; `DATE` — `startsOn`, необов’язковий `endsOn` і `timeZone`; `DATETIME` — `startsAt`, необов’язковий `endsAt` і `timeZone`. Для календарних дат сервер обчислює часові межі в заданому поясі, а клієнт відображає саме календарні дні. Для фільтра активності подія без завершення вважається одноденною. Події без дати залишаються у загальних списках, але не потрапляють у вибірки за датами. Стрічка використовує справжній `createdAt`.

`clientRequestId` зберігається разом із чернеткою до першого запиту. Повторна публікація з тим самим ключем і вмістом повертає той самий ID. Інший вміст із тим самим ключем повертає 409, а повтор після видалення події — 410. Частково завантажені фото узгоджуються з сервером за `uploadId`, тому повтор не створює зайві події або фотографії.

Чернетки й копії вибраних фото зберігаються у внутрішньому сховищі Android окремо для кожного акаунта. Форма відновлюється після повторного відкриття; закриття форми зберігає введене. Для очищення є явна дія «Видалити чернетку». Після повного успіху локальні файли завантажених фото й чернетка очищуються. Хмарної синхронізації чернеток немає.

Пошук місць виконується кнопкою через `/api/locations/search`. Підтвердження результату — `/api/locations/resolve`, власна геометрія — `POST /api/locations`. Підтримані Point, LineString, MultiLineString, Polygon і MultiPolygon. Місця мають окремий тип, назву й адресу; геометрія перевіряється на координати, самоперетини та кількість точок. Карта показує межі й лінії, а просторовий пошук враховує всю геометрію.

Адаптер геокодування налаштовується через `APP_GEOCODING_URL` і `APP_GEOCODING_USER_AGENT`; за замовчуванням використовується публічний Nominatim. Його [умови використання](https://operations.osmfoundation.org/policies/nominatim/) вимагають усвідомленого вибору сервісу власником застосунку, ідентифікації клієнта, атрибуції, обмеження сумарного трафіку й забороняють автодоповнення через публічний API. Реалізація використовує ручний пошук, спільний ліміт до одного нового запиту за 1,1 секунди та кеш відповідей на 7 діб до 500 записів. Провайдер змінюється на сервері без нового APK. Якщо пошук недоступний, можна вибрати точку або намалювати область вручну.

Категорії спільні для подій і фільтрів; теги створюються при збереженні події та повторно використовуються після нормалізації. Фільтрація за кількома тегами знаходить збіг хоча б одного з них; категорії й теги разом застосовуються через AND. Пропозиції категорій надсилаються через `/api/event-taxonomy/category-requests`; користувач із роллю ADMIN підтверджує або відхиляє їх у розділі модерації.

Міграції V14–V19 зберігають наявні записи й додають нові поля. Телефон і дата народження необов’язкові; заповнені значення перевіряються на Android і сервері, майбутня дата народження відхиляється. Клієнтські моделі приймають nullable-поля. Поточний APK має `versionCode=3` і передає `X-Evmap-Client-Version: 3`. Production вимагає версію 3 за замовчуванням; `APP_MIN_CLIENT_VERSION` перевизначає цей поріг. Старішим клієнтам сервер відповідає кодом 426 `UPDATE_REQUIRED`. Для ручних API-запитів також потрібен цей заголовок; `/health` доступний без нього.

Перед випуском: резервна копія, перевірка міграцій на копії БД, збірка й установлення нового APK, оновлення сервера та перевірка основних сценаріїв. Попередній JAR для повернення має підтримувати нову схему й nullable-дані: просте повернення старої версії 1.0 після створення подій без дати не є сумісним відкатом.

Сценарій `deploy/lightsail/verify-event-form-migrations.sh` перевіряє V14–V19 на тимчасовій копії робочої БД: після завантаження сценарію й цих шести SQL-файлів на Lightsail запустіть `bash verify-event-form-migrations.sh /directory/with/migrations`. Він звіряє кількість користувачів, подій, фотографій і місць, потім видаляє тимчасову БД та дамп. Робочу БД не змінює.

## Автоматичні перевірки

На Windows `serverApp/scripts/test-password-reset.ps1` запускає всі серверні тести на тимчасовій PostgreSQL/PostGIS. CI виконує перевірки Android і сервера, включно з чистою БД та оновленням старих баз. SMTP у тестах підмінено. Інтеграційні тести сервера потребують `EVMAP_TEST_DB_URL`, яку задає тестовий сценарій або CI.

## AWS Lightsail

Розгортання у `eu-north-1`: `https://13.50.153.52/`, перевірка готовності — `GET /health`. Корінь `/` не є вебсторінкою; API використовує `/api/**`, WebSocket — `/ws`. Нова база містить довідники категорій і не містить демонстраційних акаунтів або подій.

Сервер `evmap-backend` використовує Ubuntu 24.04, Java 21, PostgreSQL 17/PostGIS, Nginx і systemd. Тариф `micro_3_0`: 1 ГБ RAM, 40 ГБ SSD, $7/місяць. Тариф 2 ГБ був недоступний для цього проєкту AWS. Пам’ять JVM обмежена, налаштовано 2 ГБ swap. Приватний bucket `evmap-backups-447935657035` коштує $1/місяць і включає 5 ГБ зберігання. Базова сума — $8/місяць до податків; перевищення квот зберігання, трафіку та листів оплачується окремо. AWS Budget `evmap-monthly` має ліміт $20 і фактичні сповіщення $15/$18 на `evntmap@gmail.com`, без віднімання кредитів. Ці сповіщення не зупиняють ресурси автоматично.

Статична IPv4 `evmap-ip` прикріплена до сервера. HTTP використовується для ACME-перевірки та перенаправлення на HTTPS. Довірений IP-сертифікат Let's Encrypt автоматично поновлюється таймером `evmap-cert-renew.timer` двічі на добу; його строк дії — приблизно 6 днів. База й Java API слухають лише `127.0.0.1`; ззовні відкриті 80/443 та SSH з IP `83.175.176.8/32`. Якщо ваша зовнішня IP зміниться, оновіть SSH-правило у Lightsail.

### Підключення Android

```powershell
cd mobileApp
.\gradlew.bat :app:assembleDebug -PevmapDebugApiUrl=https://13.50.153.52/
# Для release:
..\scripts\build_release.ps1 -ApiUrl https://13.50.153.52/
```

### Керування й оновлення

SSH-ключ зберігається поза репозиторієм: `%USERPROFILE%\.ssh\evmap-lightsail-eu-north-1.pem`. У PowerShell:

```powershell
$evmapKey = "$env:USERPROFILE/.ssh/evmap-lightsail-eu-north-1.pem"
ssh -i $evmapKey ubuntu@13.50.153.52
```

На сервері:

```bash
sudo systemctl status evmap
sudo journalctl -u evmap -n 100 --no-pager
sudo systemctl restart evmap
sudo systemctl list-timers 'evmap-*'
sudo /opt/certbot/bin/certbot renew --dry-run --no-random-sleep-on-renew
```

Для оновлення з кореня репозиторію, маючи JDK 21 у `JAVA_HOME`:

```powershell
.\deploy\lightsail\deploy.ps1 -IpAddress 13.50.153.52
```

Сценарій збирає JAR, чекає успішної резервної копії, завантажує JAR і перевіряє локальний та зовнішній `/health`. У разі невдалого запуску повертається попередній JAR. Міграції БД автоматично не відкочуються; перед змінами схеми потрібно перевіряти сумісність із попередньою версією. Секрети `/etc/evmap/app.env` мають права `0600`, фотографії зберігаються у `/var/lib/evmap/media`. Повторне розгортання їх зберігає. JVM не має прав змінювати JAR або файл секретів.

### Резервні копії й відновлення

`evmap-backup.timer` щодня о 03:00 UTC створює узгоджену копію PostgreSQL та медіа. Для цього застосунок короткочасно зупиняється і знову запускається. Копія надсилається у приватний bucket із шифруванням SSE-S3. Сервер отримує доступ через прикріплення Lightsail instance до bucket, без AWS access keys. Файли секретів не включаються. Локальні копії зберігаються до 3 діб, об’єкти `daily/*.tar.gz` у сховищі видаляються після 14 діб під час наступного успішного копіювання. Версіонування bucket вимкнене. Після збоїв копіювання потрібно перевірити його журнал і доступність сховища.

```bash
sudo systemctl start evmap-backup.service
sudo journalctl -u evmap-backup.service -n 30 --no-pager
sudo aws s3 ls s3://evmap-backups-447935657035/daily/ --region eu-north-1
```

Для відновлення завантажте вибрану копію на сервер у каталог із правами `0700`, розпакуйте та спочатку відновіть `database.dump` в **окрему порожню БД**. Створіть її з власником `evmap`, від адміністратора встановіть `postgis` і `pg_trgm` у `public`, а `pg_restore` запускайте від адміністратора з `--no-owner --no-privileges --role=evmap`, щоб таблиці належали користувачу застосунку. Перевірте записи та медіа. Потім зупиніть застосунок, збережіть поточну БД і медіа, перемкніть `SPRING_DATASOURCE_URL` на перевірену БД, відновіть `var/lib/evmap/media`, установіть власника `evmap:evmap` і запустіть застосунок. Поточна БД залишається доступною для повернення до попереднього стану. На новому сервері згенеруйте секрети через `bootstrap.sh` і налаштуйте SMTP; використання нових JWT/reset-ключів припиняє чинність попередніх сесій і запитів відновлення пароля.

### SMTP і перевірка запуску

Відправник `evntmap@gmail.com` підтверджений у SES `eu-north-1`. Окремий IAM-користувач `evmap-smtp` має лише `ses:SendRawEmail` для цієї адреси; політика прикріплена безпосередньо до користувача, оскільки новий AWS experience обмежує IAM-групи. SES працює у sandbox: листи можна надсилати лише підтвердженим адресам. Для довільних користувачів потрібен вихід SES із sandbox. SMTP-пароль зберігається у файлі середовища сервера, локальна приватна копія — `%USERPROFILE%\.ssh\evmap-smtp.env`.

Конфігурації у `deploy/lightsail` призначені для нової Ubuntu 24.04; початковий запуск — `sudo bash bootstrap.sh SENDER_EMAIL`, далі `configure-tls.sh STATIC_IPV4 EMAIL`, `install-backups.sh BUCKET` та `release.sh BOOT_JAR`. Перед цим потрібно створити Lightsail instance, прикріпити статичну IP, налаштувати firewall і приватний bucket, надати instance доступ до нього, перевірити SES і задати SMTP. `bootstrap.sh` зберігає наявні секрети, але повторне налаштування PostgreSQL перезапускає базу, тому його не слід використовувати як звичайне оновлення JAR.

`smoke-test.py` і `restore-test.py` перевіряють реальний сервер на тимчасових даних. Вони потребують root і явної email-адреси для тестових листів. Перевірено реєстрацію, вхід, події, PostGIS-пошук, фото з Bearer-авторизацією, чат через HTTPS/WSS і заборону чужого доступу, зміну пароля через SMTP, відкликання токенів, збереження даних після перезапуску й відновлення завантаженої хмарної копії в ізольовану БД.
