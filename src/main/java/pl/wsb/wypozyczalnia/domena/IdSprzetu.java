package pl.wsb.wypozyczalnia.domena;

// Obiekt wartości: identyfikator egzemplarza sprzętu, np. S1
public record IdSprzetu(String wartosc) {

    public IdSprzetu {
        if (wartosc == null || wartosc.isBlank()) {
            throw new WyjatekDomenowy("Identyfikator egzemplarza sprzętu nie może być pusty");
        }
        wartosc = wartosc.trim().toUpperCase();
    }

    @Override
    public String toString() {
        return wartosc;
    }
}
