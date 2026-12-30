package pl.wsb.wypozyczalnia.ui.polecenia;

import pl.wsb.wypozyczalnia.aplikacja.SerwisZwrotow;
import pl.wsb.wypozyczalnia.domena.IdWypozyczenia;
import pl.wsb.wypozyczalnia.domena.Wypozyczenie;
import pl.wsb.wypozyczalnia.ui.Konsola;

import java.time.LocalDate;

public class PolecenieZwroc implements Polecenie {

    private final Konsola konsola;
    private final SerwisZwrotow serwis;

    public PolecenieZwroc(Konsola konsola, SerwisZwrotow serwis) {
        this.konsola = konsola;
        this.serwis = serwis;
    }

    @Override
    public String opis() {
        return "Zwróć sprzęt";
    }

    @Override
    public void wykonaj() {
        IdWypozyczenia id = new IdWypozyczenia(konsola.wczytaj("Id wypożyczenia (np. W1): "));
        LocalDate data = LocalDate.parse(konsola.wczytaj("Data zwrotu (RRRR-MM-DD): "));
        Wypozyczenie w = serwis.zwroc(id, data);
        konsola.wypisz("Zwrócono " + w.id() + ". Kara: " + w.kara() + ", do zapłaty: " + w.naleznosc());
    }
}
