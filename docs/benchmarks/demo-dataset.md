# Zbiór demonstracyjny i pomiar wyszukiwania na mapie

Generator tworzy 500 kont, po trzy wydarzenia i od dwóch do ośmiu komentarzy na konto. Dodaje także oceny, obserwacje, udostępnienia, listy wydarzeń i rozmowy. Każde konto otrzymuje awatar, każde wydarzenie zdjęcie, a 50 wydarzeń otrzymuje galerie z trzema zdjęciami.

## Przygotowanie obrazów

Wymagany jest Python 3.10+ z Pillow. Skrypt nie modyfikuje plików źródłowych. Obrazy w `tmp/` są pomijane przez Git.

```powershell
python -m pip install Pillow
python scripts/seed_demo.py prepare --photos 'C:\zdjecia\wydarzenia' --output tmp/demo/assets
```

Parametr `--categories` przyjmuje plik CSV z kolumnami `original,category,source`. W `original` podaj pełną nazwę zdjęcia z rozszerzeniem, w `category` nazwę kategorii z aplikacji albo `exclude`, a w `source` adres oryginału, jeśli jest znany. Zdjęcia bez przypisania trafiają do kategorii „Inne” (`Інше`). Do wygenerowania galerii potrzebna jest pula co najmniej trzech różnych zdjęć w kategorii lub puli zapasowej. Można przygotować pakiet na Windowsie i przenieść gotowy katalog `assets` na inną maszynę.

## Start i weryfikacja

Przygotuj JDK 21, lokalny PostgreSQL z PostGIS i `pg_trgm` oraz konto uprawnione do utworzenia bazy i rozszerzeń. Przy uwierzytelnianiu hasłem ustaw `PGPASSWORD` w terminalach uruchamiających skrypty. Polecenia wykonaj z głównego katalogu repozytorium. Dopasuj `--pg-user` i `--pg-port` do lokalnej instancji.

```powershell
.\serverApp\gradlew.bat -p serverApp bootJar
python scripts/test_api.py --database evmap_demo_test --port 18091 --pg-user reset_test --state tmp/demo/state.json
```

Po komunikacie `Ready` uruchom w drugim terminalu następujące polecenia.

```powershell
python scripts/seed_demo.py seed --state tmp/demo/state.json --assets tmp/demo/assets --date 2026-12-10 --dry-run
python scripts/seed_demo.py seed --state tmp/demo/state.json --assets tmp/demo/assets --date 2026-12-10
python scripts/seed_demo.py verify --state tmp/demo/state.json --output tmp/demo/verification.json
```

Zmień `--date`, aby ustawić datę odniesienia wydarzeń. Ten sam pakiet, data i `--seed` odtwarzają treść zbioru. Ponowne wywołanie `seed` wykrywa wcześniejszy import. Do ponownego utworzenia wybranej bazy testowej służy `test_api.py --reset`. API nasłuchuje na `127.0.0.1`. Konto `demo001` ma hasło `EvmapDemo2026!`.

Domyślna konfiguracja aplikacji Android w wariancie debug używa portu `8080`. Uruchom API z `--port 8080` albo zbuduj APK z parametrem Gradle `-PevmapDebugApiUrl=http://10.0.2.2:18091/`.

## Pomiar API mapy

```powershell
python scripts/benchmark_map.py --state tmp/demo/state.json --requests 60 --concurrency 5 --warmup 15
```

Skrypt mierzy wyszukiwanie w promieniu, widok mapy, klastry, filtry kategorii i tagu oraz wyszukiwanie tekstowe z filtrami i bez nich. Odczytuje istniejący zbiór i nie generuje dodatkowych wydarzeń. Raport `tmp/demo/benchmark/results.json` zawiera p50, p95, odsetek błędów i przepustowość. `explain-1500.json` zawiera plan pomocniczego zapytania przestrzennego `ST_DWithin`. Pomiar nie obejmuje renderowania mapy w Androidzie ani pobierania zdjęć.
