package pl.wsb.wypozyczalnia.domena.reguly;

import pl.wsb.wypozyczalnia.domena.Sprzet;
import pl.wsb.wypozyczalnia.domena.SprzetNiedostepnyWyjatek;

// R1: wypożyczyć można tylko dostępny sprzęt
public class RegulaDostepnosciSprzetu extends RegulaWypozyczenia {

    @Override
    protected void weryfikuj(WniosekOWypozyczenie wniosek) {
        for (Sprzet sprzet : wniosek.sprzet()) {
            if (!sprzet.czyDostepny()) {
                throw new SprzetNiedostepnyWyjatek(sprzet.id(), sprzet.status());
            }
        }
    }
}
