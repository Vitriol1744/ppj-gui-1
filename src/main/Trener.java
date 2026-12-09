package main;

import java.util.Date;

public class Trener extends Pracownik {
    private String specializacja;

    public Trener(String imie, String nazwisko, Date data_urodzenia, DzialPracownikow dzial, String specializacja) {
        super(imie, nazwisko, data_urodzenia, dzial);
        this.specializacja = specializacja;
    }
}
