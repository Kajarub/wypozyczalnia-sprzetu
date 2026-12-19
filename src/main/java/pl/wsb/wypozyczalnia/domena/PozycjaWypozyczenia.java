package pl.wsb.wypozyczalnia.domena;

// Obiekt wartości: sprzęt w wypożyczeniu ze stawką z chwili wypożyczenia
public record PozycjaWypozyczenia(IdSprzetu idSprzetu, Pieniadze stawkaDzienna) {

    public PozycjaWypozyczenia {
        if (idSprzetu == null || stawkaDzienna == null) {
            throw new WyjatekDomenowy("Pozycja wymaga sprzętu i stawki dziennej");
        }
    }

    public static PozycjaWypozyczenia z(Sprzet sprzet) {
        return new PozycjaWypozyczenia(sprzet.id(), sprzet.stawkaDzienna());
    }
}
