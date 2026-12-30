package pl.wsb.wypozyczalnia.domena;

// Encja: egzemplarz sprzętu ze stawką dzienną i statusem dostępności
public class Sprzet extends Encja<IdSprzetu> {

    public static final int WYPOZYCZEN_DO_SERWISU = 5;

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

    // R10: po każdych 5 wypożyczeniach sprzęt wymaga serwisu
    public boolean wymagaSerwisu() {
        return status == StatusSprzetu.DOSTEPNY
                && liczbaWypozyczen > 0
                && liczbaWypozyczen % WYPOZYCZEN_DO_SERWISU == 0;
    }

    public void przekazDoSerwisu() {
        if (status != StatusSprzetu.DOSTEPNY) {
            throw new WyjatekDomenowy("Do serwisu można przekazać tylko dostępny sprzęt, " + id() + " ma status " + status);
        }
        status = StatusSprzetu.W_SERWISIE;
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
