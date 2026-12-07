import com.sun.tools.javac.Main;

import java.awt.*;
import java.io.*;
import javax.swing.*;

// Main class
class MainWindow extends JFrame
{
    private JTabbedPane tabbedPane;
    private JTextArea logArea;
    private final JComboBox<DzialPracownikow> dzialCombo = new JComboBox<>();
    private final JComboBox<Pracownik> employeeCombo = new JComboBox<>();

    public MainWindow()
    {
        super("System Zarządzania Pracownikami");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);

        // Center the window
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dzialy i Pracownicy", createDzialyPracownicyPanel());
        tabbedPane.addTab("Zespoly", createPlaceholderPanel("Widok zespolow"));
        tabbedPane.addTab("Zadania i Prace", createPlaceholderPanel("Widok zadan i prac"));
        tabbedPane.addTab("Plik / Log", createPlaceholderPanel("Widok zapisanych akcji z pliku"));


        //NOTE(v1tr10l7): Just for debugging
        logArea = new JTextArea(8, 70);
        logArea.setEditable(false);
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Console"));
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        add(tabbedPane, BorderLayout.CENTER);
        add(logPanel, BorderLayout.SOUTH);

        log("Application launched.");
    }

    private JPanel createDzialyPracownicyPanel()
    {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel leftForms = new JPanel(new GridLayout(2, 1, 8, 8));
        leftForms.add(createDzialFormPanel());
        leftForms.add(createPracownikFormPanel());

        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Podglad Pracownikow"));
        rightPanel.add(createInspectionActionsPanel(), BorderLayout.SOUTH);

        root.add(leftForms, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);
        return root;
    }
    private JPanel createDzialFormPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Nowy Dzial"));

        JTextField nameField = new JTextField(14);
        JButton createButton = new JButton("Utworz Dzial");

        panel.add(new JLabel("Nazwa:"));
        panel.add(nameField);
        panel.add(createButton);
        return panel;
    }
    private JPanel createPracownikFormPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Nowy Pracownik"));

        JTextField nameField = new JTextField();
        JTextField lastnameField = new JTextField();
        JComboBox<String> rolaCombo = new JComboBox<>(new String[]{"Trener", "Recepcjonista", "Manager"});
        JTextField extraField = new JTextField();
        JButton createButton = new JButton("Dodaj Pracownika");

        
        //FIXME(v1tr10l7): Doesn't render correctly
        panel.add(new JLabel("Imie:"));
        panel.add(nameField);
        panel.add(new JLabel("Nazwisko:"));
        panel.add(lastnameField);
        panel.add(new JLabel("Rola:"));
        panel.add(rolaCombo);
        panel.add(new JLabel("Specjalizacja / Login:"));
        panel.add(extraField);
        panel.add(new JLabel("Dzial:"));
        panel.add(dzialCombo);
        panel.add(new JLabel(""));
        panel.add(createButton);
        return panel;
    }
    private JPanel createInspectionActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton everyoneButton = new JButton("Wszyscy");
        JButton sortButton = new JButton("Sortuj (compareTo)");
        JButton inDepartmentButton = new JButton("W wybranym dziale");
        JButton tasksButton = new JButton("Zadania pracownika");

        panel.add(everyoneButton);
        panel.add(sortButton);
        panel.add(inDepartmentButton);
        panel.add(employeeCombo);
        panel.add(tasksButton);
        return panel;
    }

    private JPanel createPlaceholderPanel(String title)
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(new JLabel(title), BorderLayout.NORTH);

        return panel;
    }

    private void log(String message)
    {
        // Swing components are not thread safe and must always be updated on the EDT(Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args)
    {
        // Create window on the EDT
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}