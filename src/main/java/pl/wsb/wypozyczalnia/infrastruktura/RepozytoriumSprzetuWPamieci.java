package pl.wsb.wypozyczalnia.infrastruktura;

import pl.wsb.wypozyczalnia.domena.IdSprzetu;
import pl.wsb.wypozyczalnia.domena.RepozytoriumSprzetu;
import pl.wsb.wypozyczalnia.domena.Sprzet;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Implementacja w pamięci: mapa daje wyszukiwanie po id w czasie stałym
public class RepozytoriumSprzetuWPamieci implements RepozytoriumSprzetu {

    private final Map<IdSprzetu, Sprzet> dane = new LinkedHashMap<>();

    @Override
    public void zapisz(Sprzet sprzet) {
        dane.put(sprzet.id(), sprzet);
    }

    @Override
    public Optional<Sprzet> znajdz(IdSprzetu id) {
        return Optional.ofNullable(dane.get(id));
    }

    @Override
    public List<Sprzet> wszystkie() {
        return List.copyOf(dane.values());
    }

    @Override
    public List<Sprzet> dostepne() {
        return dane.values().stream()
                .filter(Sprzet::czyDostepny)
                .toList();
    }
}
