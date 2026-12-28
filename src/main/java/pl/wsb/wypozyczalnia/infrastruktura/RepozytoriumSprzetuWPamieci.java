package pl.wsb.wypozyczalnia.infrastruktura;

import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.RepozytoriumSprzetu;
import pl.wsb.wypozyczalnia.domena.Sprzet;

import java.util.List;

public class RepozytoriumSprzetuWPamieci extends RepozytoriumWPamieci<Sprzet, IdSprzetu>
        implements RepozytoriumSprzetu {

    @Override
    public List<Sprzet> dostepne() {
        return wszystkie().stream()
                .filter(Sprzet::czyDostepny)
                .toList();
    }
}
