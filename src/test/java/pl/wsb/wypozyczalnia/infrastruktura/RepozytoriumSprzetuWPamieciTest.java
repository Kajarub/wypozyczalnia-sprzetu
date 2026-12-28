package pl.wsb.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.Pieniadze;
import pl.wsb.wypozyczalnia.domena.Sprzet;
import pl.wsb.wypozyczalnia.domena.WyjatekDomenowy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepozytoriumSprzetuWPamieciTest {

    private final RepozytoriumSprzetuWPamieci repozytorium = new RepozytoriumSprzetuWPamieci();

    @Test
    @DisplayName("Zapisany sprzęt można znaleźć po identyfikatorze")
    void zapisanySprzetMoznaZnalezc() {
        // given
        Sprzet narty = new Sprzet(new IdSprzetu("S1"), "Narty Atomic 170", Pieniadze.zlote("60"));
        // when
        repozytorium.zapisz(narty);
        // then
        assertEquals(narty, repozytorium.pobierz(new IdSprzetu("S1")));
    }

    @Test
    @DisplayName("Brak sprzętu daje pusty Optional, a pobierz rzuca wyjątek")
    void brakSprzetu() {
        // when / then
        assertTrue(repozytorium.znajdz(new IdSprzetu("S9")).isEmpty());
        assertThrows(WyjatekDomenowy.class, () -> repozytorium.pobierz(new IdSprzetu("S9")));
    }

    @Test
    @DisplayName("Lista dostępnych pomija wypożyczony sprzęt")
    void dostepnePomijajaWypozyczony() {
        // given
        Sprzet narty = new Sprzet(new IdSprzetu("S1"), "Narty Atomic 170", Pieniadze.zlote("60"));
        Sprzet rower = new Sprzet(new IdSprzetu("S2"), "Rower górski", Pieniadze.zlote("40"));
        repozytorium.zapisz(narty);
        repozytorium.zapisz(rower);
        narty.wypozycz();
        // when / then
        assertEquals(1, repozytorium.dostepne().size());
        assertEquals(2, repozytorium.wszystkie().size());
    }
}
