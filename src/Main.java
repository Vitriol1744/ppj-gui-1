import com.sun.tools.javac.Main;

import java.awt.*;
import java.io.*;
import javax.swing.*;

// Main class
class MainWindow extends JFrame
{
    private JTabbedPane tabbedPane;
    private JTextArea logArea;

    public MainWindow()
    {
        super("System Zarządzania Pracownikami");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);

        // Center the window
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        tabbedPane = new JTabbedPane();
        tabbedPane.add("Dzialy i Pracownicy", createPlaceholderPanel("Widok dzialow i pracownikow"));
        tabbedPane.addTab("Dzialy i Pracownicy", createPlaceholderPanel("Widok dzialow i pracownikow"));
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