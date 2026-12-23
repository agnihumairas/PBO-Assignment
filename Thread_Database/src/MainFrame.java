import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private final StudentDAO dao = new StudentDAO();

    private final JTextField nimField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField majorField = new JTextField();
    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton refreshButton = new JButton("Refresh");
    private final JLabel statusLabel = new JLabel("Ready");

    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"NIM", "Name", "Major"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable table = new JTable(model);

    private interface DbTask {
        void run() throws SQLException;
    }

    public MainFrame() {
        super("Student Data - Thread and Database");

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("NIM"));
        form.add(nimField);
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Major"));
        form.add(majorField);

        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(statusLabel, BorderLayout.SOUTH);
        setContentPane(content);

        addButton.addActionListener(e -> {
            Student s = readForm();
            if (s != null) execute("Saving...", "Data saved", () -> dao.insert(s));
        });
        updateButton.addActionListener(e -> {
            Student s = readForm();
            if (s != null) execute("Updating...", "Data updated", () -> dao.update(s));
        });
        deleteButton.addActionListener(e -> {
            String nim = nimField.getText().trim();
            if (nim.isEmpty()) {
                statusLabel.setText("Select a student first");
                return;
            }
            execute("Deleting...", "Data deleted", () -> dao.delete(nim));
        });
        refreshButton.addActionListener(e -> execute("Loading...", "Data loaded", () -> { }));

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                nimField.setText((String) model.getValueAt(row, 0));
                nameField.setText((String) model.getValueAt(row, 1));
                majorField.setText((String) model.getValueAt(row, 2));
            }
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 420);
        setLocationRelativeTo(null);

        execute("Loading...", "Data loaded", () -> { });
    }

    private Student readForm() {
        String nim = nimField.getText().trim();
        String name = nameField.getText().trim();
        String major = majorField.getText().trim();
        if (nim.isEmpty() || name.isEmpty() || major.isEmpty()) {
            statusLabel.setText("All fields are required");
            return null;
        }
        return new Student(nim, name, major);
    }

    private void execute(String progress, String success, DbTask task) {
        setButtonsEnabled(false);
        statusLabel.setText(progress);

        new Thread(() -> {
            try {
                Thread.sleep(1000);
                task.run();
                List<Student> students = dao.findAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : students) {
                        model.addRow(new Object[]{s.nim(), s.name(), s.major()});
                    }
                    statusLabel.setText(success);
                    setButtonsEnabled(true);
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Failed");
                    setButtonsEnabled(true);
                    JOptionPane.showMessageDialog(this, ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void setButtonsEnabled(boolean enabled) {
        addButton.setEnabled(enabled);
        updateButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }
}
