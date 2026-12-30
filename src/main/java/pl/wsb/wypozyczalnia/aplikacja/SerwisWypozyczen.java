package pl.wsb.wypozyczalnia.aplikacja;

import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.IdWypozyczenia;
import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.OkresWypozyczenia;
import pl.wsb.wypozyczalnia.domena.PozycjaWypozyczenia;
import pl.wsb.wypozyczalnia.domena.RepozytoriumKlientow;
import pl.wsb.wypozyczalnia.domena.RepozytoriumSprzetu;
import pl.wsb.wypozyczalnia.domena.RepozytoriumWypozyczen;
import pl.wsb.wypozyczalnia.domena.Sprzet;
import pl.wsb.wypozyczalnia.domena.WyjatekDomenowy;
import pl.wsb.wypozyczalnia.domena.Wypozyczenie;
import pl.wsb.wypozyczalnia.domena.cennik.FabrykaPolitykiCenowej;
import pl.wsb.wypozyczalnia.domena.reguly.RegulaWypozyczenia;
import pl.wsb.wypozyczalnia.domena.reguly.WniosekOWypozyczenie;

import java.util.List;

// UC1: wypożyczenie sprzętu; zależy tylko od interfejsów, obiekty dostaje przez konstruktor
public class SerwisWypozyczen {

    private final RepozytoriumKlientow klienci;
    private final RepozytoriumSprzetu sprzet;
    private final RepozytoriumWypozyczen wypozyczenia;
    private final FabrykaPolitykiCenowej fabrykaPolityk;
    private final RegulaWypozyczenia reguly;

    public SerwisWypozyczen(RepozytoriumKlientow klienci, RepozytoriumSprzetu sprzet,
                            RepozytoriumWypozyczen wypozyczenia, FabrykaPolitykiCenowej fabrykaPolityk,
                            RegulaWypozyczenia reguly) {
        this.klienci = klienci;
        this.sprzet = sprzet;
        this.wypozyczenia = wypozyczenia;
        this.fabrykaPolityk = fabrykaPolityk;
        this.reguly = reguly;
    }

    public Wypozyczenie wypozycz(IdKlienta idKlienta, List<IdSprzetu> idSprzetu, OkresWypozyczenia okres) {
        if (idSprzetu.isEmpty()) {
            throw new WyjatekDomenowy("Wybierz co najmniej jeden sprzęt");
        }
        Klient klient = klienci.pobierz(idKlienta);
        List<Sprzet> wybranySprzet = idSprzetu.stream().map(sprzet::pobierz).toList();
        int aktywne = wypozyczenia.aktywneKlienta(idKlienta).size();
        reguly.sprawdz(new WniosekOWypozyczenie(klient, wybranySprzet, aktywne));

        Wypozyczenie wypozyczenie = new Wypozyczenie(noweId(), klient, okres, fabrykaPolityk.dla(klient.typ()));
        // Najpierw pozycje (limit 3 w agregacie), dopiero potem zmiana statusu sprzętu
        wybranySprzet.forEach(s -> wypozyczenie.dodajPozycje(PozycjaWypozyczenia.z(s)));
        wybranySprzet.forEach(Sprzet::wypozycz);
        wypozyczenia.zapisz(wypozyczenie);
        return wypozyczenie;
    }

    public List<Sprzet> dostepnySprzet() {
        return sprzet.dostepne();
    }

    public List<Sprzet> calySprzet() {
        return sprzet.wszystkie();
    }

    public List<Wypozyczenie> wypozyczeniaKlienta(IdKlienta idKlienta) {
        klienci.pobierz(idKlienta);
        return wypozyczenia.wszystkie().stream()
                .filter(w -> w.idKlienta().equals(idKlienta))
                .toList();
    }

    private IdWypozyczenia noweId() {
        return new IdWypozyczenia("W" + (wypozyczenia.wszystkie().size() + 1));
    }
}
