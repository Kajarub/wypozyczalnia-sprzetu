package pl.wsb.wypozyczalnia.domena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.cennik.PolitykaStandardowa;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WypozyczenieTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);

    private Wypozyczenie noweWypozyczenie() {
        Klient klient = new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STANDARDOWY);
        return new Wypozyczenie(new IdWypozyczenia("W1"), klient,
                new OkresWypozyczenia(START, START.plusDays(3)), new PolitykaStandardowa());
    }

    private PozycjaWypozyczenia pozycja(String idSprzetu) {
        return new PozycjaWypozyczenia(new IdSprzetu(idSprzetu), Pieniadze.zlote("40"));
    }

    @Test
    @DisplayName("Nowe wypożyczenie jest aktywne i nie ma pozycji")
    void noweWypozyczenieJestAktywne() {
        // when
        Wypozyczenie w = noweWypozyczenie();
        // then
        assertEquals(StatusWypozyczenia.AKTYWNE, w.status());
        assertEquals(0, w.pozycje().size());
    }

    @Test
    @DisplayName("Można dodać 3 sztuki sprzętu")
    void moznaDodacTrzyPozycje() {
        // given
        Wypozyczenie w = noweWypozyczenie();
        // when
        w.dodajPozycje(pozycja("S1"));
        w.dodajPozycje(pozycja("S2"));
        w.dodajPozycje(pozycja("S3"));
        // then
        assertEquals(3, w.pozycje().size());
    }

    @Test
    @DisplayName("Czwarta sztuka sprzętu jest odrzucona")
    void czwartaPozycjaJestOdrzucona() {
        // given
        Wypozyczenie w = noweWypozyczenie();
        w.dodajPozycje(pozycja("S1"));
        w.dodajPozycje(pozycja("S2"));
        w.dodajPozycje(pozycja("S3"));
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> w.dodajPozycje(pozycja("S4")));
        assertEquals(3, w.pozycje().size());
    }

    @Test
    @DisplayName("Ten sam sprzęt nie może być dodany dwa razy")
    void duplikatSprzetuJestOdrzucony() {
        // given
        Wypozyczenie w = noweWypozyczenie();
        w.dodajPozycje(pozycja("S1"));
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> w.dodajPozycje(pozycja("S1")));
    }

    @Test
    @DisplayName("Listy pozycji nie da się zmienić z zewnątrz")
    void listaPozycjiJestKopiaObronna() {
        // given
        Wypozyczenie w = noweWypozyczenie();
        // when / then
        assertThrows(UnsupportedOperationException.class,
                () -> w.pozycje().add(pozycja("S9")));
    }

    @Test
    @DisplayName("Koszt wypożyczenia liczy przekazana polityka cenowa")
    void kosztLiczyPolitykaCenowa() {
        // given
        Wypozyczenie w = noweWypozyczenie();
        w.dodajPozycje(pozycja("S1"));
        w.dodajPozycje(pozycja("S2"));
        // when
        Pieniadze koszt = w.koszt();
        // then: 2 x 40 zł x 3 dni
        assertEquals(Pieniadze.zlote("240"), koszt);
    }
}
