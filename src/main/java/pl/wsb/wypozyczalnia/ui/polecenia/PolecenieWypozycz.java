package pl.wsb.wypozyczalnia.ui.polecenia;

import pl.wsb.wypozyczalnia.aplikacja.SerwisWypozyczen;
import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.OkresWypozyczenia;
import pl.wsb.wypozyczalnia.domena.Wypozyczenie;
import pl.wsb.wypozyczalnia.ui.Konsola;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class PolecenieWypozycz implements Polecenie {

    private final Konsola konsola;
    private final SerwisWypozyczen serwis;

    public PolecenieWypozycz(Konsola konsola, SerwisWypozyczen serwis) {
        this.konsola = konsola;
        this.serwis = serwis;
    }

    @Override
    public String opis() {
        return "Wypożycz sprzęt";
    }

    @Override
    public void wykonaj() {
        IdKlienta klient = new IdKlienta(konsola.wczytaj("Id klienta (np. K1): "));
        List<IdSprzetu> sprzet = Arrays.stream(konsola.wczytaj("Id sprzętu po przecinku (np. S1,S3): ").split(","))
                .map(IdSprzetu::new)
                .toList();
        LocalDate od = LocalDate.parse(konsola.wczytaj("Data początku (RRRR-MM-DD): "));
        LocalDate doDnia = LocalDate.parse(konsola.wczytaj("Planowana data zwrotu (RRRR-MM-DD): "));
        Wypozyczenie w = serwis.wypozycz(klient, sprzet, new OkresWypozyczenia(od, doDnia));
        konsola.wypisz("Utworzono wypożyczenie " + w.id() + ", koszt: " + w.koszt());
    }
}
