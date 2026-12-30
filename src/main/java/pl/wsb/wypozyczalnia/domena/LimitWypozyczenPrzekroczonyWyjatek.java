package pl.wsb.wypozyczalnia.domena;

public class LimitWypozyczenPrzekroczonyWyjatek extends WyjatekDomenowy {

    public LimitWypozyczenPrzekroczonyWyjatek(IdKlienta idKlienta, int limit) {
        super("Klient " + idKlienta + " ma już " + limit + " aktywne wypożyczenia (limit " + limit + ")");
    }
}
