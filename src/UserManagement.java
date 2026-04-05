import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class UserManagement extends JFrame {

    JTable table;
    DefaultTableModel model;

    public UserManagement() {

        setTitle("User Management");
        setSize(500,400);
        setLocationRelativeTo(null);

        model = new DefaultTableModel(
                new String[]{"Username","Role"},0);

        table = new JTable(model);

        JScrollPane scrollPane =
                new JScrollPane(table);

        JButton addButton = new JButton("Add User");
        JButton deleteButton = new JButton("Delete User");

        JPanel panel = new JPanel();
        panel.add(addButton);
        panel.add(deleteButton);

        add(scrollPane,BorderLayout.CENTER);
        add(panel,BorderLayout.SOUTH);

        addButton.addActionListener(e -> addUser());
        deleteButton.addActionListener(e -> deleteUser());

        loadUsers();
    }

    private void loadUsers() {

        model.setRowCount(0);

        try {

            Connection conn =
                    DriverManager.getConnection(
                            "jdbc:sqlite:users.db");

            Statement stmt =
                    conn.createStatement();

            ResultSet rs =
                    stmt.executeQuery("SELECT * FROM users");

            while(rs.next()) {

                model.addRow(new Object[]{
                        rs.getString("username"),
                        rs.getString("role")
                });
            }

            conn.close();

        } catch(Exception e) {

            e.printStackTrace();
        }
    }

    private void addUser() {

        JTextField user =
                new JTextField();

        JTextField pass =
                new JTextField();

        String[] roles = {"admin","user"};

        JComboBox role =
                new JComboBox(roles);

        Object[] fields = {

                "Username",user,
                "Password",pass,
                "Role",role
        };

        int option =
                JOptionPane.showConfirmDialog(
                        this,
                        fields,
                        "Add User",
                        JOptionPane.OK_CANCEL_OPTION);

        if(option == JOptionPane.OK_OPTION) {

            try {

                Connection conn =
                        DriverManager.getConnection(
                                "jdbc:sqlite:users.db");

                String sql =
                        "INSERT INTO users VALUES(?,?,?)";

                PreparedStatement ps =
                        conn.prepareStatement(sql);

                ps.setString(1,user.getText());
                ps.setString(2,pass.getText());
                ps.setString(3,role.getSelectedItem().toString());

                ps.executeUpdate();

                conn.close();

                loadUsers();

            } catch(Exception e) {

                e.printStackTrace();
            }
        }
    }

    private void deleteUser() {

        int row = table.getSelectedRow();

        if(row == -1) return;

        String username =
                model.getValueAt(row,0).toString();

        try {

            Connection conn =
                    DriverManager.getConnection(
                            "jdbc:sqlite:users.db");

            String sql =
                    "DELETE FROM users WHERE username=?";

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setString(1,username);

            ps.executeUpdate();

            conn.close();

            loadUsers();

        } catch(Exception e) {

            e.printStackTrace();
        }
    }
}