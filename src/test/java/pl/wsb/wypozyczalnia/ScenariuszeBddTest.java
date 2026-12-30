package pl.wsb.wypozyczalnia;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.aplikacja.SerwisWypozyczen;
import pl.wsb.wypozyczalnia.aplikacja.SerwisZwrotow;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

// Scenariusze BDD z dokumentacji: Zakładając / Gdy / Wtedy
class ScenariuszeBddTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);
    private static final IdKlienta KLIENT = new IdKlienta("K1");

    private RepozytoriumSprzetuWPamieci sprzet;
    private RepozytoriumWypozyczenWPamieci wypozyczenia;
    private SerwisWypozyczen serwisWypozyczen;
    private SerwisZwrotow serwisZwrotow;

    @BeforeEach
    void przygotuj() {
        RepozytoriumKlientowWPamieci klienci = new RepozytoriumKlientowWPamieci();
        sprzet = new RepozytoriumSprzetuWPamieci();
        wypozyczenia = new RepozytoriumWypozyczenWPamieci();
        klienci.zapisz(new Klient(KLIENT, "Anna Nowak", TypKlienta.STANDARDOWY));
        RegulaWypozyczenia reguly = new RegulaDostepnosciSprzetu();
        reguly.ustawNastepna(new RegulaLimituAktywnychWypozyczen());
        serwisWypozyczen = new SerwisWypozyczen(klienci, sprzet, wypozyczenia, new FabrykaPolitykiCenowej(), reguly);
        serwisZwrotow = new SerwisZwrotow(wypozyczenia, sprzet);
    }

    private Sprzet dodajSprzet(String id, String nazwa, String stawka) {
        Sprzet s = new Sprzet(new IdSprzetu(id), nazwa, Pieniadze.zlote(stawka));
        sprzet.zapisz(s);
        return s;
    }

    @Test
    @DisplayName("Scenariusz 1: wypożyczenie sprzętu w serwisie jest odrzucone")
    void wypozyczenieSprzetuWSerwisieJestOdrzucone() {
        // given: narty Atomic 170 mają status W_SERWISIE
        Sprzet narty = dodajSprzet("S1", "Narty Atomic 170", "60");
        narty.przekazDoSerwisu();

        // when: pracownik próbuje wypożyczyć je klientowi
        SprzetNiedostepnyWyjatek wyjatek = assertThrows(SprzetNiedostepnyWyjatek.class,
                () -> serwisWypozyczen.wypozycz(KLIENT, List.of(narty.id()),
                        new OkresWypozyczenia(START, START.plusDays(2))));

        // then: komunikat o niedostępnym sprzęcie, status bez zmian, brak wypożyczenia
        assertTrue(wyjatek.getMessage().contains("niedostępny"));
        assertEquals(StatusSprzetu.W_SERWISIE, narty.status());
        assertTrue(wypozyczenia.wszystkie().isEmpty());
    }

    @Test
    @DisplayName("Scenariusz 2: trzecie aktywne wypożyczenie klienta jest odrzucone")
    void trzecieAktywneWypozyczenieKlientaJestOdrzucone() {
        // given: klient ma już 2 aktywne wypożyczenia
        OkresWypozyczenia okres = new OkresWypozyczenia(START, START.plusDays(2));
        dodajSprzet("S1", "Rower 1", "40");
        dodajSprzet("S2", "Rower 2", "40");
        dodajSprzet("S3", "Rower 3", "40");
        serwisWypozyczen.wypozycz(KLIENT, List.of(new IdSprzetu("S1")), okres);
        serwisWypozyczen.wypozycz(KLIENT, List.of(new IdSprzetu("S2")), okres);

        // when: pracownik próbuje utworzyć trzecie wypożyczenie
        LimitWypozyczenPrzekroczonyWyjatek wyjatek = assertThrows(LimitWypozyczenPrzekroczonyWyjatek.class,
                () -> serwisWypozyczen.wypozycz(KLIENT, List.of(new IdSprzetu("S3")), okres));

        // then: komunikat o limicie, klient dalej ma 2 aktywne wypożyczenia
        assertTrue(wyjatek.getMessage().contains("limit"));
        assertEquals(2, wypozyczenia.aktywneKlienta(KLIENT).size());
    }

    @Test
    @DisplayName("Scenariusz 3: spóźniony zwrot nalicza karę")
    void spoznionyZwrotNaliczaKare() {
        // given: klient wypożyczył rower po 40 zł na 3 dni
        dodajSprzet("S1", "Rower górski Kross", "40");
        Wypozyczenie w = serwisWypozyczen.wypozycz(KLIENT, List.of(new IdSprzetu("S1")),
                new OkresWypozyczenia(START, START.plusDays(3)));
        assertEquals(Pieniadze.zlote("120"), w.koszt());

        // when: zwraca go 2 dni po planowanej dacie końca
        Wypozyczenie zwrocone = serwisZwrotow.zwroc(w.id(), START.plusDays(5));

        // then: kara 40 zł (2 × 20 zł), należność 160 zł
        assertEquals(Pieniadze.zlote("40"), zwrocone.kara());
        assertEquals(Pieniadze.zlote("160"), zwrocone.naleznosc());
    }
}
