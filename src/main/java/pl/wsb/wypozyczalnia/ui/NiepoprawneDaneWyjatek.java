package pl.wsb.wypozyczalnia.ui;

// Dane wpisane w konsoli mają zły format, np. data
public class NiepoprawneDaneWyjatek extends RuntimeException {

    public NiepoprawneDaneWyjatek(String komunikat, Throwable przyczyna) {
        super(komunikat, przyczyna);
    }
}
