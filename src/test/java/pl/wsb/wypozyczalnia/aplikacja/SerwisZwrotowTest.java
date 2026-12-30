package pl.wsb.wypozyczalnia.aplikacja;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.*;
import pl.wsb.wypozyczalnia.domena.cennik.PolitykaStandardowa;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumSprzetuWPamieci;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumWypozyczenWPamieci;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SerwisZwrotowTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);
    private static final LocalDate KONIEC = START.plusDays(3);

    private RepozytoriumSprzetuWPamieci sprzet;
    private SerwisZwrotow serwis;
    private final List<SprzetZwrocony> odebraneZdarzenia = new ArrayList<>();

    @BeforeEach
    void przygotuj() {
        sprzet = new RepozytoriumSprzetuWPamieci();
        RepozytoriumWypozyczenWPamieci wypozyczenia = new RepozytoriumWypozyczenWPamieci();
        Sprzet rower = new Sprzet(new IdSprzetu("S1"), "Rower górski", Pieniadze.zlote("40"));
        sprzet.zapisz(rower);

        Klient anna = new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STANDARDOWY);
        Wypozyczenie w = new Wypozyczenie(new IdWypozyczenia("W1"), anna,
                new OkresWypozyczenia(START, KONIEC), new PolitykaStandardowa());
        w.dodajPozycje(PozycjaWypozyczenia.z(rower));
        rower.wypozycz();
        wypozyczenia.zapisz(w);

        serwis = new SerwisZwrotow(wypozyczenia, sprzet);
        serwis.dodajObserwatora(odebraneZdarzenia::add);
    }

    @Test
    @DisplayName("Zwrot przywraca dostępność sprzętu i nalicza karę")
    void zwrotPrzywracaDostepnosc() {
        // when
        Wypozyczenie w = serwis.zwroc(new IdWypozyczenia("W1"), KONIEC.plusDays(2));
        // then
        assertEquals(StatusSprzetu.DOSTEPNY, sprzet.pobierz(new IdSprzetu("S1")).status());
        assertEquals(Pieniadze.zlote("160"), w.naleznosc());
    }

    @Test
    @DisplayName("Obserwator dostaje zdarzenie zwrotu z karą")
    void obserwatorDostajeZdarzenie() {
        // when
        serwis.zwroc(new IdWypozyczenia("W1"), KONIEC.plusDays(1));
        // then
        assertEquals(1, odebraneZdarzenia.size());
        assertEquals(Pieniadze.zlote("20"), odebraneZdarzenia.get(0).kara());
    }

    @Test
    @DisplayName("Ponowny zwrot jest odrzucony i nie powiadamia obserwatorów")
    void ponownyZwrotOdrzucony() {
        // given
        serwis.zwroc(new IdWypozyczenia("W1"), KONIEC);
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> serwis.zwroc(new IdWypozyczenia("W1"), KONIEC));
        assertEquals(1, odebraneZdarzenia.size());
    }

    @Test
    @DisplayName("Zwrot nieznanego wypożyczenia jest odrzucony")
    void nieznaneWypozyczenie() {
        // when / then
        assertThrows(WyjatekDomenowy.class, () -> serwis.zwroc(new IdWypozyczenia("W9"), KONIEC));
    }
}
