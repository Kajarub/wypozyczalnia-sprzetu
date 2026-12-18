package pl.wsb.wypozyczalnia.domena;

// Bazowy wyjątek dla naruszeń reguł biznesowych
public class WyjatekDomenowy extends RuntimeException {

    public WyjatekDomenowy(String komunikat) {
        super(komunikat);
    }
}
