package pl.wsb.wypozyczalnia.domena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SprzetTest {

    private Sprzet nowyRower() {
        return new Sprzet(new IdSprzetu("S1"), "Rower górski", Pieniadze.zlote("40"));
    }

    @Test
    @DisplayName("Nowy sprzęt jest dostępny")
    void nowySprzetJestDostepny() {
        // when
        Sprzet rower = nowyRower();
        // then
        assertTrue(rower.czyDostepny());
    }

    @Test
    @DisplayName("Wypożyczenie zmienia status na WYPOZYCZONY")
    void wypozyczenieZmieniaStatus() {
        // given
        Sprzet rower = nowyRower();
        // when
        rower.wypozycz();
        // then
        assertEquals(StatusSprzetu.WYPOZYCZONY, rower.status());
    }

    @Test
    @DisplayName("Wypożyczonego sprzętu nie można wypożyczyć drugi raz")
    void wypozyczonegoNieMoznaWypozyczyc() {
        // given
        Sprzet rower = nowyRower();
        rower.wypozycz();
        // when / then
        assertThrows(SprzetNiedostepnyWyjatek.class, rower::wypozycz);
    }

    @Test
    @DisplayName("Zwrot przywraca dostępność i zwiększa licznik wypożyczeń")
    void zwrotPrzywracaDostepnosc() {
        // given
        Sprzet rower = nowyRower();
        rower.wypozycz();
        // when
        rower.zwroc();
        // then
        assertTrue(rower.czyDostepny());
        assertEquals(1, rower.liczbaWypozyczen());
    }

    @Test
    @DisplayName("Zwrot niewypożyczonego sprzętu jest odrzucony")
    void zwrotNiewypozyczonegoJestOdrzucony() {
        // given
        Sprzet rower = nowyRower();
        // when / then
        assertThrows(WyjatekDomenowy.class, rower::zwroc);
    }

    @Test
    @DisplayName("Sprzęt bez nazwy albo z zerową stawką jest odrzucony")
    void bledneDaneSprzetuSaOdrzucone() {
        // when / then
        assertThrows(WyjatekDomenowy.class,
                () -> new Sprzet(new IdSprzetu("S2"), " ", Pieniadze.zlote("40")));
        assertThrows(WyjatekDomenowy.class,
                () -> new Sprzet(new IdSprzetu("S3"), "Narty", Pieniadze.ZERO));
    }

    private void wypozyczIZwroc(Sprzet sprzet, int razy) {
        for (int i = 0; i < razy; i++) {
            sprzet.wypozycz();
            sprzet.zwroc();
        }
    }

    @Test
    @DisplayName("Po 5 wypożyczeniach sprzęt wymaga serwisu")
    void piecWypozyczenWymagaSerwisu() {
        // given
        Sprzet rower = nowyRower();
        // when
        wypozyczIZwroc(rower, 5);
        // then
        assertTrue(rower.wymagaSerwisu());
    }

    @Test
    @DisplayName("Po 4 wypożyczeniach sprzęt nie wymaga serwisu")
    void czteryWypozyczeniaBezSerwisu() {
        // given
        Sprzet rower = nowyRower();
        // when
        wypozyczIZwroc(rower, 4);
        // then
        assertFalse(rower.wymagaSerwisu());
    }

    @Test
    @DisplayName("Sprzętu w serwisie nie można wypożyczyć")
    void sprzetWSerwisieJestNiedostepny() {
        // given
        Sprzet rower = nowyRower();
        rower.przekazDoSerwisu();
        // when / then
        assertEquals(StatusSprzetu.W_SERWISIE, rower.status());
        assertThrows(SprzetNiedostepnyWyjatek.class, rower::wypozycz);
    }

    @Test
    @DisplayName("Wypożyczonego sprzętu nie można przekazać do serwisu")
    void wypozyczonySprzetNieDoSerwisu() {
        // given
        Sprzet rower = nowyRower();
        rower.wypozycz();
        // when / then
        assertThrows(WyjatekDomenowy.class, rower::przekazDoSerwisu);
    }
}
