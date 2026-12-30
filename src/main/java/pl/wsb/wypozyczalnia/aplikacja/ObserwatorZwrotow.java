package pl.wsb.wypozyczalnia.aplikacja;

import pl.wsb.wypozyczalnia.domena.SprzetZwrocony;

// Obserwator: reaguje na zwrot, a serwis zwrotów nie zna jego klasy
public interface ObserwatorZwrotow {

    void poZwrocie(SprzetZwrocony zdarzenie);
}
