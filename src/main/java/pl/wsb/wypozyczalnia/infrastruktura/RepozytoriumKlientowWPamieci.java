package pl.wsb.wypozyczalnia.infrastruktura;

import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.RepozytoriumKlientow;

public class RepozytoriumKlientowWPamieci extends RepozytoriumWPamieci<Klient, IdKlienta>
        implements RepozytoriumKlientow {
}
