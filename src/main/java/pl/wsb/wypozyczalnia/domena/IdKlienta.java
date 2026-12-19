package pl.wsb.wypozyczalnia.domena;

// Obiekt wartości: identyfikator klienta, np. K1
public record IdKlienta(String wartosc) {

    public IdKlienta {
        if (wartosc == null || wartosc.isBlank()) {
            throw new WyjatekDomenowy("Identyfikator klienta nie może być pusty");
        }
        wartosc = wartosc.trim().toUpperCase();
    }

    @Override
    public String toString() {
        return wartosc;
    }
}
