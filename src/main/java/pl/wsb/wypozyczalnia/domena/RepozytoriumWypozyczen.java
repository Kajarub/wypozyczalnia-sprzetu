package pl.wsb.wypozyczalnia.domena;

import java.util.List;

public interface RepozytoriumWypozyczen extends Repozytorium<Wypozyczenie, IdWypozyczenia> {

    List<Wypozyczenie> aktywneKlienta(IdKlienta idKlienta);
}
