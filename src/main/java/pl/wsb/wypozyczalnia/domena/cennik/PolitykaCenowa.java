package pl.wsb.wypozyczalnia.domena.cennik;

import pl.wsb.wypozyczalnia.domena.Pieniadze;
import pl.wsb.wypozyczalnia.domena.PozycjaWypozyczenia;

import java.util.List;

// Strategia: sposób liczenia kosztu w osobnych klasach zamiast warunków w agregacie
public interface PolitykaCenowa {

    Pieniadze koszt(List<PozycjaWypozyczenia> pozycje, int liczbaDni);
}
