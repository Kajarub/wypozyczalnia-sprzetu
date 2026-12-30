package pl.wsb.wypozyczalnia;

import pl.wsb.wypozyczalnia.aplikacja.KontrolaSerwisowa;
import pl.wsb.wypozyczalnia.aplikacja.SerwisWypozyczen;
import pl.wsb.wypozyczalnia.aplikacja.SerwisZwrotow;
import pl.wsb.wypozyczalnia.domena.cennik.FabrykaPolitykiCenowej;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaDostepnosciSprzetu;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaLimituAktywnychWypozyczen;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaWypozyczenia;
import pl.wsb.wypozyczalnia.infrastruktura.DaneStartowe;
import pl.wsb.wypozyczalnia.infrastruktura.DziennikZdarzen;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumKlientowWPamieci;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumSprzetuWPamieci;
import pl.wsb.wypozyczalnia.infrastruktura.RepozytoriumWypozyczenWPamieci;
import pl.wsb.wypozyczalnia.ui.KonsolaAplikacji;

import java.util.Scanner;

// Punkt startowy: ręczne tworzenie i łączenie obiektów (bez kontenera DI)
public class Main {
    public static void main(String[] args) {
        RepozytoriumKlientowWPamieci klienci = new RepozytoriumKlientowWPamieci();
        RepozytoriumSprzetuWPamieci sprzet = new RepozytoriumSprzetuWPamieci();
        RepozytoriumWypozyczenWPamieci wypozyczenia = new RepozytoriumWypozyczenWPamieci();
        DaneStartowe.zaladuj(klienci, sprzet);

        RegulaWypozyczenia reguly = new RegulaDostepnosciSprzetu();
        reguly.ustawNastepna(new RegulaLimituAktywnychWypozyczen());

        SerwisWypozyczen serwisWypozyczen = new SerwisWypozyczen(
                klienci, sprzet, wypozyczenia, new FabrykaPolitykiCenowej(), reguly);
        SerwisZwrotow serwisZwrotow = new SerwisZwrotow(wypozyczenia, sprzet);
        serwisZwrotow.dodajObserwatora(new KontrolaSerwisowa(sprzet));
        serwisZwrotow.dodajObserwatora(new DziennikZdarzen(System.out));

        new KonsolaAplikacji(new Scanner(System.in), System.out, serwisWypozyczen, serwisZwrotow).uruchom();
    }
}
