package pl.wsb.wypozyczalnia.domena;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Obiekt wartości: okres wypożyczenia od 1 do 14 dni
public record OkresWypozyczenia(LocalDate poczatek, LocalDate koniec) {

    public static final int MAKSYMALNA_LICZBA_DNI = 14;

    public OkresWypozyczenia {
        if (poczatek == null || koniec == null) {
            throw new WyjatekDomenowy("Data początku i końca wypożyczenia są wymagane");
        }
        if (!koniec.isAfter(poczatek)) {
            throw new WyjatekDomenowy("Data końca musi być po dacie początku");
        }
        long dni = ChronoUnit.DAYS.between(poczatek, koniec);
        if (dni > MAKSYMALNA_LICZBA_DNI) {
            throw new WyjatekDomenowy("Wypożyczenie może trwać najwyżej " + MAKSYMALNA_LICZBA_DNI + " dni, podano: " + dni);
        }
    }

    public int liczbaDni() {
        return (int) ChronoUnit.DAYS.between(poczatek, koniec);
    }
}
