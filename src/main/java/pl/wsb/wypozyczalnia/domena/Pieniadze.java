package pl.wsb.wypozyczalnia.domena;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Obiekt wartości: kwota w złotych, zawsze >= 0 i z dokładnością do groszy
public record Pieniadze(BigDecimal kwota) {

    public static final Pieniadze ZERO = new Pieniadze(BigDecimal.ZERO);

    public Pieniadze {
        if (kwota == null) {
            throw new WyjatekDomenowy("Kwota jest wymagana");
        }
        if (kwota.signum() < 0) {
            throw new WyjatekDomenowy("Kwota nie może być ujemna: " + kwota);
        }
        kwota = kwota.setScale(2, RoundingMode.HALF_UP);
    }

    public static Pieniadze zlote(String kwota) {
        return new Pieniadze(new BigDecimal(kwota));
    }

    public Pieniadze dodaj(Pieniadze inne) {
        return new Pieniadze(kwota.add(inne.kwota));
    }

    public Pieniadze razy(int mnoznik) {
        if (mnoznik < 0) {
            throw new WyjatekDomenowy("Mnożnik nie może być ujemny: " + mnoznik);
        }
        return new Pieniadze(kwota.multiply(BigDecimal.valueOf(mnoznik)));
    }

    public Pieniadze procent(int procent) {
        if (procent < 0) {
            throw new WyjatekDomenowy("Procent nie może być ujemny: " + procent);
        }
        return new Pieniadze(kwota.multiply(BigDecimal.valueOf(procent)).divide(BigDecimal.valueOf(100)));
    }

    @Override
    public String toString() {
        return kwota + " zł";
    }
}
