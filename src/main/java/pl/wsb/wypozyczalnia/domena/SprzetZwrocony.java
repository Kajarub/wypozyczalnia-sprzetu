package pl.wsb.wypozyczalnia.domena;

import java.time.LocalDate;
import java.util.List;

// Zdarzenie domenowe: wypożyczenie zostało zwrócone
public record SprzetZwrocony(IdWypozyczenia idWypozyczenia, IdKlienta idKlienta,
                             List<IdSprzetu> sprzet, LocalDate dataZwrotu, Pieniadze kara) {

    public SprzetZwrocony {
        sprzet = List.copyOf(sprzet);
    }

    public static SprzetZwrocony z(Wypozyczenie wypozyczenie) {
        return new SprzetZwrocony(
                wypozyczenie.id(),
                wypozyczenie.idKlienta(),
                wypozyczenie.pozycje().stream().map(PozycjaWypozyczenia::idSprzetu).toList(),
                wypozyczenie.dataZwrotu().orElseThrow(() -> new WyjatekDomenowy("Wypożyczenie nie zostało zwrócone")),
                wypozyczenie.kara());
    }
}
