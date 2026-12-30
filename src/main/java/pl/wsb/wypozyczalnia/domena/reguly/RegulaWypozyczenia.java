package pl.wsb.wypozyczalnia.domena.reguly;

// Łańcuch zobowiązań: każda reguła dopuszczenia to osobne ogniwo, nową dokłada się bez zmiany serwisu
public abstract class RegulaWypozyczenia {

    private RegulaWypozyczenia nastepna;

    public RegulaWypozyczenia ustawNastepna(RegulaWypozyczenia nastepna) {
        this.nastepna = nastepna;
        return nastepna;
    }

    public void sprawdz(WniosekOWypozyczenie wniosek) {
        weryfikuj(wniosek);
        if (nastepna != null) {
            nastepna.sprawdz(wniosek);
        }
    }

    // Rzuca wyjątek domenowy, gdy reguła nie jest spełniona
    protected abstract void weryfikuj(WniosekOWypozyczenie wniosek);
}
