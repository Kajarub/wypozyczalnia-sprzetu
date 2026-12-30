package pl.wsb.wypozyczalnia.domena.reguly;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.LimitWypozyczenPrzekroczonyWyjatek;
import pl.wsb.wypozyczalnia.domena.Pieniadze;
import pl.wsb.wypozyczalnia.domena.Sprzet;
import pl.wsb.wypozyczalnia.domena.SprzetNiedostepnyWyjatek;
import pl.wsb.wypozyczalnia.domena.TypKlienta;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

class RegulyWypozyczeniaTest {

    private final Klient anna = new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STANDARDOWY);

    private RegulaWypozyczenia lancuch() {
        RegulaWypozyczenia reguly = new RegulaDostepnosciSprzetu();
        reguly.ustawNastepna(new RegulaLimituAktywnychWypozyczen());
        return reguly;
    }

    private Sprzet rower(String id) {
        return new Sprzet(new IdSprzetu(id), "Rower górski", Pieniadze.zlote("40"));
    }

    @Test
    @DisplayName("Dostępny sprzęt i 1 aktywne wypożyczenie - wniosek przechodzi")
    void poprawnyWniosekPrzechodzi() {
        // given
        WniosekOWypozyczenie wniosek = new WniosekOWypozyczenie(anna, List.of(rower("S1")), 1);
        // when / then: brak wyjątku
        lancuch().sprawdz(wniosek);
    }

    @Test
    @DisplayName("Wypożyczony sprzęt - wniosek odrzucony")
    void niedostepnySprzetJestOdrzucony() {
        // given
        Sprzet rower = rower("S1");
        rower.wypozycz();
        WniosekOWypozyczenie wniosek = new WniosekOWypozyczenie(anna, List.of(rower), 0);
        // when / then
        assertThrows(SprzetNiedostepnyWyjatek.class, () -> lancuch().sprawdz(wniosek));
    }

    @Test
    @DisplayName("Klient z 2 aktywnymi wypożyczeniami - trzecie odrzucone")
    void przekroczonyLimitJestOdrzucony() {
        // given
        WniosekOWypozyczenie wniosek = new WniosekOWypozyczenie(anna, List.of(rower("S1")), 2);
        // when / then
        assertThrows(LimitWypozyczenPrzekroczonyWyjatek.class, () -> lancuch().sprawdz(wniosek));
    }
}
