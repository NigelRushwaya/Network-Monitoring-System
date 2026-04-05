import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Login extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;

    public Login() {

        setTitle("Login");
        setSize(400,300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(null);

        JLabel title = new JLabel("Network Login");
        title.setBounds(130,20,200,30);
        panel.add(title);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50,80,100,25);
        panel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(150,80,150,25);
        panel.add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50,120,100,25);
        panel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(150,120,150,25);
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(150,170,100,30);
        panel.add(loginButton);

        add(panel);

        loginButton.addActionListener(e -> login());
    }

    private void login() {

        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {

            Connection conn =
                    DriverManager.getConnection("jdbc:sqlite:users.db");

            String sql =
                    "SELECT * FROM users WHERE username=? AND password=?";

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setString(1,username);
            ps.setString(2,password);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {

                String role = rs.getString("role");

                ChartDashboard dashboard = new ChartDashboard();

                if(role.equals("user")) {

                    dashboard.addServerButton.setEnabled(false);
                    dashboard.removeServerButton.setEnabled(false);
                }

                dashboard.setVisible(true);

                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid Login"
                );
            }

            conn.close();

        } catch(Exception e) {

            e.printStackTrace();
        }
    }
}