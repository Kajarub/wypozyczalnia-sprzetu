package pl.wsb.wypozyczalnia.domena.cennik;

import pl.wsb.wypozyczalnia.domena.Pieniadze;
import pl.wsb.wypozyczalnia.domena.PozycjaWypozyczenia;

import java.util.List;

// Cennik standardowy i dodatkowo 20% rabatu dla studenta
public class PolitykaStudencka implements PolitykaCenowa {

    static final int PROCENT_PO_RABACIE_STUDENCKIM = 80;

    private final PolitykaCenowa standardowa = new PolitykaStandardowa();

    @Override
    public Pieniadze koszt(List<PozycjaWypozyczenia> pozycje, int liczbaDni) {
        return standardowa.koszt(pozycje, liczbaDni).procent(PROCENT_PO_RABACIE_STUDENCKIM);
    }
}
