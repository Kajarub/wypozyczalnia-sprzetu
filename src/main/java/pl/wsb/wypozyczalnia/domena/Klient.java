package pl.wsb.wypozyczalnia.domena;

// Encja: osoba wypożyczająca sprzęt
public class Klient extends Encja<IdKlienta> {

    private final String imieINazwisko;
    private final TypKlienta typ;

    public Klient(IdKlienta id, String imieINazwisko, TypKlienta typ) {
        super(id);
        if (imieINazwisko == null || imieINazwisko.isBlank()) {
            throw new WyjatekDomenowy("Imię i nazwisko klienta jest wymagane");
        }
        if (typ == null) {
            throw new WyjatekDomenowy("Typ klienta jest wymagany");
        }
        this.imieINazwisko = imieINazwisko.trim();
        this.typ = typ;
    }

    public String imieINazwisko() {
        return imieINazwisko;
    }

    public TypKlienta typ() {
        return typ;
    }

    @Override
    public String toString() {
        return id() + " " + imieINazwisko + " (" + typ + ")";
    }
}
