package main;

import java.time.LocalDateTime;

public class Zadanie extends Thread
{
    private String nazwa;
    private String opis;
    private TaskState stan;
    private LocalDateTime dataUtworzenia;
    private LocalDateTime dataZakonczenia;
    private int czasWykonania;
    private boolean zatwierdzone;
    private Zespol zespol;

    public Zadanie(String nazwa, String opis, boolean zatwierdzenie)
    {
        this.nazwa = nazwa;
        this.opis = opis;
        this.stan = TaskState.Utworzone;
        this.dataUtworzenia = LocalDateTime.now();
        this.dataZakonczenia = null;
        this.czasWykonania = 0;
        this.zatwierdzone = zatwierdzenie;
    }
    public Zadanie(String nazwa)
    {
        this(nazwa, "", true);
    }

    public void setZespol(Zespol zespol) {
        this.zespol = zespol;
    }

    public Zespol getZespol() {
        return zespol;
    }

    public boolean isZatwierdzone() {
        return zatwierdzone;
    }

    public String getNazwa() {
        return nazwa;
    }

    public TaskState getStan() {
        return stan;
    }

    public LocalDateTime getDataUtworzenia() {
        return dataUtworzenia;
    }

    public LocalDateTime getDataZakonczenia() {
        return dataZakonczenia;
    }

    @Override
    public void run()
    {
        if (!zatwierdzone) {
            System.out.println("main.Zadanie \"" + nazwa + "\" nie jest zatwierdzone - pominięto.");
            return;
        }

        if (zespol != null && zespol.maChoregoPracownika()) {
            System.out.println("Nie można rozpocząć zadania \"" + nazwa + "\" - co najmniej jeden pracownik zespołu jest chory.");
            return;
        }

        this.stan = TaskState.Rozpoczete;
        System.out.println("Rozpoczęto zadanie \"" + nazwa + "\" (czas: " + czasWykonania + "s).");

        for (int sekunda = 1; sekunda <= czasWykonania; sekunda++) {
            try {
                Thread.sleep(1000L);
                System.out.println("[" + nazwa + "] Trwa wykonywanie... " + sekunda + "/" + czasWykonania + "s");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("main.Zadanie \"" + nazwa + "\" zostało przerwane.");
                return;
            }
        }

        this.dataZakonczenia = LocalDateTime.now();
        this.stan = TaskState.Zakonczone;
        System.out.println("Zakończono zadanie \"" + nazwa + "\" o " + dataZakonczenia + ".");
    }
}
