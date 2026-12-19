package pl.wsb.wypozyczalnia.domena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EncjaTest {

    // Prosta encja tylko na potrzeby testu
    private static class TestowaEncja extends Encja<IdSprzetu> {
        TestowaEncja(IdSprzetu id) {
            super(id);
        }
    }

    @Test
    @DisplayName("Encje z tym samym identyfikatorem są równe")
    void encjeZTymSamymIdSaRowne() {
        // given
        TestowaEncja a = new TestowaEncja(new IdSprzetu("S1"));
        TestowaEncja b = new TestowaEncja(new IdSprzetu("s1"));
        // when / then
        assertEquals(a, b);
    }

    @Test
    @DisplayName("Encje z różnymi identyfikatorami nie są równe")
    void encjeZRoznymIdNieSaRowne() {
        // given
        TestowaEncja a = new TestowaEncja(new IdSprzetu("S1"));
        TestowaEncja b = new TestowaEncja(new IdSprzetu("S2"));
        // when / then
        assertFalse(a.equals(b));
    }

    @Test
    @DisplayName("Encja bez identyfikatora jest odrzucona")
    void encjaBezIdJestOdrzucona() {
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> new TestowaEncja(null));
    }

    @Test
    @DisplayName("Pusty identyfikator jest odrzucony")
    void pustyIdentyfikatorJestOdrzucony() {
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> new IdKlienta("  "));
    }

    @Test
    @DisplayName("Identyfikator jest zapisywany wielkimi literami bez spacji")
    void identyfikatorJestNormalizowany() {
        // when
        IdWypozyczenia id = new IdWypozyczenia(" w7 ");
        // then
        assertEquals("W7", id.wartosc());
    }
}
