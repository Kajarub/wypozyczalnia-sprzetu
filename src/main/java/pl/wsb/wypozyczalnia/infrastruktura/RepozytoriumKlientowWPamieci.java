package pl.wsb.wypozyczalnia.infrastruktura;

import pl.wsb.wypozyczalnia.domena.IdKlienta;
import pl.wsb.wypozyczalnia.domena.Klient;
import pl.wsb.wypozyczalnia.domena.RepozytoriumKlientow;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RepozytoriumKlientowWPamieci implements RepozytoriumKlientow {

    private final Map<IdKlienta, Klient> dane = new LinkedHashMap<>();

    @Override
    public void zapisz(Klient klient) {
        dane.put(klient.id(), klient);
    }

    @Override
    public Optional<Klient> znajdz(IdKlienta id) {
        return Optional.ofNullable(dane.get(id));
    }

    @Override
    public List<Klient> wszystkie() {
        return List.copyOf(dane.values());
    }
}
