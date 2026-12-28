package pl.wsb.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.TypKlienta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepozytoriumKlientowWPamieciTest {

    private final RepozytoriumKlientowWPamieci repozytorium = new RepozytoriumKlientowWPamieci();

    @Test
    @DisplayName("Zapisanego klienta można znaleźć po identyfikatorze")
    void zapisanegoKlientaMoznaZnalezc() {
        // given
        Klient anna = new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STUDENT);
        // when
        repozytorium.zapisz(anna);
        // then
        assertEquals(anna, repozytorium.pobierz(new IdKlienta("K1")));
    }

    @Test
    @DisplayName("Brak klienta daje pusty Optional")
    void brakKlientaDajePustyOptional() {
        // when / then
        assertTrue(repozytorium.znajdz(new IdKlienta("K9")).isEmpty());
    }
}
