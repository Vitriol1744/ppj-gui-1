package main;

import java.util.Date;

public class Manager extends Recepcjonista {
    //TODO(v1tr10l7): Teams list, and Responsibilities list for each team

    public Manager(String imie, String nazwisko, Date data_urodzenia, DzialPracownikow dzial, String login, String haslo) {
        super(imie, nazwisko, data_urodzenia, dzial, login, haslo);
    }
}
