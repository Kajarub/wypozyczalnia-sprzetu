# Wypożyczalnia sprzętu sportowego

Aplikacja konsolowa w Javie 21 (Maven) – projekt zaliczeniowy z Zaawansowanych technik obiektowych.
Pracownik wypożycza klientom sprzęt, system liczy koszt z rabatami, nalicza karę za spóźniony zwrot
i sam kieruje sprzęt do serwisu po 5 wypożyczeniach. Dane są trzymane w pamięci.

## Wymagania
- JDK 21 lub nowszy
- Maven nie jest potrzebny – projekt zawiera Maven Wrapper (`mvnw`)

## Budowanie i uruchomienie
```
mvnw.cmd package                          (Windows)
./mvnw package                            (Linux / macOS)
java -jar target/wypozyczalnia-1.0.jar
```

## Menu
| Opcja | Działanie |
|---|---|
| 1 | Wypożycz sprzęt: id klienta, id sprzętu po przecinku, daty `RRRR-MM-DD` |
| 2 | Zwróć sprzęt: id wypożyczenia i data zwrotu |
| 3 | Lista sprzętu ze statusem i liczbą wypożyczeń |
| 4 | Historia wypożyczeń klienta |
| 0 | Wyjście |

Dane startowe: klienci K1 (standardowy), K2 i K3 (studenci); sprzęt S1–S5, S5 jest w serwisie.

## Reguły biznesowe (skrót)
- Wypożyczenie trwa od 1 do 14 dni i ma od 1 do 3 pozycji.
- Klient może mieć najwyżej 2 aktywne wypożyczenia.
- Sprzęt w serwisie lub już wypożyczony nie może być wypożyczony.
- Rabaty: 10% przy co najmniej 7 dniach, dodatkowo 20% dla studenta.
- Kara za spóźnienie: 50% stawki dziennej za każdy dzień i każdą pozycję.

## Testy
```
mvnw.cmd test                             (Windows)
./mvnw test                               (Linux / macOS)
```
- Testy jednostkowe JUnit 5 dla domeny, aplikacji, infrastruktury i konsoli.
- `ScenariuszeBddTest` – 3 scenariusze BDD (given / when / then) opisane w dokumentacji.
- `KaraZaSpoznienieTest` – test pisany w cyklu TDD (najpierw czerwony commit, potem zielony).

## Struktura pakietów
- `domena` – encje, obiekty wartości, wyjątki, `cennik` (Strategia, Fabryka), `reguly` (Łańcuch odpowiedzialności)
- `aplikacja` – serwisy wypożyczeń i zwrotów, obserwatorzy zwrotów (Obserwator)
- `infrastruktura` – repozytoria w pamięci (generyczne `RepozytoriumWPamieci`), dane startowe, dziennik zdarzeń
- `ui` – konsola i polecenia menu (Polecenie)
- `Main` – składa wszystkie obiekty ręcznie, bez kontenera DI
