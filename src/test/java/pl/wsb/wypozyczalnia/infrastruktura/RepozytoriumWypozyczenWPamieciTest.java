package pl.wsb.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.IdWypozyczenia;
import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.OkresWypozyczenia;
import pl.wsb.wypozyczalnia.domena.TypKlienta;
import pl.wsb.wypozyczalnia.domena.Wypozyczenie;
import pl.wsb.wypozyczalnia.domena.cennik.PolitykaStandardowa;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RepozytoriumWypozyczenWPamieciTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);

    private final RepozytoriumWypozyczenWPamieci repozytorium = new RepozytoriumWypozyczenWPamieci();
    private final Klient anna = new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STANDARDOWY);
    private final Klient jan = new Klient(new IdKlienta("K2"), "Jan Kowalski", TypKlienta.STUDENT);

    private Wypozyczenie wypozyczenie(String id, Klient klient) {
        return new Wypozyczenie(new IdWypozyczenia(id), klient,
                new OkresWypozyczenia(START, START.plusDays(2)), new PolitykaStandardowa());
    }

    @Test
    @DisplayName("Aktywne wypożyczenia są filtrowane po kliencie")
    void aktywneWypozyczeniaKlienta() {
        // given
        repozytorium.zapisz(wypozyczenie("W1", anna));
        repozytorium.zapisz(wypozyczenie("W2", anna));
        repozytorium.zapisz(wypozyczenie("W3", jan));
        // when / then
        assertEquals(2, repozytorium.aktywneKlienta(anna.id()).size());
        assertEquals(1, repozytorium.aktywneKlienta(jan.id()).size());
    }

    @Test
    @DisplayName("Klient bez wypożyczeń ma pustą listę aktywnych")
    void klientBezWypozyczen() {
        // when / then
        assertEquals(0, repozytorium.aktywneKlienta(new IdKlienta("K9")).size());
    }
}
