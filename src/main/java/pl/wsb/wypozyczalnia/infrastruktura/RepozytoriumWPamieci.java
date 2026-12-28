package pl.wsb.wypozyczalnia.infrastruktura;

import pl.wsb.wypozyczalnia.domena.Encja;
import pl.wsb.wypozyczalnia.domena.Repozytorium;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Generyczne repozytorium w pamięci: ograniczenie T extends Encja<ID> daje dostęp do id()
public class RepozytoriumWPamieci<T extends Encja<ID>, ID> implements Repozytorium<T, ID> {

    private final Map<ID, T> dane = new LinkedHashMap<>();

    @Override
    public void zapisz(T encja) {
        dane.put(encja.id(), encja);
    }

    @Override
    public Optional<T> znajdz(ID id) {
        return Optional.ofNullable(dane.get(id));
    }

    @Override
    public List<T> wszystkie() {
        return List.copyOf(dane.values());
    }
}
