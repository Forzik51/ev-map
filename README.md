# EV Map

Aplikacja na Androida do publikowania i wyszukiwania wydarzeń na mapie. Użytkownicy mogą filtrować wyniki, zapisywać wydarzenia na listach, oceniać je, komentować i rozmawiać na czacie.

- [mobileApp](mobileApp) – aplikacja w Kotlinie z Jetpack Compose i MapLibre.
- [serverApp](serverApp) – API REST i WebSocket w Kotlinie oraz Spring Boot. Dane przechowuje PostgreSQL z PostGIS, a migracje wykonuje Flyway.

## Uruchomienie lokalne

Wymagania obejmują JDK 21, Android SDK 35 oraz PostgreSQL 17 z rozszerzeniami PostGIS i pg_trgm.

1. Utwórz lokalną bazę w `psql` jako administrator.

   ```sql
   CREATE ROLE evmap LOGIN PASSWORD 'evmap';
   CREATE DATABASE evmap OWNER evmap;
   \connect evmap
   CREATE EXTENSION IF NOT EXISTS postgis;
   CREATE EXTENSION IF NOT EXISTS pg_trgm;
   ```

2. Z katalogu głównego projektu uruchom API w PowerShellu.

   ```powershell
   $env:SPRING_PROFILES_ACTIVE = 'local'
   .\serverApp\gradlew.bat -p serverApp bootRun
   ```

   Flyway przygotuje schemat przy pierwszym uruchomieniu. Stan API  `GET http://localhost:8080/health`.

3. W Android Studio, wybierz JDK 21 dla Gradle i uruchom `debug` na emulatorze. Domyślny adres API widziany z emulatora to `http://10.0.2.2:8080/`.

Po pierwszym uruchomieniu możesz wczytać [dane demonstracyjne](serverApp/scripts/demo.sql) do lokalnej bazy `evmap` przez `psql`. Konto demonstracyjne to `evmap-demo`, a hasło to `EvmapDemo2026!`.

## Testy i wydanie

```powershell
.\mobileApp\gradlew.bat -p mobileApp :app:testDebugUnitTest
.\scripts\build_release.ps1 -ApiUrl https://api.example.com/
```

Druga komenda wymaga klucza wydania i adresu HTTPS twojego API. Zapisuje podpisany plik APK w `mobileApp/app/build/outputs/apk/release/`. Nowy klucz lokalny można utworzyć skryptem [init_release_signing.ps1](scripts/init_release_signing.ps1).

Dodatkowe materiały to [wyniki pomiarów mapy](docs/benchmarks), [skrypty wdrożenia na AWS Lightsail](deploy/lightsail).
