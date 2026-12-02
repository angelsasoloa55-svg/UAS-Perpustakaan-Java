package view;

import dao.PerpustakaanDAO;
import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final JTextField txtUser = new JTextField("admin", 18);
    private final JPasswordField txtPass = new JPasswordField("admin123", 18);
    private final PerpustakaanDAO dao = new PerpustakaanDAO();

    public LoginFrame() {
        setTitle("Login Perpustakaan - 25210031 Angelica Sasoloa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 260);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel lblJudul = new JLabel("SISTEM PERPUSTAKAAN KAMPUS", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(lblJudul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        form.add(new JLabel("Username:"));
        form.add(txtUser);
        form.add(new JLabel("Password:"));
        form.add(txtPass);

        JButton btnLogin = new JButton("Login");
        JButton btnBatal = new JButton("Keluar");
        form.add(btnLogin);
        form.add(btnBatal);
        add(form, BorderLayout.CENTER);

        JLabel lblFooter = new JLabel("25210031 - Angelica Sasoloa (SHA-256 Auth)", SwingConstants.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblFooter.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(lblFooter, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> prosesLogin());
        btnBatal.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin);
    }

    private void prosesLogin() {
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword()).trim();
        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password wajib diisi!", "Validasi P-01", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (dao.login(u, p)) {
                dispose();
                new MainFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
