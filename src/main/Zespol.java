package main;

import java.util.List;

public class Zespol
{
    private String nazwa;
    private Manager manager;
    private List<Pracownik> pracownicy;

    public void addEmployee(Pracownik e)
    {
        if (e instanceof Manager)
            throw new IllegalArgumentException("nie mozna dodac managera jako pracownika");
        pracownicy.add(e);
    }
    public void addEmployees(List<Pracownik> employees)
    {
        for (Pracownik e : employees)
        {
            if (e instanceof Manager)
                throw new IllegalArgumentException("Nie mozna dodac managera jako pracownika");
            pracownicy.add(e);
        }
    }

    public boolean maChoregoPracownika() {
        if (manager != null && !manager.isCzyZdrowy()) {
            return true;
        }
        for (Pracownik p : pracownicy) {
            if (!p.isCzyZdrowy()) {
                return true;
            }
        }
        return false;
    }
}
