package pl.wsb.wypozyczalnia.aplikacja;

import pl.wsb.wypozyczalnia.domena.IdWypozyczenia;
import pl.wsb.wypozyczalnia.domena.PozycjaWypozyczenia;
import pl.wsb.wypozyczalnia.domena.RepozytoriumSprzetu;
import pl.wsb.wypozyczalnia.domena.RepozytoriumWypozyczen;
import pl.wsb.wypozyczalnia.domena.SprzetZwrocony;
import pl.wsb.wypozyczalnia.domena.Wypozyczenie;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// UC3: zwrot sprzętu; po zwrocie powiadamia zapisanych obserwatorów
public class SerwisZwrotow {

    private final RepozytoriumWypozyczen wypozyczenia;
    private final RepozytoriumSprzetu sprzet;
    private final List<ObserwatorZwrotow> obserwatorzy = new ArrayList<>();

    public SerwisZwrotow(RepozytoriumWypozyczen wypozyczenia, RepozytoriumSprzetu sprzet) {
        this.wypozyczenia = wypozyczenia;
        this.sprzet = sprzet;
    }

    public void dodajObserwatora(ObserwatorZwrotow obserwator) {
        obserwatorzy.add(obserwator);
    }

    public Wypozyczenie zwroc(IdWypozyczenia idWypozyczenia, LocalDate dataZwrotu) {
        Wypozyczenie wypozyczenie = wypozyczenia.pobierz(idWypozyczenia);
        wypozyczenie.zwroc(dataZwrotu);
        for (PozycjaWypozyczenia pozycja : wypozyczenie.pozycje()) {
            sprzet.pobierz(pozycja.idSprzetu()).zwroc();
        }
        wypozyczenia.zapisz(wypozyczenie);

        SprzetZwrocony zdarzenie = SprzetZwrocony.z(wypozyczenie);
        obserwatorzy.forEach(o -> o.poZwrocie(zdarzenie));
        return wypozyczenie;
    }
}
