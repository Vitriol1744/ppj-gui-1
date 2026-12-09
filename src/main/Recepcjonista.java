package main;

import java.util.Date;

public class Recepcjonista extends Pracownik
{
    private String login;
    private String haslo;
    private String initial;

    public Recepcjonista(String imie, String nazwisko, Date data_urodzenia, DzialPracownikow dzial, String login, String haslo) {
        super(imie, nazwisko, data_urodzenia, dzial);
        this.login = login;
        this.haslo = haslo;
        this.initial = "" + imie.charAt(0) + nazwisko.charAt(0);
    }
}
