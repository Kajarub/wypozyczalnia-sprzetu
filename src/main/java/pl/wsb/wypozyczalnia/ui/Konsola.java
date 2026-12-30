package pl.wsb.wypozyczalnia.ui;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

// Wspólne wejście i wyjście konsoli dla menu i poleceń
public class Konsola {

    private final Scanner wejscie;
    private final PrintStream wyjscie;

    public Konsola(Scanner wejscie, PrintStream wyjscie) {
        this.wejscie = wejscie;
        this.wyjscie = wyjscie;
    }

    public String wczytaj(String pytanie) {
        wyjscie.print(pytanie);
        return wejscie.hasNextLine() ? wejscie.nextLine().trim() : "0";
    }

    public LocalDate wczytajDate(String pytanie) {
        String tekst = wczytaj(pytanie);
        try {
            return LocalDate.parse(tekst);
        } catch (DateTimeParseException e) {
            throw new NiepoprawneDaneWyjatek("Niepoprawna data \"" + tekst + "\", użyj formatu RRRR-MM-DD", e);
        }
    }

    public void wypisz(String tekst) {
        wyjscie.println(tekst);
    }
}
