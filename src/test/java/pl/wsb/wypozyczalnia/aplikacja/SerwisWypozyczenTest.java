package pl.wsb.wypozyczalnia.aplikacja;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.*;
import pl.wsb.wypozyczalnia.domena.cennik.FabrykaPolitykiCenowej;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaDostepnosciSprzetu;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaLimituAktywnychWypozyczen;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaWypozyczenia;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumKlientowWPamieci;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumSprzetuWPamieci;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumWypozyczenWPamieci;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SerwisWypozyczenTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);
    private static final OkresWypozyczenia TRZY_DNI = new OkresWypozyczenia(START, START.plusDays(3));

    private RepozytoriumSprzetuWPamieci sprzet;
    private RepozytoriumWypozyczenWPamieci wypozyczenia;
    private SerwisWypozyczen serwis;

    @BeforeEach
    void przygotuj() {
        RepozytoriumKlientowWPamieci klienci = new RepozytoriumKlientowWPamieci();
        sprzet = new RepozytoriumSprzetuWPamieci();
        wypozyczenia = new RepozytoriumWypozyczenWPamieci();
        klienci.zapisz(new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STANDARDOWY));
        klienci.zapisz(new Klient(new IdKlienta("K2"), "Jan Kowalski", TypKlienta.STUDENT));
        for (int i = 1; i <= 6; i++) {
            sprzet.zapisz(new Sprzet(new IdSprzetu("S" + i), "Rower " + i, Pieniadze.zlote("40")));
        }
        RegulaWypozyczenia reguly = new RegulaDostepnosciSprzetu();
        reguly.ustawNastepna(new RegulaLimituAktywnychWypozyczen());
        serwis = new SerwisWypozyczen(klienci, sprzet, wypozyczenia, new FabrykaPolitykiCenowej(), reguly);
    }

    private List<IdSprzetu> ids(String... id) {
        return java.util.Arrays.stream(id).map(IdSprzetu::new).toList();
    }

    @Test
    @DisplayName("Udane wypożyczenie zapisuje je i oznacza sprzęt jako wypożyczony")
    void udaneWypozyczenie() {
        // when
        Wypozyczenie w = serwis.wypozycz(new IdKlienta("K1"), ids("S1", "S2"), TRZY_DNI);
        // then
        assertEquals(Pieniadze.zlote("240"), w.koszt());
        assertEquals(StatusSprzetu.WYPOZYCZONY, sprzet.pobierz(new IdSprzetu("S1")).status());
        assertEquals(1, wypozyczenia.wszystkie().size());
    }

    @Test
    @DisplayName("Student dostaje politykę studencką z fabryki")
    void studentMaRabat() {
        // when
        Wypozyczenie w = serwis.wypozycz(new IdKlienta("K2"), ids("S1"), TRZY_DNI);
        // then: 120 zł minus 20%
        assertEquals(Pieniadze.zlote("96"), w.koszt());
    }

    @Test
    @DisplayName("Wypożyczonego sprzętu nie można wypożyczyć drugi raz")
    void niedostepnySprzetOdrzucony() {
        // given
        serwis.wypozycz(new IdKlienta("K1"), ids("S1"), TRZY_DNI);
        // when / then
        assertThrows(SprzetNiedostepnyWyjatek.class,
                () -> serwis.wypozycz(new IdKlienta("K2"), ids("S1"), TRZY_DNI));
        assertEquals(1, wypozyczenia.wszystkie().size());
    }

    @Test
    @DisplayName("Trzecie aktywne wypożyczenie klienta jest odrzucone")
    void limitAktywnychWypozyczen() {
        // given
        serwis.wypozycz(new IdKlienta("K1"), ids("S1"), TRZY_DNI);
        serwis.wypozycz(new IdKlienta("K1"), ids("S2"), TRZY_DNI);
        // when / then
        assertThrows(LimitWypozyczenPrzekroczonyWyjatek.class,
                () -> serwis.wypozycz(new IdKlienta("K1"), ids("S3"), TRZY_DNI));
    }

    @Test
    @DisplayName("Cztery sztuki są odrzucone, a sprzęt zostaje dostępny")
    void czteryPozycjeOdrzucone() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> serwis.wypozycz(new IdKlienta("K1"), ids("S1", "S2", "S3", "S4"), TRZY_DNI));
        assertEquals(6, sprzet.dostepne().size());
        assertEquals(0, wypozyczenia.wszystkie().size());
    }

    @Test
    @DisplayName("Nieznany klient jest odrzucony")
    void nieznanyKlient() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> serwis.wypozycz(new IdKlienta("K9"), ids("S1"), TRZY_DNI));
    }
}
