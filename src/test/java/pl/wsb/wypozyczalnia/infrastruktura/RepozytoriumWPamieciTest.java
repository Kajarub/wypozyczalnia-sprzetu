package pl.wsb.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.TypKlienta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RepozytoriumWPamieciTest {

    @Test
    @DisplayName("Zapis encji o tym samym id nadpisuje poprzednią")
    void zapisTegoSamegoIdNadpisuje() {
        // given
        RepozytoriumWPamieci<Klient, IdKlienta> repozytorium = new RepozytoriumWPamieci<>();
        repozytorium.zapisz(new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STANDARDOWY));
        // when
        repozytorium.zapisz(new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STUDENT));
        // then
        assertEquals(1, repozytorium.wszystkie().size());
        assertEquals(TypKlienta.STUDENT, repozytorium.pobierz(new IdKlienta("K1")).typ());
    }

    @Test
    @DisplayName("Lista wszystkich encji jest kopią, której nie da się zmienić")
    void listaWszystkichJestKopia() {
        // given
        RepozytoriumWPamieci<Klient, IdKlienta> repozytorium = new RepozytoriumWPamieci<>();
        // when / then
        assertThrows(UnsupportedOperationException.class,
                () -> repozytorium.wszystkie().add(new Klient(new IdKlienta("K2"), "Jan Kowalski", TypKlienta.STUDENT)));
    }
}
