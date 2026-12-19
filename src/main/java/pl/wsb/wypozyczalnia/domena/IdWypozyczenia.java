package pl.wsb.wypozyczalnia.domena;

// Obiekt wartości: identyfikator wypożyczenia, np. W1
public record IdWypozyczenia(String wartosc) {

    public IdWypozyczenia {
        if (wartosc == null || wartosc.isBlank()) {
            throw new WyjatekDomenowy("Identyfikator wypożyczenia nie może być pusty");
        }
        wartosc = wartosc.trim().toUpperCase();
    }

    @Override
    public String toString() {
        return wartosc;
    }
}
