package pl.wsb.wypozyczalnia.domena;

import java.util.List;

public interface RepozytoriumSprzetu extends Repozytorium<Sprzet, IdSprzetu> {

    List<Sprzet> dostepne();
}
