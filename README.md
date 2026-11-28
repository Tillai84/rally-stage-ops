# RallyStageOps

Konzolos, Java 17 alapú rally időmérő és eredménykezelő alkalmazás objektumorientált szemléletben, Maven build rendszerrel.
A README, a UML diagram, a gitignore, a LICENSE, a pom, illetve a TextRallyRepository eredmenyek.txt-be való kiíratás része AI segítségével készült.

## Főbb funkciók

- **Versenykezelés:** első indításkor (mentett adat hiányában) új verseny elnevezése, valamint a verseny alaphelyzetbe állítása (`Reset`) és előre feltöltött `Demo` adatok betöltése.
- **Gyorsasági szakaszok (SS):** szakaszok felvétele sorszámmal, névvel, hosszal (km) és burkolattal.
- **Nevezés és autókategóriák:** három eltérő kategória kezelése (`Rally1`, `Group A Historic`, `2WD Rally4`), kategóriánként eltérő nevezési díjjal (`1500` / `800` / `500 EUR`), pilóta és navigátor adatokkal.
- **Időmérés, büntetések és DNF:** szakaszidők rögzítése másodpercben (`378.4`) vagy `perc:másodperc.tized` (`6:18.4`) formátumban, időbüntetések kezelése és párosok kiesésének (`DNF`) regisztrálása.
- **Ranglista és rendezés:** összesített állás megjelenítése (aktív párosok előre → több teljesített szakasz → kisebb összidő → kisebb rajtszám), futásidőben váltható rendezési stratégiával (összidő vagy rajtszám szerint), plusz az összesített nevezési díj kiszámítása.
- **WRC ponttáblázat:** pontok kiosztása az első 10 célba érő párosnak (`25-18-15-12-10-8-6-4-2-1`).
- **Automatikus fájlkezelés:** induláskor visszatölti a `rally_data.txt` tartalmát, kilépéskor (`0`) pedig elmenti a nyers adatokat (`rally_data.txt`) és egy emberileg olvasható, kategóriánkénti összesített és gyorsaságikra bontott eredménylistát (`rally_eredmenyek.txt`).

## Architektúra és csomagszerkezet

```text
src/main/java/hu/rallyops/
├── Main.java                       # Belépési pont, rétegek összekötése és induló betöltés
├── domain/                         # Tartománymodell
│   ├── RallyCar.java               # Absztrakt ősosztály közös állapotokkal és getEntryFeeEur() metódussal
│   ├── Rally1Car.java              # Konkrét kategória (1500 EUR)
│   ├── GroupACar.java              # Konkrét kategória (800 EUR)
│   ├── TwoWheelDriveCar.java       # Konkrét kategória (500 EUR)
│   ├── SpecialStage.java           # Gyorsasági szakasz (Java record)
│   ├── StageResult.java            # Rögzített szakaszidő és büntetés (Java record)
│   ├── StandingEntry.java          # Ranglista bejegyzés (Java record, Comparable)
│   └── RallyEvent.java             # Verseny aggregátum és üzleti szabályok
├── exception/
│   └── RallyDomainException.java   # Saját checked domain kivétel
├── strategy/
│   └── StandingsSortStrategy.java  # Strategy interfész (TotalTime, CarNumber)
├── persistence/
│   └── TextRallyRepository.java    # Fájlba írás és visszaolvasás (try-with-resources)
├── service/
│   └── RallyService.java           # Alkalmazáslogika, pontszámítás, demo adatok
└── ui/
    └── ConsoleApp.java             # Konzolos menü és bemenet-validáció
