package pl.wsb.wypozyczalnia.ui.polecenia;

// Wzorzec Command: jedna opcja menu = jedno polecenie
public interface Polecenie {

    String opis();

    void wykonaj();
}
