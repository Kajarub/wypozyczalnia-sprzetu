package pl.wsb.wypozyczalnia.domena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OkresWypozyczeniaTest {

    private static final LocalDate POCZATEK = LocalDate.of(2027, 1, 10);

    @Test
    @DisplayName("Okres 3 dni jest poprawny i ma 3 dni")
    void okresTrzyDniJestPoprawny() {
        // when
        OkresWypozyczenia okres = new OkresWypozyczenia(POCZATEK, POCZATEK.plusDays(3));
        // then
        assertEquals(3, okres.liczbaDni());
    }

    @Test
    @DisplayName("Okres dokładnie 14 dni jest dozwolony")
    void okresCzternascieDniJestDozwolony() {
        // when
        OkresWypozyczenia okres = new OkresWypozyczenia(POCZATEK, POCZATEK.plusDays(14));
        // then
        assertEquals(14, okres.liczbaDni());
    }

    @Test
    @DisplayName("Okres 15 dni jest odrzucony")
    void okresPietnascieDniJestOdrzucony() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> new OkresWypozyczenia(POCZATEK, POCZATEK.plusDays(15)));
    }

    @Test
    @DisplayName("Koniec przed początkiem jest odrzucony")
    void koniecPrzedPoczatkiemJestOdrzucony() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> new OkresWypozyczenia(POCZATEK, POCZATEK.minusDays(1)));
    }

    @Test
    @DisplayName("Koniec tego samego dnia jest odrzucony")
    void koniecTegoSamegoDniaJestOdrzucony() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> new OkresWypozyczenia(POCZATEK, POCZATEK));
    }

    @Test
    @DisplayName("Brak daty jest odrzucony")
    void brakDatyJestOdrzucony() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> new OkresWypozyczenia(POCZATEK, null));
    }
}
