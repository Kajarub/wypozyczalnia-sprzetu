package pl.wsb.wypozyczalnia.domena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KlientTest {

    @Test
    @DisplayName("Poprawny klient ma imię, nazwisko i typ")
    void poprawnyKlient() {
        // when
        Klient klient = new Klient(new IdKlienta("K1"), " Anna Nowak ", TypKlienta.STUDENT);
        // then
        assertEquals("Anna Nowak", klient.imieINazwisko());
        assertEquals(TypKlienta.STUDENT, klient.typ());
    }

    @Test
    @DisplayName("Klient bez imienia i nazwiska jest odrzucony")
    void klientBezNazwiskaJestOdrzucony() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> new Klient(new IdKlienta("K2"), "", TypKlienta.STANDARDOWY));
    }

    @Test
    @DisplayName("Klient bez typu jest odrzucony")
    void klientBezTypuJestOdrzucony() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> new Klient(new IdKlienta("K3"), "Jan Kowalski", null));
    }
}
