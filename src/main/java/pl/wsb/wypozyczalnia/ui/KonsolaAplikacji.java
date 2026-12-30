package pl.wsb.wypozyczalnia.ui;

import pl.wsb.wypozyczalnia.aplikacja.SerwisWypozyczen;
import pl.wsb.wypozyczalnia.aplikacja.SerwisZwrotow;
import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.IdWypozyczenia;
import pl.wsb.wypozyczalnia.domena.OkresWypozyczenia;
import pl.wsb.wypozyczalnia.domena.Sprzet;
import pl.wsb.wypozyczalnia.domena.WyjatekDomenowy;
import pl.wsb.wypozyczalnia.domena.Wypozyczenie;

import java.io.PrintStream;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

// Interfejs użytkownika w konsoli: tylko wczytuje dane i wywołuje serwisy aplikacji
public class KonsolaAplikacji {

    private final Scanner wejscie;
    private final PrintStream wyjscie;
    private final SerwisWypozyczen serwisWypozyczen;
    private final SerwisZwrotow serwisZwrotow;

    public KonsolaAplikacji(Scanner wejscie, PrintStream wyjscie,
                            SerwisWypozyczen serwisWypozyczen, SerwisZwrotow serwisZwrotow) {
        this.wejscie = wejscie;
        this.wyjscie = wyjscie;
        this.serwisWypozyczen = serwisWypozyczen;
        this.serwisZwrotow = serwisZwrotow;
    }

    public void uruchom() {
        boolean dziala = true;
        while (dziala) {
            wyjscie.println();
            wyjscie.println("=== Wypożyczalnia sprzętu sportowego ===");
            wyjscie.println("1. Wypożycz sprzęt");
            wyjscie.println("2. Zwróć sprzęt");
            wyjscie.println("3. Lista sprzętu");
            wyjscie.println("4. Historia klienta");
            wyjscie.println("0. Wyjście");
            String opcja = wczytaj("Wybierz opcję: ");
            dziala = obsluz(opcja);
        }
    }

    private boolean obsluz(String opcja) {
        try {
            switch (opcja) {
                case "1" -> {
                    IdKlienta klient = new IdKlienta(wczytaj("Id klienta (np. K1): "));
                    List<IdSprzetu> sprzet = Arrays.stream(wczytaj("Id sprzętu po przecinku (np. S1,S3): ").split(","))
                            .map(IdSprzetu::new)
                            .toList();
                    LocalDate od = LocalDate.parse(wczytaj("Data początku (RRRR-MM-DD): "));
                    LocalDate doDnia = LocalDate.parse(wczytaj("Planowana data zwrotu (RRRR-MM-DD): "));
                    Wypozyczenie w = serwisWypozyczen.wypozycz(klient, sprzet, new OkresWypozyczenia(od, doDnia));
                    wyjscie.println("Utworzono wypożyczenie " + w.id() + ", koszt: " + w.koszt());
                }
                case "2" -> {
                    IdWypozyczenia id = new IdWypozyczenia(wczytaj("Id wypożyczenia (np. W1): "));
                    LocalDate data = LocalDate.parse(wczytaj("Data zwrotu (RRRR-MM-DD): "));
                    Wypozyczenie w = serwisZwrotow.zwroc(id, data);
                    wyjscie.println("Zwrócono " + w.id() + ". Kara: " + w.kara() + ", do zapłaty: " + w.naleznosc());
                }
                case "3" -> {
                    for (Sprzet s : serwisWypozyczen.calySprzet()) {
                        wyjscie.println(s.id() + " | " + s.nazwa() + " | " + s.stawkaDzienna() + "/dzień | "
                                + s.status() + " | wypożyczeń: " + s.liczbaWypozyczen());
                    }
                }
                case "4" -> {
                    IdKlienta klient = new IdKlienta(wczytaj("Id klienta (np. K1): "));
                    List<Wypozyczenie> historia = serwisWypozyczen.wypozyczeniaKlienta(klient);
                    if (historia.isEmpty()) {
                        wyjscie.println("Klient " + klient + " nie ma jeszcze wypożyczeń");
                    }
                    for (Wypozyczenie w : historia) {
                        wyjscie.println(w.id() + " | " + w.okres().poczatek() + " - " + w.okres().koniec() + " | "
                                + w.status() + " | koszt: " + w.koszt() + " | do zapłaty: " + w.naleznosc());
                    }
                }
                case "0" -> {
                    wyjscie.println("Do zobaczenia!");
                    return false;
                }
                default -> wyjscie.println("Nieznana opcja: " + opcja);
            }
        } catch (WyjatekDomenowy e) {
            wyjscie.println("Błąd: " + e.getMessage());
        }
        return true;
    }

    private String wczytaj(String pytanie) {
        wyjscie.print(pytanie);
        return wejscie.hasNextLine() ? wejscie.nextLine().trim() : "0";
    }
}
