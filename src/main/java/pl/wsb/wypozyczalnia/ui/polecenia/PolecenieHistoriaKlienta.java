package pl.wsb.wypozyczalnia.ui.polecenia;

import pl.wsb.wypozyczalnia.aplikacja.SerwisWypozyczen;
import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.Wypozyczenie;
import pl.wsb.wypozyczalnia.ui.Konsola;

import java.util.List;

public class PolecenieHistoriaKlienta implements Polecenie {

    private final Konsola konsola;
    private final SerwisWypozyczen serwis;

    public PolecenieHistoriaKlienta(Konsola konsola, SerwisWypozyczen serwis) {
        this.konsola = konsola;
        this.serwis = serwis;
    }

    @Override
    public String opis() {
        return "Historia klienta";
    }

    @Override
    public void wykonaj() {
        IdKlienta klient = new IdKlienta(konsola.wczytaj("Id klienta (np. K1): "));
        List<Wypozyczenie> historia = serwis.wypozyczeniaKlienta(klient);
        if (historia.isEmpty()) {
            konsola.wypisz("Klient " + klient + " nie ma jeszcze wypożyczeń");
        }
        for (Wypozyczenie w : historia) {
            konsola.wypisz(w.id() + " | " + w.okres().poczatek() + " - " + w.okres().koniec() + " | "
                    + w.status() + " | koszt: " + w.koszt() + " | do zapłaty: " + w.naleznosc());
        }
    }
}
