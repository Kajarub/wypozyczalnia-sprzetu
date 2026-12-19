package pl.wsb.wypozyczalnia.domena;

public class SprzetNiedostepnyWyjatek extends WyjatekDomenowy {

    public SprzetNiedostepnyWyjatek(IdSprzetu id, StatusSprzetu status) {
        super("Sprzęt " + id + " jest niedostępny (status: " + status + ")");
    }
}
