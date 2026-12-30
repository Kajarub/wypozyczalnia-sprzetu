package pl.wsb.wypozyczalnia.domena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.cennik.PolitykaStandardowa;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// TDD: testy napisane przed implementacją zwrotu i kary za spóźnienie (R8, R9)
class KaraZaSpoznienieTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);
    private static final LocalDate PLANOWANY_KONIEC = START.plusDays(3);

    private Wypozyczenie wypozyczenieRoweru(String... idSprzetu) {
        Klient klient = new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STANDARDOWY);
        Wypozyczenie w = new Wypozyczenie(new IdWypozyczenia("W1"), klient,
                new OkresWypozyczenia(START, PLANOWANY_KONIEC), new PolitykaStandardowa());
        for (String id : idSprzetu) {
            w.dodajPozycje(new PozycjaWypozyczenia(new IdSprzetu(id), Pieniadze.zlote("40")));
        }
        return w;
    }

    @Test
    @DisplayName("Zwrot w terminie nie nalicza kary")
    void zwrotWTerminieBezKary() {
        // given
        Wypozyczenie w = wypozyczenieRoweru("S1");
        // when
        w.zwroc(PLANOWANY_KONIEC);
        // then
        assertEquals(Pieniadze.ZERO, w.kara());
        assertEquals(Pieniadze.zlote("120"), w.naleznosc());
    }

    @Test
    @DisplayName("Zwrot 2 dni po terminie nalicza 50% stawki za każdy dzień")
    void zwrotPoTerminieNaliczaKare() {
        // given
        Wypozyczenie w = wypozyczenieRoweru("S1");
        // when
        w.zwroc(PLANOWANY_KONIEC.plusDays(2));
        // then: 2 dni x 20 zł
        assertEquals(Pieniadze.zlote("40"), w.kara());
        assertEquals(Pieniadze.zlote("160"), w.naleznosc());
    }

    @Test
    @DisplayName("Kara jest liczona od każdej sztuki sprzętu")
    void karaOdKazdejSztuki() {
        // given
        Wypozyczenie w = wypozyczenieRoweru("S1", "S2");
        // when
        w.zwroc(PLANOWANY_KONIEC.plusDays(1));
        // then: 2 sztuki x 20 zł
        assertEquals(Pieniadze.zlote("40"), w.kara());
    }

    @Test
    @DisplayName("Zwrot kończy wypożyczenie")
    void zwrotKonczyWypozyczenie() {
        // given
        Wypozyczenie w = wypozyczenieRoweru("S1");
        // when
        w.zwroc(PLANOWANY_KONIEC);
        // then
        assertEquals(StatusWypozyczenia.ZAKONCZONE, w.status());
    }

    @Test
    @DisplayName("Ponowny zwrot tego samego wypożyczenia jest odrzucony")
    void ponownyZwrotJestOdrzucony() {
        // given
        Wypozyczenie w = wypozyczenieRoweru("S1");
        w.zwroc(PLANOWANY_KONIEC);
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> w.zwroc(PLANOWANY_KONIEC.plusDays(1)));
    }

    @Test
    @DisplayName("Data zwrotu przed początkiem wypożyczenia jest odrzucona")
    void zwrotPrzedPoczatkiemJestOdrzucony() {
        // given
        Wypozyczenie w = wypozyczenieRoweru("S1");
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> w.zwroc(START.minusDays(1)));
    }
}
