package pl.wsb.wypozyczalnia.infrastruktura;

import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.IdWypozyczenia;
import pl.wsb.wypozyczalnia.domena.RepozytoriumWypozyczen;
import pl.wsb.wypozyczalnia.domena.StatusWypozyczenia;
import pl.wsb.wypozyczalnia.domena.Wypozyczenie;

import java.util.List;

public class RepozytoriumWypozyczenWPamieci extends RepozytoriumWPamieci<Wypozyczenie, IdWypozyczenia>
        implements RepozytoriumWypozyczen {

    @Override
    public List<Wypozyczenie> aktywneKlienta(IdKlienta idKlienta) {
        return wszystkie().stream()
                .filter(w -> w.idKlienta().equals(idKlienta))
                .filter(w -> w.status() == StatusWypozyczenia.AKTYWNE)
                .toList();
    }
}
