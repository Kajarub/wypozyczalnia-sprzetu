package pl.wsb.wypozyczalnia.aplikacja;

import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.RepozytoriumSprzetu;
import pl.wsb.wypozyczalnia.domena.Sprzet;
import pl.wsb.wypozyczalnia.domena.SprzetZwrocony;

// UC4: obserwator zwrotów, który kieruje zużyty sprzęt do serwisu
public class KontrolaSerwisowa implements ObserwatorZwrotow {

    private final RepozytoriumSprzetu sprzet;

    public KontrolaSerwisowa(RepozytoriumSprzetu sprzet) {
        this.sprzet = sprzet;
    }

    @Override
    public void poZwrocie(SprzetZwrocony zdarzenie) {
        for (IdSprzetu id : zdarzenie.sprzet()) {
            Sprzet egzemplarz = sprzet.pobierz(id);
            if (egzemplarz.wymagaSerwisu()) {
                egzemplarz.przekazDoSerwisu();
                sprzet.zapisz(egzemplarz);
            }
        }
    }
}
