package pl.wsb.wypozyczalnia.domena.reguly;

import pl.wsb.wypozyczalnia.domena.LimitWypozyczenPrzekroczonyWyjatek;

// R3: klient może mieć najwyżej 2 aktywne wypożyczenia
public class RegulaLimituAktywnychWypozyczen extends RegulaWypozyczenia {

    public static final int LIMIT_AKTYWNYCH = 2;

    @Override
    protected void weryfikuj(WniosekOWypozyczenie wniosek) {
        if (wniosek.liczbaAktywnychWypozyczen() >= LIMIT_AKTYWNYCH) {
            throw new LimitWypozyczenPrzekroczonyWyjatek(wniosek.klient().id(), LIMIT_AKTYWNYCH);
        }
    }
}
