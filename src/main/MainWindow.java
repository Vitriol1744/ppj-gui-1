package main;

import main.ui.Console;
import main.ui.EmployeeDepartmentsView;

import java.awt.*;
import java.util.Date;
import java.util.Locale;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

// Main class
public class MainWindow extends JFrame
{

    public enum LogLevel
    {
        TRACE,
        INFO,
        WARNING,
        ERROR,
    };

    public MainWindow() throws Exception {
        super("System Zarządzania Pracownikami");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);

        // Center the window
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("File");
        //TODO(v1tr10l7): Action Listeners
        menu.add(new JMenuItem("Save"));
        menu.add(new JMenuItem("Load"));
        menu.add(new JMenuItem("Exit"));
        menuBar.add(menu);

        super.setJMenuBar(menuBar);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dzialy i Pracownicy", new EmployeeDepartmentsView());
        tabbedPane.addTab("Zespoly", createPlaceholderPanel("Widok zespolow"));
        tabbedPane.addTab("Zadania i Prace", createPlaceholderPanel("Widok zadan i prac"));
        tabbedPane.addTab("Plik / Log", createPlaceholderPanel("Widok zapisanych akcji z pliku"));


        //NOTE(v1tr10l7): Just for debugging

        add(tabbedPane, BorderLayout.CENTER);

        Console console = new Console();
        add(console, BorderLayout.SOUTH);
        console.trace("Logging available");

        console.info("Application launched.");
    }

    private JPanel createPlaceholderPanel(String title)
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(new JLabel(title), BorderLayout.NORTH);

        return panel;
    }

    static void main(String[] args)
    {
        // Create window on the EDT
        SwingUtilities.invokeLater(() -> {
            MainWindow window = null;

            //FIXME(v1tr10l: Handle this exception in some more sane place
            try {
                window = new MainWindow();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            window.setVisible(true);
        });
    }
}