package pl.wsb.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.IdWypozyczenia;
import pl.wsb.wypozyczalnia.domena.Pieniadze;
import pl.wsb.wypozyczalnia.domena.SprzetZwrocony;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DziennikZdarzenTest {

    @Test
    @DisplayName("Dziennik zapisuje zwrot z identyfikatorem i karą")
    void dziennikZapisujeZwrot() {
        // given
        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        DziennikZdarzen dziennik = new DziennikZdarzen(new PrintStream(bufor, true, StandardCharsets.UTF_8));
        SprzetZwrocony zdarzenie = new SprzetZwrocony(new IdWypozyczenia("W1"), new IdKlienta("K1"),
                List.of(new IdSprzetu("S1")), LocalDate.of(2027, 1, 13), Pieniadze.zlote("40"));
        // when
        dziennik.poZwrocie(zdarzenie);
        // then
        String wpis = bufor.toString(StandardCharsets.UTF_8);
        assertTrue(wpis.contains("W1"));
        assertTrue(wpis.contains("40.00 zł"));
    }
}
