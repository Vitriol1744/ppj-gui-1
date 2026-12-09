package main.ui;

import main.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;

public class EmployeeDepartmentsView extends JPanel
{
    private final JComboBox<DzialPracownikow> dzialCombo = new JComboBox<>();
    private final JComboBox<Pracownik> employeeCombo = new JComboBox<>();
    private final DefaultListModel<DzialPracownikow> departmentsListModel = new DefaultListModel<>();
    private final JList<DzialPracownikow> departmentList = new JList<>(departmentsListModel);
    private final DefaultTableModel employeeTableModel =
            new DefaultTableModel(new String[]{"ID", "Imie", "Nazwisko", "Rola"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
    private final JTable employeeTable = new JTable(employeeTableModel);
    private JPanel rightPanel;

    public EmployeeDepartmentsView()
    {
        super();
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel leftForms = new JPanel(new BorderLayout(8, 8));
        leftForms.setPreferredSize(new Dimension(340, 0));
        leftForms.add(createDepartmentFormPanel(), BorderLayout.NORTH);
        leftForms.add(createDepartmentListPanel(), BorderLayout.CENTER);
        leftForms.add(createEmployeeFormPanel(), BorderLayout.SOUTH);

        rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Podglad Pracownikow"));
        rightPanel.add(new JScrollPane(employeeTable), BorderLayout.CENTER);
        rightPanel.add(createInspectionActionsPanel(), BorderLayout.SOUTH);

        add(leftForms, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private JPanel createDepartmentFormPanel() {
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
    private JPanel createDepartmentListPanel()
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Dzialy"));
        departmentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        departmentList.setCellRenderer(new DefaultListCellRenderer() {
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
        departmentList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                refreshEmployeeTable();
        });

        panel.add(new JScrollPane(departmentList), BorderLayout.CENTER);
        return panel;
    }
    private JPanel createEmployeeFormPanel() {
        //TODO(v1tr10l7): this code gets messy quickly, move out some of the stuff to seperate classes deriving from JPanel, so they handle all the main.ui logic etc
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Nowy main.Pracownik"));

        JTextField nameField = new JTextField();
        JTextField lastnameField = new JTextField();
        JComboBox<String> rolaCombo = new JComboBox<>(new String[]{"main.Trener", "main.Recepcjonista", "main.Manager"});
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
        everyoneButton.addActionListener(e -> departmentList.clearSelection());

        panel.add(everyoneButton);
        panel.add(sortButton);
        panel.add(inDepartmentButton);
        panel.add(employeeCombo);
        panel.add(tasksButton);
        return panel;
    }

    private void createDepartment(JTextField nameField)
    {
        String name = nameField.getText().trim();
        if (name.isEmpty())
        {
            Console.get().warning("createDepartment => name field is empty");
            nameField.requestFocus();
            return;
        }

        try {
            DzialPracownikow department = DzialPracownikow.createDzial(name);

            nameField.setText("");
            refreshDepartments();
            departmentList.setSelectedValue(department, true);

            Console.get().info("Successfully created new department => " + name);
        } catch (NotUniqueNameException e)
        {
            Console.get().error(e.getMessage());
        }

    }
    private void createEmployee(String name, String lastname, String role, String extra, DzialPracownikow dzial)
    {
        if (name.isEmpty())
            Console.get().error("createEmployee => name cannot be empty");
        if (lastname.isEmpty())
            Console.get().error("createEmployee => lastname cannot be empty");

        Console.get().trace("Creating new employee => " + name + " " + lastname);

        Pracownik employee = null;
        try {

            employee = switch (role)
            {
                //TODO(v1tr10l7): Create with actual date
                case "main.Trener" -> new Trener(name, lastname, new Date(), dzial, extra);
                case "main.Manager" -> new Manager(name, lastname, new Date(), dzial, extra, "");
                case "main.Recepcjonista" -> new Recepcjonista(name, lastname, new Date(), dzial, extra, "");

                default -> {
                    throw new IllegalArgumentException("Invalid role selected");
                }
            };
        } catch (Exception e) {
            Console.get().error(e.getMessage());
        }

        if (employee == null)
            throw new NullPointerException("employee is null");
        dzial.addEmployee(employee);
        refreshDepartments();
        departmentList.setSelectedValue(dzial, true);
        Console.get().info("Created new employee => " + name + " " + lastname);
    }

    private void refreshDepartments()
    {
        DzialPracownikow selected = departmentList.getSelectedValue();

        departmentsListModel.clear();
        dzialCombo.removeAllItems();

        DzialPracownikow.getAllDepartments().forEach((name, dept) -> {
            departmentsListModel.addElement(dept);
            dzialCombo.addItem(dept);
        });

        if (selected != null)
            departmentList.setSelectedValue(selected, false);

        if (selected != null)
            departmentList.setSelectedValue(selected, false);
        refreshEmployeeTable();   // NEW
    }
    private void refreshEmployeeTable()
    {
        DzialPracownikow dept = departmentList.getSelectedValue();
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
}
