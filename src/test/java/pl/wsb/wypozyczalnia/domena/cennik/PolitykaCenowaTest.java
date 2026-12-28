package pl.wsb.wypozyczalnia.domena.cennik;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.Pieniadze;
import pl.wsb.wypozyczalnia.domena.PozycjaWypozyczenia;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PolitykaCenowaTest {

    private final List<PozycjaWypozyczenia> rower =
            List.of(new PozycjaWypozyczenia(new IdSprzetu("S1"), Pieniadze.zlote("40")));

    @Test
    @DisplayName("Standardowo koszt to stawka razy liczba dni")
    void standardowaBezRabatu() {
        // when
        Pieniadze koszt = new PolitykaStandardowa().koszt(rower, 3);
        // then
        assertEquals(Pieniadze.zlote("120"), koszt);
    }

    @Test
    @DisplayName("Standardowo od 7 dni jest 10% rabatu")
    void standardowaOdSiedmiuDni() {
        // when
        Pieniadze koszt = new PolitykaStandardowa().koszt(rower, 7);
        // then: 280 zł minus 10%
        assertEquals(Pieniadze.zlote("252"), koszt);
    }

    @Test
    @DisplayName("Na 6 dni nie ma rabatu długoterminowego")
    void standardowaSzescDniBezRabatu() {
        // when / then
        assertEquals(Pieniadze.zlote("240"), new PolitykaStandardowa().koszt(rower, 6));
    }

    @Test
    @DisplayName("Student płaci o 20% mniej")
    void studenckaZRabatem() {
        // when
        Pieniadze koszt = new PolitykaStudencka().koszt(rower, 3);
        // then: 120 zł minus 20%
        assertEquals(Pieniadze.zlote("96"), koszt);
    }

    @Test
    @DisplayName("Student na 7 dni dostaje oba rabaty")
    void studenckaOdSiedmiuDniObaRabaty() {
        // when
        Pieniadze koszt = new PolitykaStudencka().koszt(rower, 7);
        // then: 280 zł minus 10% = 252 zł, minus 20% = 201.60 zł
        assertEquals(Pieniadze.zlote("201.60"), koszt);
    }
}
