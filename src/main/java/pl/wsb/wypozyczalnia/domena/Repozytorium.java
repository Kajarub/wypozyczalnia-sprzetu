package pl.wsb.wypozyczalnia.domena;

import java.util.List;
import java.util.Optional;

// Repozytorium w domenie: domena zna tylko interfejs, a nie sposób przechowywania
public interface Repozytorium<T extends Encja<ID>, ID> {

    void zapisz(T encja);

    Optional<T> znajdz(ID id);

    List<T> wszystkie();

    // Zamiast null: brak encji kończy się wyjątkiem domenowym
    default T pobierz(ID id) {
        return znajdz(id).orElseThrow(() -> new WyjatekDomenowy("Nie znaleziono: " + id));
    }
}
