package pl.wsb.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DaneStartoweTest {

    @Test
    @DisplayName("Dane startowe: 3 klientów, 5 sztuk sprzętu, z czego 4 dostępne")
    void daneStartowe() {
        // given
        RepozytoriumKlientowWPamieci klienci = new RepozytoriumKlientowWPamieci();
        RepozytoriumSprzetuWPamieci sprzet = new RepozytoriumSprzetuWPamieci();
        // when
        DaneStartowe.zaladuj(klienci, sprzet);
        // then
        assertEquals(3, klienci.wszystkie().size());
        assertEquals(5, sprzet.wszystkie().size());
        assertEquals(4, sprzet.dostepne().size());
    }
}
