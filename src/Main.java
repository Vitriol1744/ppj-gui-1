import com.sun.tools.javac.Main;

import java.awt.*;
import java.io.*;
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
class MainWindow extends JFrame
{
    private JMenuBar menuBar;
    private JMenu menu;
    private JTabbedPane tabbedPane;
    private JTextPane logPane;
    private final JComboBox<DzialPracownikow> dzialCombo = new JComboBox<>();
    private final JComboBox<Pracownik> employeeCombo = new JComboBox<>();
    private final DefaultListModel<DzialPracownikow> dzialListModel = new DefaultListModel<>();
    private final JList<DzialPracownikow> dzialList = new JList<>(dzialListModel);
    private final DefaultTableModel employeeTableModel =
            new DefaultTableModel(new String[]{"ID", "Imie", "Nazwisko", "Rola"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
    private final JTable employeeTable = new JTable(employeeTableModel);
    private JPanel rightPanel;   // a field, so the title can change later

    enum LogLevel
    {
        TRACE,
        INFO,
        WARNING,
        ERROR,
    };

    public MainWindow() throws NotUniqueNameException {
        super("System Zarządzania Pracownikami");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);

        // Center the window
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Menu bar
        menuBar = new JMenuBar();
        menu = new JMenu("File");
        //TODO(v1tr10l7): Action Listeners
        menu.add(new JMenuItem("Save"));
        menu.add(new JMenuItem("Load"));
        menu.add(new JMenuItem("Exit"));
        menuBar.add(menu);

        super.setJMenuBar(menuBar);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dzialy i Pracownicy", createDzialyPracownicyPanel());
        tabbedPane.addTab("Zespoly", createPlaceholderPanel("Widok zespolow"));
        tabbedPane.addTab("Zadania i Prace", createPlaceholderPanel("Widok zadan i prac"));
        tabbedPane.addTab("Plik / Log", createPlaceholderPanel("Widok zapisanych akcji z pliku"));


        //NOTE(v1tr10l7): Just for debugging
        logPane = new JTextPane();
        logPane.setEditable(false);
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Console"));
        logPanel.setPreferredSize(new Dimension(700, 140));
        logPanel.add(new JScrollPane(logPane), BorderLayout.CENTER);

        add(tabbedPane, BorderLayout.CENTER);
        add(logPanel, BorderLayout.SOUTH);
        trace("Logging available");

        info("Application launched.");
    }

    private JPanel createDzialyPracownicyPanel()
    {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel leftForms = new JPanel(new BorderLayout(8, 8));
        leftForms.setPreferredSize(new Dimension(340, 0));
        leftForms.add(createDzialFormPanel(), BorderLayout.NORTH);
        leftForms.add(createDzialListPanel(), BorderLayout.CENTER);
        leftForms.add(createPracownikFormPanel(), BorderLayout.SOUTH);

        rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Podglad Pracownikow"));
        rightPanel.add(new JScrollPane(employeeTable), BorderLayout.CENTER);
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
        createButton.addActionListener(e -> createDepartment(nameField));
        nameField.addActionListener(e -> createDepartment(nameField));

        panel.add(new JLabel("Nazwa:"));
        panel.add(nameField);
        panel.add(createButton);
        return panel;
    }
    private JPanel createDzialListPanel()
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Dzialy"));
        dzialList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        dzialList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                DzialPracownikow d = (DzialPracownikow) value;
                setText(d.getName() + " (" + d.getEmployees().size() + ")");
                setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
                return this;
            }
        });
        dzialList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                refreshEmployeeTable();
        });

        panel.add(new JScrollPane(dzialList), BorderLayout.CENTER);
        return panel;
    }
    private JPanel createPracownikFormPanel() {
        //TODO(v1tr10l7): this code gets messy quickly, move out some of the stuff to seperate classes deriving from JPanel, so they handle all the ui logic etc
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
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

        createButton.addActionListener(e -> createEmployee(nameField.getText().trim(), lastnameField.getText().trim(), (String) rolaCombo.getSelectedItem(), extraField.getText().trim(), (DzialPracownikow) dzialCombo.getSelectedItem()));
        return panel;
    }
    private JPanel createInspectionActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton everyoneButton = new JButton("Wszyscy");
        JButton sortButton = new JButton("Sortuj (compareTo)");
        JButton inDepartmentButton = new JButton("W wybranym dziale");
        JButton tasksButton = new JButton("Zadania pracownika");
        everyoneButton.addActionListener(e -> dzialList.clearSelection());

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

    private void createDepartment(JTextField nameField)
    {
        String name = nameField.getText().trim();
        if (name.isEmpty())
        {
            warning("createDepartment => name field is empty");
            nameField.requestFocus();
            return;
        }

        try {
            DzialPracownikow department = DzialPracownikow.createDzial(name);

            nameField.setText("");
            refreshDepartments();
            dzialList.setSelectedValue(department, true);

            info("Successfully created new department => " + name);
        } catch (NotUniqueNameException e)
        {
            error(e.getMessage());
        }

    }
    private void createEmployee(String name, String lastname, String role, String extra, DzialPracownikow dzial)
    {
        if (name.isEmpty())
            error("createEmployee => name cannot be empty");
        if (lastname.isEmpty())
            error("createEmployee => lastname cannot be empty");

        trace("Creating new employee => " + name + " " + lastname);

        Pracownik employee = null;
        try {

            employee = switch (role)
            {
                //TODO(v1tr10l7): Create with actual date
                case "Trener" -> new Trener(name, lastname, new Date(), dzial, extra);
                case "Manager" -> new Manager(name, lastname, new Date(), dzial, extra, "");
                case "Recepcjonista" -> new Recepcjonista(name, lastname, new Date(), dzial, extra, "");

                default -> {
                    throw new IllegalArgumentException("Invalid role selected");
                }
            };
        } catch (Exception e) {
            error(e.getMessage());
        }

        if (employee == null)
            throw new NullPointerException("employee is null");
        dzial.addEmployee(employee);
        refreshDepartments();
        dzialList.setSelectedValue(dzial, true);
        info("Created new employee => " + name + " " + lastname);
    }

    private void refreshDepartments()
    {
        DzialPracownikow selected = dzialList.getSelectedValue();

        dzialListModel.clear();
        dzialCombo.removeAllItems();

        DzialPracownikow.getAllDepartments().forEach((name, dept) -> {
            dzialListModel.addElement(dept);
            dzialCombo.addItem(dept);
        });

        if (selected != null)
            dzialList.setSelectedValue(selected, false);

        if (selected != null)
            dzialList.setSelectedValue(selected, false);
        refreshEmployeeTable();   // NEW
    }
    private void refreshEmployeeTable()
    {
        DzialPracownikow dept = dzialList.getSelectedValue();
        employeeTableModel.setRowCount(0);

        if (dept == null) {
            rightPanel.setBorder(BorderFactory.createTitledBorder("Wybierz dzial"));
            return;
        }

        for (Pracownik p : dept.getEmployees()) {
            employeeTableModel.addRow(new Object[]{
                    p.getID(),
                    p.getName(),
                    p.getLastname(),
                    p.getClass().getSimpleName()
            });
        }
        rightPanel.setBorder(BorderFactory.createTitledBorder(
                "Pracownicy dzialu: " + dept.getName() + " (" + dept.getEmployees().size() + ")"));
    }

    //TODO(v1tr10l7): Move logging to seperate singleton class
    private void log(String message, Color fg, Color bg)
    {
        // Swing components are not thread safe and must always be updated on the EDT(Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            StyledDocument doc = logPane.getStyledDocument();
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            if (fg != null)
                StyleConstants.setForeground(attrs, fg);
            if (bg != null)
                StyleConstants.setBackground(attrs, bg);

            try {
                doc.insertString(doc.getLength(), message + "\n", attrs);
                logPane.setCaretPosition(doc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }
    private void log(String message, LogLevel level)
    {
        //TODO(v1tr10l7): Logging to file or stdio before pane is ready?
        if (level == null)
        {
            log(message, null, null);
            return;
        }

        Color levelFg;
        Color levelBg = null;
        switch (level)
        {
            case TRACE -> levelFg = Color.GREEN;
            case INFO -> levelFg = Color.CYAN;
            case WARNING -> levelFg = Color.ORANGE;
            case ERROR -> levelFg = Color.RED;
            default -> levelFg = null;
        }

        // helper lambda function to convert LogLevel enum to PascalCase string
        Function<LogLevel, String> toPascalCase = lvl -> {

            String lower = lvl.name().toLowerCase(Locale.ROOT);
            return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
        };

        String formattedLevel = "[" + toPascalCase.apply(level) + "]";
        SwingUtilities.invokeLater(() -> {
            StyledDocument doc = logPane.getStyledDocument();
            SimpleAttributeSet levelAttrs = new SimpleAttributeSet();
            if (levelFg != null)
                StyleConstants.setForeground(levelAttrs, levelFg);

            SimpleAttributeSet messageAttrs = new SimpleAttributeSet();
            StyleConstants.setForeground(messageAttrs, logPane.getForeground());

            try
            {
                doc.insertString(doc.getLength(), formattedLevel, levelAttrs);
                doc.insertString(doc.getLength(), ": " + message + "\n", messageAttrs);
                logPane.setCaretPosition(doc.getLength());
            }
            catch (BadLocationException e)
            {
                e.printStackTrace();
            }
        });
    }
    private void trace(String message)
    {
        log(message, LogLevel.TRACE);
    }
    private void info(String message)
    {
        log(message, LogLevel.INFO);
    }
    private void warning(String message)
    {
        log(message, LogLevel.WARNING);
    }
    private void error(String message)
    {
        log(message, LogLevel.ERROR);
    }

    public static void main(String[] args)
    {
        // Create window on the EDT
        SwingUtilities.invokeLater(() -> {
            MainWindow window = null;

            //FIXME(v1tr10l: Handle this exception in some more sane place
            try {
                window = new MainWindow();
            } catch (NotUniqueNameException e) {
                throw new RuntimeException(e);
            }
            window.setVisible(true);
        });
    }
}