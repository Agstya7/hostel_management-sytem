import java.awt.*;
import java.sql.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CrudPanel extends JPanel {
    final String table, idCol;
    final String[] cols;
    final JTextField[] fields;
    final DefaultTableModel model = new DefaultTableModel() {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    final JTable view = new JTable(model);

    CrudPanel(String table, String... cols) {
        super(new BorderLayout(8, 8));
        this.table = table;
        this.idCol = table + "_id";
        this.cols = cols;
        fields = new JTextField[cols.length];
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        for (int i = 0; i < cols.length; i++) {
            String hint = cols[i].endsWith("_date") ? " (YYYY-MM-DD)" : "";
            form.add(new JLabel(cols[i] + hint));
            form.add(fields[i] = new JTextField());
        }
        JPanel buttons = new JPanel();
        button(buttons, "Add", () -> tx(this::add));
        button(buttons, "Update", () -> tx(c -> update(c, selectedId())));
        button(buttons, "Delete", () -> {
            if (JOptionPane.showConfirmDialog(this, "Delete selected record?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == 0) tx(c -> delete(c, selectedId()));
        });
        button(buttons, "Refresh / Clear", this::load);
        JPanel top = new JPanel(new BorderLayout());
        top.add(form);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(view));
        view.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        view.getSelectionModel().addListSelectionListener(e -> {
            int r = view.getSelectedRow();
            if (r < 0) return;
            for (int i = 0; i < cols.length; i++)
                fields[i].setText(String.valueOf(model.getValueAt(r, model.findColumn(cols[i]))));
        });
    }

    void button(JPanel p, String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        p.add(b);
    }

    interface Work { void apply(Connection c) throws Exception; }

    // transaction: error aaye to kuch bhi save nahi hota (connection band = rollback)
    void tx(Work w) {
        try (Connection c = DB.open()) {
            c.setAutoCommit(false);
            w.apply(c);
            c.commit();
            load();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    Object selectedId() {
        int r = view.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Pehle table se ek row select karo");
        return model.getValueAt(r, 0);
    }

    Object[] values() {
        Object[] v = new Object[cols.length];
        for (int i = 0; i < cols.length; i++) {
            v[i] = fields[i].getText().trim();
            if (v[i].equals("")) throw new IllegalStateException(cols[i] + " khali hai");
        }
        return v;
    }

    void add(Connection c) throws Exception {
        String marks = "?" + ",?".repeat(cols.length - 1);
        DB.run(c, "INSERT INTO " + table + "(" + String.join(",", cols) + ") VALUES(" + marks + ")", values());
    }

    void update(Connection c, Object id) throws Exception {
        Object[] v = java.util.Arrays.copyOf(values(), cols.length + 1);
        v[cols.length] = id;
        DB.run(c, "UPDATE " + table + " SET " + String.join("=?,", cols) + "=? WHERE " + idCol + "=?", v);
    }

    void delete(Connection c, Object id) throws Exception {
        DB.run(c, "DELETE FROM " + table + " WHERE " + idCol + "=?", id);
    }

    void load() {
        try (Connection c = DB.open(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM " + table)) {
            ResultSetMetaData m = r.getMetaData();
            Vector<String> head = new Vector<>();
            for (int i = 1; i <= m.getColumnCount(); i++) head.add(m.getColumnName(i));
            Vector<Vector<Object>> rows = new Vector<>();
            while (r.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= head.size(); i++) row.add(r.getObject(i));
                rows.add(row);
            }
            model.setDataVector(rows, head);
            for (JTextField f : fields) f.setText("");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }
}
