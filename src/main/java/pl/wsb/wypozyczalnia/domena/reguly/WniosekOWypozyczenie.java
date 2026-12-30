package pl.wsb.wypozyczalnia.domena.reguly;

import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.Sprzet;

import java.util.List;

// Dane sprawdzane przez reguły przed utworzeniem wypożyczenia
public record WniosekOWypozyczenie(Klient klient, List<Sprzet> sprzet, int liczbaAktywnychWypozyczen) {

    public WniosekOWypozyczenie {
        sprzet = List.copyOf(sprzet);
    }
}
