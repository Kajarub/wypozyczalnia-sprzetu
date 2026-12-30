package pl.wsb.wypozyczalnia.infrastruktura;

import pl.wsb.wypozyczalnia.aplikacja.ObserwatorZwrotow;
import pl.wsb.wypozyczalnia.domena.SprzetZwrocony;

import java.io.PrintStream;

// Obserwator zwrotów, który zapisuje zdarzenia do strumienia (w aplikacji: konsola)
public class DziennikZdarzen implements ObserwatorZwrotow {

    private final PrintStream wyjscie;

    public DziennikZdarzen(PrintStream wyjscie) {
        this.wyjscie = wyjscie;
    }

    @Override
    public void poZwrocie(SprzetZwrocony zdarzenie) {
        wyjscie.println("[Dziennik] Zwrot " + zdarzenie.idWypozyczenia()
                + " klienta " + zdarzenie.idKlienta()
                + " w dniu " + zdarzenie.dataZwrotu()
                + ", sprzęt: " + zdarzenie.sprzet()
                + ", kara: " + zdarzenie.kara());
    }
}
