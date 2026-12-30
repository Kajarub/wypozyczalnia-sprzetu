package pl.wsb.wypozyczalnia.domena.cennik;

import pl.wsb.wypozyczalnia.domena.TypKlienta;

// Fabryka: wybór polityki cenowej dla typu klienta w jednym miejscu
public class FabrykaPolitykiCenowej {

    private final PolitykaCenowa standardowa = new PolitykaStandardowa();
    private final PolitykaCenowa studencka = new PolitykaStudencka();

    public PolitykaCenowa dla(TypKlienta typKlienta) {
        return switch (typKlienta) {
            case STANDARDOWY -> standardowa;
            case STUDENT -> studencka;
        };
    }
}
