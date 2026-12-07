import java.util.HashMap;

public class DzialPracownikow
{
    private String nazwa;
    private static HashMap<String, DzialPracownikow> dzialy;

    //TODO(v1tr10l7): List employees

    private DzialPracownikow(String nazwa)
    {
        this.nazwa = nazwa;
    }
    public static DzialPracownikow createDzial(String nazwa) throws NotUniqueNameException {
        if (dzialy.containsKey(nazwa))
            throw new NotUniqueNameException("Nazwa działu nie jest unikalna!");

        DzialPracownikow object = new DzialPracownikow(nazwa);
        dzialy.put(nazwa, object);
        return object;
    }
}
