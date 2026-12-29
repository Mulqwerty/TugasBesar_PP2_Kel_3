package view;

import dao.PenggunaDAO;
import dao.PenggunaDAOImpl;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import model.Pengguna;

public class FormLogin extends JFrame {

    private static Pengguna currentUser;

    private final PenggunaDAO penggunaDAO;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnMasuk;

    public FormLogin() {
        this.penggunaDAO = new PenggunaDAOImpl();
        initComponents();
    }

    public static Pengguna getCurrentUser() {
        return currentUser;
    }

    public static void clearSession() {
        currentUser = null;
    }

    private void initComponents() {
        setTitle("Login - Kasir & Stok Kedai Kopi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 250);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel lblJudul = new JLabel("LOGIN KEDAI KOPI", JLabel.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        mainPanel.add(lblJudul, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Username"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        txtUsername = new JTextField(18);
        formPanel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Password"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        txtPassword = new JPasswordField(18);
        formPanel.add(txtPassword, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        btnMasuk = new JButton("Masuk");
        btnMasuk.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnMasuk);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnMasuk);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username dan password wajib diisi!",
                    "Validasi Login",
                    JOptionPane.WARNING_MESSAGE
            );
            if (username.isEmpty()) {
                txtUsername.requestFocus();
            } else {
                txtPassword.requestFocus();
            }
            return;
        }

        try {
            Pengguna pengguna = penggunaDAO.login(username, password);
            if (pengguna != null) {
                currentUser = pengguna;
                JOptionPane.showMessageDialog(
                        this,
                        "Login berhasil! Selamat datang, " + pengguna.getNamaLengkap()
                                + " (" + pengguna.getRole() + ")",
                        "Login Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                );
                new DashboardFrame(pengguna).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Username atau password salah, atau akun tidak aktif.",
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
                txtPassword.setText("");
                txtPassword.requestFocus();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Terjadi kesalahan koneksi database:\n" + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}