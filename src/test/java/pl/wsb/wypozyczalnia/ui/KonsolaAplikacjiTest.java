package pl.wsb.wypozyczalnia.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.aplikacja.SerwisWypozyczen;
import pl.wsb.wypozyczalnia.aplikacja.SerwisZwrotow;
import pl.wsb.wypozyczalnia.domena.cennik.FabrykaPolitykiCenowej;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaDostepnosciSprzetu;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaWypozyczenia;
import pl.wsb.wypozyczalnia.infrastruktura.DaneStartowe;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumKlientowWPamieci;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumSprzetuWPamieci;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumWypozyczenWPamieci;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class KonsolaAplikacjiTest {

    // Uruchamia konsolę z podanymi linijkami wejścia i zwraca to, co wypisała
    static String uruchom(String... linie) {
        RepozytoriumKlientowWPamieci klienci = new RepozytoriumKlientowWPamieci();
        RepozytoriumSprzetuWPamieci sprzet = new RepozytoriumSprzetuWPamieci();
        RepozytoriumWypozyczenWPamieci wypozyczenia = new RepozytoriumWypozyczenWPamieci();
        DaneStartowe.zaladuj(klienci, sprzet);
        RegulaWypozyczenia reguly = new RegulaDostepnosciSprzetu();
        SerwisWypozyczen sw = new SerwisWypozyczen(klienci, sprzet, wypozyczenia, new FabrykaPolitykiCenowej(), reguly);
        SerwisZwrotow sz = new SerwisZwrotow(wypozyczenia, sprzet);

        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        Scanner wejscie = new Scanner(String.join("\n", linie) + "\n");
        new KonsolaAplikacji(wejscie, new PrintStream(bufor, true, StandardCharsets.UTF_8), sw, sz).uruchom();
        return bufor.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Wypożyczenie i zwrot przez menu konsoli")
    void wypozyczenieIZwrot() {
        // when: narty S1 po 60 zł na 3 dni, zwrot 1 dzień po terminie
        String wynik = uruchom("1", "K1", "S1", "2027-01-10", "2027-01-13",
                "2", "W1", "2027-01-14", "0");
        // then
        assertTrue(wynik.contains("Utworzono wypożyczenie W1, koszt: 180.00 zł"));
        assertTrue(wynik.contains("Kara: 30.00 zł, do zapłaty: 210.00 zł"));
    }

    @Test
    @DisplayName("Błąd domenowy jest pokazany jako komunikat")
    void bladDomenowyJestKomunikatem() {
        // when: S5 jest w serwisie
        String wynik = uruchom("1", "K1", "S5", "2027-01-10", "2027-01-13", "0");
        // then
        assertTrue(wynik.contains("Błąd: Sprzęt S5 jest niedostępny"));
    }

    @Test
    @DisplayName("Lista sprzętu pokazuje status każdej sztuki")
    void listaSprzetuPokazujeStatus() {
        // when
        String wynik = uruchom("3", "0");
        // then
        assertTrue(wynik.contains("S1 | Narty Atomic 170 | 60.00 zł/dzień | DOSTEPNY"));
        assertTrue(wynik.contains("S5 | Narty Rossignol 160 | 55.00 zł/dzień | W_SERWISIE"));
    }

    @Test
    @DisplayName("Historia klienta pokazuje jego wypożyczenia")
    void historiaKlienta() {
        // when: K1 wypożycza S1, potem sprawdzamy historię K1 i K3
        String wynik = uruchom("1", "K1", "S1", "2027-01-10", "2027-01-13",
                "4", "K1", "4", "K3", "0");
        // then
        assertTrue(wynik.contains("W1 | 2027-01-10 - 2027-01-13 | AKTYWNE | koszt: 180.00 zł"));
        assertTrue(wynik.contains("Klient K3 nie ma jeszcze wypożyczeń"));
    }

    @Test
    @DisplayName("Zła data nie przerywa programu i wraca do menu")
    void zlaDataWracaDoMenu() {
        // when: data słownie, potem lista sprzętu
        String wynik = uruchom("1", "K1", "S1", "jutro", "3", "0");
        // then
        assertTrue(wynik.contains("Błąd: Niepoprawna data \"jutro\", użyj formatu RRRR-MM-DD"));
        assertTrue(wynik.contains("S1 | Narty Atomic 170 | 60.00 zł/dzień | DOSTEPNY"));
    }

    @Test
    @DisplayName("Litery zamiast numeru opcji i pusta opcja dają komunikat")
    void nieznanaIPustaOpcja() {
        // when
        String wynik = uruchom("abc", "", "0");
        // then
        assertTrue(wynik.contains("Nieznana opcja: abc"));
        assertTrue(wynik.contains("Nie wybrano opcji, wpisz numer z menu"));
    }

    @Test
    @DisplayName("Puste id klienta daje komunikat błędu")
    void pusteIdKlienta() {
        // when
        String wynik = uruchom("4", "", "0");
        // then
        assertTrue(wynik.contains("Błąd: Identyfikator klienta nie może być pusty"));
    }
}
