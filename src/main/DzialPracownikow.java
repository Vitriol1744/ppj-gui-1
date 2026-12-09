package main;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DzialPracownikow
{
    //FIXME(v1tr10l7): Where do you initialize static member fields in java???
    private static HashMap<String, DzialPracownikow>  dzialy = new HashMap<String, DzialPracownikow>();
    private String nazwa;
    private List pracownicy;

    //TODO(v1tr10l7): List employees

    private DzialPracownikow(String nazwa)
    {
        this.nazwa = nazwa;
        pracownicy = new ArrayList<Pracownik>();
    }

    public static HashMap<String, DzialPracownikow> getAllDepartments()
    {
        return dzialy;
    }
    public static DzialPracownikow createDzial(String nazwa) throws NotUniqueNameException {
        if (dzialy.containsKey(nazwa))
            throw new NotUniqueNameException("Nazwa działu nie jest unikalna!");

        DzialPracownikow object = new DzialPracownikow(nazwa);
        dzialy.put(nazwa, object);
        return object;
    }

    public String getName() {
        return nazwa;
    }

    public List<Pracownik> getEmployees()
    {
        return pracownicy;
    }
    public boolean addEmployee(Pracownik employee){
        if (pracownicy.contains(employee)) return false;

        pracownicy.add(employee);
        return true;
    }
}
