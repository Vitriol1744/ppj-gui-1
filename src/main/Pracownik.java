package main;

import java.util.Date;

public abstract class Pracownik implements Comparable<Pracownik>
{
    private String id;
    private String imie;
    private String nazwisko;
    private Date data_urodzenia;
    private DzialPracownikow dzial;
    private boolean czyZdrowy;
    //TODO(v1tr10l7): Employees list


    Pracownik(String imie, String nazwisko, Date data_urodzenia, DzialPracownikow dzial)
    {
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.data_urodzenia = data_urodzenia;
        this.dzial = dzial;
        this.czyZdrowy = true;
    }

    public String getID()
    {
        return id;
    }
    public String getName()
    {
        return imie;
    }
    public String getLastname()
    {
        return nazwisko;
    }

    public boolean isCzyZdrowy() {
        return czyZdrowy;
    }

    @Override
    public int compareTo(Pracownik other)
    {
        if (other == null) throw new NullPointerException("pracownik jest null");

        int result = this.nazwisko.compareTo(other.nazwisko);
        if (result != 0) return result;

        return imie.compareTo(other.imie);
    }
}
