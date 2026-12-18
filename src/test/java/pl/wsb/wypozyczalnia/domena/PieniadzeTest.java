package pl.wsb.wypozyczalnia.domena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PieniadzeTest {

    @Test
    @DisplayName("Kwota jest zaokrąglana do groszy")
    void kwotaJestZaokraglanaDoGroszy() {
        // when
        Pieniadze pieniadze = Pieniadze.zlote("12.345");
        // then
        assertEquals(new BigDecimal("12.35"), pieniadze.kwota());
    }

    @Test
    @DisplayName("Ujemna kwota jest odrzucona")
    void ujemnaKwotaJestOdrzucona() {
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> Pieniadze.zlote("-1"));
    }

    @Test
    @DisplayName("Brak kwoty jest odrzucony")
    void brakKwotyJestOdrzucony() {
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> new Pieniadze(null));
    }

    @Test
    @DisplayName("Dodanie dwóch kwot daje ich sumę")
    void dodanieDajeSume() {
        // given
        Pieniadze a = Pieniadze.zlote("10.50");
        Pieniadze b = Pieniadze.zlote("4.50");
        // when
        Pieniadze suma = a.dodaj(b);
        // then
        assertEquals(Pieniadze.zlote("15"), suma);
    }

    @Test
    @DisplayName("Stawka razy liczba dni daje koszt")
    void mnozenieDajeKoszt() {
        // given
        Pieniadze stawka = Pieniadze.zlote("40");
        // when
        Pieniadze koszt = stawka.razy(3);
        // then
        assertEquals(Pieniadze.zlote("120"), koszt);
    }

    @Test
    @DisplayName("Ujemny mnożnik jest odrzucony")
    void ujemnyMnoznikJestOdrzucony() {
        // given
        Pieniadze stawka = Pieniadze.zlote("40");
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> stawka.razy(-1));
    }

    @Test
    @DisplayName("50% z 40 zł to 20 zł")
    void procentKwoty() {
        // given
        Pieniadze stawka = Pieniadze.zlote("40");
        // when
        Pieniadze polowa = stawka.procent(50);
        // then
        assertEquals(Pieniadze.zlote("20"), polowa);
    }
}
