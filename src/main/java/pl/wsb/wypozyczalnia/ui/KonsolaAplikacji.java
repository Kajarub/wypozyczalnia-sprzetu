package pl.wsb.wypozyczalnia.ui;

import pl.wsb.wypozyczalnia.aplikacja.SerwisWypozyczen;
import pl.wsb.wypozyczalnia.aplikacja.SerwisZwrotow;
import pl.wsb.wypozyczalnia.domena.WyjatekDomenowy;
import pl.wsb.wypozyczalnia.ui.polecenia.Polecenie;
import pl.wsb.wypozyczalnia.ui.polecenia.PolecenieHistoriaKlienta;
import pl.wsb.wypozyczalnia.ui.polecenia.PolecenieListaSprzetu;
import pl.wsb.wypozyczalnia.ui.polecenia.PolecenieWypozycz;
import pl.wsb.wypozyczalnia.ui.polecenia.PolecenieZwroc;

import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

// Interfejs użytkownika w konsoli: wyświetla menu i uruchamia wybrane polecenie
public class KonsolaAplikacji {

    private final Konsola konsola;
    private final Map<String, Polecenie> polecenia = new LinkedHashMap<>();

    public KonsolaAplikacji(Scanner wejscie, PrintStream wyjscie,
                            SerwisWypozyczen serwisWypozyczen, SerwisZwrotow serwisZwrotow) {
        this.konsola = new Konsola(wejscie, wyjscie);
        polecenia.put("1", new PolecenieWypozycz(konsola, serwisWypozyczen));
        polecenia.put("2", new PolecenieZwroc(konsola, serwisZwrotow));
        polecenia.put("3", new PolecenieListaSprzetu(konsola, serwisWypozyczen));
        polecenia.put("4", new PolecenieHistoriaKlienta(konsola, serwisWypozyczen));
    }

    public void uruchom() {
        while (true) {
            konsola.wypisz("");
            konsola.wypisz("=== Wypożyczalnia sprzętu sportowego ===");
            polecenia.forEach((klawisz, polecenie) -> konsola.wypisz(klawisz + ". " + polecenie.opis()));
            konsola.wypisz("0. Wyjście");
            String opcja = konsola.wczytaj("Wybierz opcję: ");
            if (opcja.equals("0")) {
                konsola.wypisz("Do zobaczenia!");
                return;
            }
            wykonaj(opcja);
        }
    }

    private void wykonaj(String opcja) {
        Polecenie polecenie = polecenia.get(opcja);
        if (opcja.isBlank()) {
            konsola.wypisz("Nie wybrano opcji, wpisz numer z menu");
            return;
        }
        if (polecenie == null) {
            konsola.wypisz("Nieznana opcja: " + opcja);
            return;
        }
        try {
            polecenie.wykonaj();
        } catch (WyjatekDomenowy | NiepoprawneDaneWyjatek e) {
            konsola.wypisz("Błąd: " + e.getMessage());
        }
    }
}
