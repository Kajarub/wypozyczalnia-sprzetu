package pl.wsb.wypozyczalnia.domena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WypozyczenieTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);

    private Wypozyczenie noweWypozyczenie() {
        return noweWypozyczenie(TypKlienta.STANDARDOWY);
    }

    private Wypozyczenie noweWypozyczenie(TypKlienta typ) {
        return noweWypozyczenie(typ, 3);
    }

    private Wypozyczenie noweWypozyczenie(TypKlienta typ, int dni) {
        Klient klient = new Klient(new IdKlienta("K1"), "Anna Nowak", typ);
        return new Wypozyczenie(new IdWypozyczenia("W1"), klient,
                new OkresWypozyczenia(START, START.plusDays(dni)));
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
    @DisplayName("Koszt to suma stawek razy liczba dni")
    void kosztDlaKlientaStandardowego() {
        // given
        Wypozyczenie w = noweWypozyczenie(TypKlienta.STANDARDOWY);
        w.dodajPozycje(pozycja("S1"));
        w.dodajPozycje(pozycja("S2"));
        // when
        Pieniadze koszt = w.koszt();
        // then: 2 x 40 zł x 3 dni
        assertEquals(Pieniadze.zlote("240"), koszt);
    }

    @Test
    @DisplayName("Student płaci o 20% mniej")
    void kosztDlaStudentaZRabatem() {
        // given
        Wypozyczenie w = noweWypozyczenie(TypKlienta.STUDENT);
        w.dodajPozycje(pozycja("S1"));
        // when
        Pieniadze koszt = w.koszt();
        // then: 40 zł x 3 dni = 120 zł, minus 20%
        assertEquals(Pieniadze.zlote("96"), koszt);
    }

    @Test
    @DisplayName("Wypożyczenie od 7 dni ma 10% rabatu")
    void kosztOdSiedmiuDniZRabatem() {
        // given
        Wypozyczenie w = noweWypozyczenie(TypKlienta.STANDARDOWY, 7);
        w.dodajPozycje(pozycja("S1"));
        // when
        Pieniadze koszt = w.koszt();
        // then: 40 zł x 7 dni = 280 zł, minus 10%
        assertEquals(Pieniadze.zlote("252"), koszt);
    }

    @Test
    @DisplayName("Student na 7 dni dostaje oba rabaty")
    void studentOdSiedmiuDniMaObaRabaty() {
        // given
        Wypozyczenie w = noweWypozyczenie(TypKlienta.STUDENT, 7);
        w.dodajPozycje(pozycja("S1"));
        // when
        Pieniadze koszt = w.koszt();
        // then: 280 zł, minus 20% = 224 zł, minus 10% = 201.60 zł
        assertEquals(Pieniadze.zlote("201.60"), koszt);
    }

    @Test
    @DisplayName("Wypożyczenie na 6 dni nie ma rabatu długoterminowego")
    void kosztSzesciuDniBezRabatu() {
        // given
        Wypozyczenie w = noweWypozyczenie(TypKlienta.STANDARDOWY, 6);
        w.dodajPozycje(pozycja("S1"));
        // when / then
        assertEquals(Pieniadze.zlote("240"), w.koszt());
    }
}
