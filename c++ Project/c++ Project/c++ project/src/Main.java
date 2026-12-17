import java.sql.*;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::login);
    }

    static void login() {
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] form = {"Username", user, "Password", pass};
        while (JOptionPane.showConfirmDialog(null, form, "Admin Login",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            // test credentials; real use se pehle badlo
            if (user.getText().equals("admin") && new String(pass.getPassword()).equals("admin123")) {
                dashboard();
                return;
            }
            JOptionPane.showMessageDialog(null, "Galat username ya password");
        }
    }

    static void dashboard() {
        CrudPanel[] panels = {
            new CrudPanel("student", "name", "email", "phone", "course", "address"),
            new RoomPanel(),
            new AllocationPanel(),
            new CrudPanel("fee", "student_id", "amount", "payment_date", "status")
        };
        String[] names = {"Student Management", "Room Management", "Room Allocation", "Fee Management"};
        JTabbedPane tabs = new JTabbedPane();
        for (int i = 0; i < panels.length; i++) tabs.add(names[i], panels[i]);
        tabs.addChangeListener(e -> panels[tabs.getSelectedIndex()].load());
        JFrame f = new JFrame("Hostel Management System");
        f.add(tabs);
        f.setSize(900, 600);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
        panels[0].load();
    }
}

class RoomPanel extends CrudPanel {
    RoomPanel() { super("room", "room_number", "capacity", "rent"); }

    void add(Connection c) throws Exception {
        Object[] v = values();
        DB.run(c, "INSERT INTO room(room_number,capacity,rent,available_beds) VALUES(?,?,?,?)",
                v[0], v[1], v[2], v[1]);
    }

    void update(Connection c, Object id) throws Exception {
        Object[] v = values();
        DB.run(c, "UPDATE room SET room_number=?,capacity=?,rent=?,available_beds=?-"
                + "(SELECT COUNT(*) FROM allocation a WHERE a.room_id=room.room_id) WHERE room_id=?",
                v[0], v[1], v[2], v[1], id);
    }
}

class AllocationPanel extends CrudPanel {
    AllocationPanel() { super("allocation", "student_id", "room_id", "allocation_date"); }

    void take(Connection c, Object room) throws SQLException {
        if (DB.run(c, "UPDATE room SET available_beds=available_beds-1 WHERE room_id=? AND available_beds>0", room) == 0)
            throw new SQLException("Room full hai ya exist nahi karta");
    }

    void release(Connection c, Object id) throws SQLException {
        int room = DB.number(c, "SELECT room_id FROM allocation WHERE allocation_id=?", id);
        DB.run(c, "UPDATE room SET available_beds=available_beds+1 WHERE room_id=?", room);
    }

    void checkStudent(Connection c, Object student, Object id) throws SQLException {
        if (DB.number(c, "SELECT COUNT(*) FROM allocation WHERE student_id=? AND allocation_id<>" + id, student) > 0)
            throw new SQLException("Is student ko room mil chuka hai; us row ko Update karo");
    }

    void add(Connection c) throws Exception {
        Object[] v = values();
        checkStudent(c, v[0], 0);
        take(c, v[1]);
        super.add(c);
    }

    void update(Connection c, Object id) throws Exception {
        Object[] v = values();
        checkStudent(c, v[0], id);
        release(c, id);
        take(c, v[1]);
        super.update(c, id);
    }

    void delete(Connection c, Object id) throws Exception {
        release(c, id);
        super.delete(c, id);
    }
}
