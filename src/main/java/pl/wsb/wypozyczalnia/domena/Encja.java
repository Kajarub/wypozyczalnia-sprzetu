package pl.wsb.wypozyczalnia.domena;

import java.util.Objects;

// Klasa bazowa encji: tożsamość wyznacza identyfikator, nie wartości pól
public abstract class Encja<ID> {

    private final ID id;

    protected Encja(ID id) {
        if (id == null) {
            throw new WyjatekDomenowy("Identyfikator encji jest wymagany");
        }
        this.id = id;
    }

    public ID id() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id.equals(((Encja<?>) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
