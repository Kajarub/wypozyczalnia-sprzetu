package pl.wsb.wypozyczalnia.infrastruktura;

import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.Pieniadze;
import pl.wsb.wypozyczalnia.domena.RepozytoriumKlientow;
import pl.wsb.wypozyczalnia.domena.RepozytoriumSprzetu;
import pl.wsb.wypozyczalnia.domena.Sprzet;
import pl.wsb.wypozyczalnia.domena.TypKlienta;

// Przykładowi klienci i sprzęt, żeby aplikacja po starcie miała na czym działać
public final class DaneStartowe {

    private DaneStartowe() {
    }

    public static void zaladuj(RepozytoriumKlientow klienci, RepozytoriumSprzetu sprzet) {
        klienci.zapisz(new Klient(new IdKlienta("K1"), "Anna Nowak", TypKlienta.STANDARDOWY));
        klienci.zapisz(new Klient(new IdKlienta("K2"), "Jan Kowalski", TypKlienta.STUDENT));
        klienci.zapisz(new Klient(new IdKlienta("K3"), "Ewa Wiśniewska", TypKlienta.STUDENT));

        sprzet.zapisz(new Sprzet(new IdSprzetu("S1"), "Narty Atomic 170", Pieniadze.zlote("60")));
        sprzet.zapisz(new Sprzet(new IdSprzetu("S2"), "Deska snowboardowa Burton", Pieniadze.zlote("70")));
        sprzet.zapisz(new Sprzet(new IdSprzetu("S3"), "Rower górski Kross", Pieniadze.zlote("40")));
        sprzet.zapisz(new Sprzet(new IdSprzetu("S4"), "Kask narciarski", Pieniadze.zlote("15")));

        Sprzet wSerwisie = new Sprzet(new IdSprzetu("S5"), "Narty Rossignol 160", Pieniadze.zlote("55"));
        wSerwisie.przekazDoSerwisu();
        sprzet.zapisz(wSerwisie);
    }
}
