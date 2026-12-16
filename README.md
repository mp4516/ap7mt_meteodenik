# MeteoDeník

Android aplikace pro vyhledávání a ukládání měst, aktuální počasí, historii posledních sedmi dní a export do CSV. Lokality se rozlišují podle ID, takže lze uložit i města stejného jména. Poslední stažená data zůstávají dostupná bez internetu.

## Spuštění

Otevřete projekt v Android Studiu s JDK 17 a Android SDK 36. Aplikace podporuje Android 8 a novější; API klíč nepotřebuje.

```powershell
.\gradlew.bat assembleDebug
```

## Struktura

- `ui`: obrazovky v Jetpack Compose a společný ViewModel.
- `data`: Repository, Retrofit a lokální databáze Room. Obrazovky sledují uložená data z databáze; obnova je aktualizuje přes API.
- `model`: města a údaje počasí.
- `share`: CSV a sdílení přes FileProvider. Export se ukládá do cache aplikace a při dalším exportu se přepíše.

## Zdroje dat

Počasí poskytuje [Open-Meteo](https://open-meteo.com/en/docs), vyhledávání lokalit jeho [Geocoding API](https://open-meteo.com/en/docs/geocoding-api) nad GeoNames. Historie obsahuje denní minimum a maximum z archivovaných modelových výstupů, nikoli náhodná data nebo měření místní stanice. Teploty jsou v °C.

## Testování

```powershell
.\gradlew.bat testDebugUnitTest lintDebug
.\gradlew.bat connectedDebugAndroidTest
```

Druhý příkaz vyžaduje spuštěný emulátor nebo připojené zařízení. Testy pokrývají mapování API, CSV, chybové stavy, ukládání po restartu bez sítě, stejnojmenná města, navigaci a sdílení souboru. Release APK sestavíte příkazem `assembleRelease`; před distribucí vyžaduje vlastní podpis.
