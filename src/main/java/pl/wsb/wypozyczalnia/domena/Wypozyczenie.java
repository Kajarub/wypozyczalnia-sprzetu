package pl.wsb.wypozyczalnia.domena;

import pl.wsb.wypozyczalnia.domena.cennik.PolitykaCenowa;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Agregat: sam pilnuje limitu pozycji i swojego stanu
public class Wypozyczenie extends Encja<IdWypozyczenia> {

    public static final int MAKSYMALNA_LICZBA_POZYCJI = 3;
    public static final int PROCENT_STAWKI_KARY_ZA_DZIEN = 50;

    private final IdKlienta idKlienta;
    private final OkresWypozyczenia okres;
    private final PolitykaCenowa politykaCenowa;
    private final List<PozycjaWypozyczenia> pozycje = new ArrayList<>();
    private StatusWypozyczenia status = StatusWypozyczenia.AKTYWNE;
    private LocalDate dataZwrotu;

    public Wypozyczenie(IdWypozyczenia id, Klient klient, OkresWypozyczenia okres, PolitykaCenowa politykaCenowa) {
        super(id);
        if (klient == null || okres == null || politykaCenowa == null) {
            throw new WyjatekDomenowy("Wypożyczenie wymaga klienta, okresu i polityki cenowej");
        }
        this.idKlienta = klient.id();
        this.okres = okres;
        this.politykaCenowa = politykaCenowa;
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

    // Agregat nie zna rabatów: koszt liczy wybrana polityka cenowa
    public Pieniadze koszt() {
        return politykaCenowa.koszt(pozycje(), okres.liczbaDni());
    }

    // R8: zwrot kończy wypożyczenie, drugi zwrot jest zablokowany
    public void zwroc(LocalDate dataZwrotu) {
        if (status == StatusWypozyczenia.ZAKONCZONE) {
            throw new WyjatekDomenowy("Wypożyczenie " + id() + " zostało już zwrócone");
        }
        if (dataZwrotu == null || dataZwrotu.isBefore(okres.poczatek())) {
            throw new WyjatekDomenowy("Data zwrotu nie może być przed początkiem wypożyczenia");
        }
        this.dataZwrotu = dataZwrotu;
        this.status = StatusWypozyczenia.ZAKONCZONE;
    }

    public int dniSpoznienia() {
        if (dataZwrotu == null) {
            return 0;
        }
        return (int) Math.max(0, ChronoUnit.DAYS.between(okres.koniec(), dataZwrotu));
    }

    // R9: za każdy dzień spóźnienia 50% stawki dziennej każdej sztuki
    public Pieniadze kara() {
        Pieniadze suma = Pieniadze.ZERO;
        for (PozycjaWypozyczenia pozycja : pozycje) {
            suma = suma.dodaj(pozycja.stawkaDzienna().procent(PROCENT_STAWKI_KARY_ZA_DZIEN).razy(dniSpoznienia()));
        }
        return suma;
    }

    public Pieniadze naleznosc() {
        return koszt().dodaj(kara());
    }

    public Optional<LocalDate> dataZwrotu() {
        return Optional.ofNullable(dataZwrotu);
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
