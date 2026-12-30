package pl.wsb.wypozyczalnia.domena.cennik;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.TypKlienta;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FabrykaPolitykiCenowejTest {

    private final FabrykaPolitykiCenowej fabryka = new FabrykaPolitykiCenowej();

    @Test
    @DisplayName("Klient standardowy dostaje politykę standardową")
    void standardowyKlient() {
        // when
        PolitykaCenowa polityka = fabryka.dla(TypKlienta.STANDARDOWY);
        // then
        assertTrue(polityka instanceof PolitykaStandardowa);
    }

    @Test
    @DisplayName("Student dostaje politykę studencką")
    void student() {
        // when
        PolitykaCenowa polityka = fabryka.dla(TypKlienta.STUDENT);
        // then
        assertTrue(polityka instanceof PolitykaStudencka);
    }
}
