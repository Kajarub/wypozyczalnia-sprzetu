package pl.wsb.wypozyczalnia.domena;

import java.util.ArrayList;
import java.util.List;

// Agregat: sam pilnuje limitu pozycji i swojego stanu
public class Wypozyczenie extends Encja<IdWypozyczenia> {

    public static final int MAKSYMALNA_LICZBA_POZYCJI = 3;

    private final IdKlienta idKlienta;
    private final OkresWypozyczenia okres;
    private final List<PozycjaWypozyczenia> pozycje = new ArrayList<>();
    private StatusWypozyczenia status = StatusWypozyczenia.AKTYWNE;

    public Wypozyczenie(IdWypozyczenia id, IdKlienta idKlienta, OkresWypozyczenia okres) {
        super(id);
        if (idKlienta == null || okres == null) {
            throw new WyjatekDomenowy("Wypożyczenie wymaga klienta i okresu");
        }
        this.idKlienta = idKlienta;
        this.okres = okres;
    }

    public void dodajPozycje(PozycjaWypozyczenia pozycja) {
        if (status != StatusWypozyczenia.AKTYWNE) {
            throw new WyjatekDomenowy("Nie można zmieniać zakończonego wypożyczenia");
        }
        if (pozycje.size() >= MAKSYMALNA_LICZBA_POZYCJI) {
            throw new WyjatekDomenowy("Wypożyczenie może obejmować najwyżej "
                    + MAKSYMALNA_LICZBA_POZYCJI + " sztuki sprzętu");
        }
        boolean juzJest = pozycje.stream()
                .anyMatch(p -> p.idSprzetu().equals(pozycja.idSprzetu()));
        if (juzJest) {
            throw new WyjatekDomenowy("Sprzęt " + pozycja.idSprzetu() + " jest już w tym wypożyczeniu");
        }
        pozycje.add(pozycja);
    }

    public IdKlienta idKlienta() {
        return idKlienta;
    }

    public OkresWypozyczenia okres() {
        return okres;
    }

    // Kopia obronna: z zewnątrz nie da się zmienić listy pozycji
    public List<PozycjaWypozyczenia> pozycje() {
        return List.copyOf(pozycje);
    }

    public StatusWypozyczenia status() {
        return status;
    }
}
