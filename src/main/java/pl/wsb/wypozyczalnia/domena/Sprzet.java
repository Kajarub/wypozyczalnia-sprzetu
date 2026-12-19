package pl.wsb.wypozyczalnia.domena;

// Encja: egzemplarz sprzętu ze stawką dzienną i statusem dostępności
public class Sprzet extends Encja<IdSprzetu> {

    private final String nazwa;
    private final Pieniadze stawkaDzienna;
    private StatusSprzetu status;
    private int liczbaWypozyczen;

    public Sprzet(IdSprzetu id, String nazwa, Pieniadze stawkaDzienna) {
        super(id);
        if (nazwa == null || nazwa.isBlank()) {
            throw new WyjatekDomenowy("Nazwa sprzętu jest wymagana");
        }
        if (stawkaDzienna == null || stawkaDzienna.kwota().signum() == 0) {
            throw new WyjatekDomenowy("Stawka dzienna musi być większa od zera");
        }
        this.nazwa = nazwa.trim();
        this.stawkaDzienna = stawkaDzienna;
        this.status = StatusSprzetu.DOSTEPNY;
    }

    public void wypozycz() {
        if (!czyDostepny()) {
            throw new SprzetNiedostepnyWyjatek(id(), status);
        }
        status = StatusSprzetu.WYPOZYCZONY;
    }

    public void zwroc() {
        if (status != StatusSprzetu.WYPOZYCZONY) {
            throw new WyjatekDomenowy("Sprzęt " + id() + " nie jest wypożyczony");
        }
        status = StatusSprzetu.DOSTEPNY;
        liczbaWypozyczen++;
    }

    public boolean czyDostepny() {
        return status == StatusSprzetu.DOSTEPNY;
    }

    public String nazwa() {
        return nazwa;
    }

    public Pieniadze stawkaDzienna() {
        return stawkaDzienna;
    }

    public StatusSprzetu status() {
        return status;
    }

    public int liczbaWypozyczen() {
        return liczbaWypozyczen;
    }
}
