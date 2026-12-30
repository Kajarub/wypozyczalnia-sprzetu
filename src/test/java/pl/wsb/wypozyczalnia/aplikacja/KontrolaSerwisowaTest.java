package pl.wsb.wypozyczalnia.aplikacja;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.*;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumSprzetuWPamieci;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KontrolaSerwisowaTest {

    private final RepozytoriumSprzetuWPamieci repozytorium = new RepozytoriumSprzetuWPamieci();
    private final KontrolaSerwisowa kontrola = new KontrolaSerwisowa(repozytorium);

    private Sprzet rowerPoWypozyczeniach(int ile) {
        Sprzet rower = new Sprzet(new IdSprzetu("S1"), "Rower górski", Pieniadze.zlote("40"));
        for (int i = 0; i < ile; i++) {
            rower.wypozycz();
            rower.zwroc();
        }
        repozytorium.zapisz(rower);
        return rower;
    }

    private SprzetZwrocony zwrotRoweru() {
        return new SprzetZwrocony(new IdWypozyczenia("W1"), new IdKlienta("K1"),
                List.of(new IdSprzetu("S1")), LocalDate.of(2027, 1, 13), Pieniadze.ZERO);
    }

    @Test
    @DisplayName("Po 5. zwrocie sprzęt trafia do serwisu")
    void piatyZwrotKierujeDoSerwisu() {
        // given
        rowerPoWypozyczeniach(5);
        // when
        kontrola.poZwrocie(zwrotRoweru());
        // then
        assertEquals(StatusSprzetu.W_SERWISIE, repozytorium.pobierz(new IdSprzetu("S1")).status());
    }

    @Test
    @DisplayName("Po 4. zwrocie sprzęt zostaje dostępny")
    void czwartyZwrotBezSerwisu() {
        // given
        rowerPoWypozyczeniach(4);
        // when
        kontrola.poZwrocie(zwrotRoweru());
        // then
        assertEquals(StatusSprzetu.DOSTEPNY, repozytorium.pobierz(new IdSprzetu("S1")).status());
    }
}
