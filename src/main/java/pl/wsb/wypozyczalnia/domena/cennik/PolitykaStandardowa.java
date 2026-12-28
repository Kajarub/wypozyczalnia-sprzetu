package pl.wsb.wypozyczalnia.domena.cennik;

import pl.wsb.wypozyczalnia.domena.Pieniadze;
import pl.wsb.wypozyczalnia.domena.PozycjaWypozyczenia;

import java.util.List;

// Stawka dzienna razy liczba dni, od 7 dni 10% rabatu
public class PolitykaStandardowa implements PolitykaCenowa {

    static final int PROG_DNI_RABATU = 7;
    static final int PROCENT_PO_RABACIE_DLUGOTERMINOWYM = 90;

    @Override
    public Pieniadze koszt(List<PozycjaWypozyczenia> pozycje, int liczbaDni) {
        Pieniadze suma = Pieniadze.ZERO;
        for (PozycjaWypozyczenia pozycja : pozycje) {
            suma = suma.dodaj(pozycja.stawkaDzienna().razy(liczbaDni));
        }
        if (liczbaDni >= PROG_DNI_RABATU) {
            suma = suma.procent(PROCENT_PO_RABACIE_DLUGOTERMINOWYM);
        }
        return suma;
    }
}
