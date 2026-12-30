package pl.wsb.wypozyczalnia.ui.polecenia;

import pl.wsb.wypozyczalnia.aplikacja.SerwisWypozyczen;
import pl.wsb.wypozyczalnia.domena.Sprzet;
import pl.wsb.wypozyczalnia.ui.Konsola;

public class PolecenieListaSprzetu implements Polecenie {

    private final Konsola konsola;
    private final SerwisWypozyczen serwis;

    public PolecenieListaSprzetu(Konsola konsola, SerwisWypozyczen serwis) {
        this.konsola = konsola;
        this.serwis = serwis;
    }

    @Override
    public String opis() {
        return "Lista sprzętu";
    }

    @Override
    public void wykonaj() {
        for (Sprzet s : serwis.calySprzet()) {
            konsola.wypisz(s.id() + " | " + s.nazwa() + " | " + s.stawkaDzienna() + "/dzień | "
                    + s.status() + " | wypożyczeń: " + s.liczbaWypozyczen());
        }
    }
}
