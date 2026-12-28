package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.Pengguna;

public class DashboardFrame extends JFrame {

    private final Pengguna pengguna;

    public DashboardFrame(Pengguna pengguna) {
        if (pengguna == null) {
            throw new IllegalArgumentException("Sesi pengguna tidak valid!");
        }
        this.pengguna = pengguna;
        initComponents();
    }

    private void initComponents() {
        setTitle("Dashboard - Kasir & Stok Kedai Kopi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 380);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Header: Judul & Info Sesi Pengguna
        JPanel headerPanel = new JPanel(new BorderLayout(4, 4));
        JLabel lblJudul = new JLabel("DASHBOARD KEDAI KOPI", JLabel.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel lblUser = new JLabel(
                "Login sebagai: " + pengguna.getNamaLengkap() + " (" + pengguna.getRole() + ")",
                JLabel.CENTER
        );
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 13));

        headerPanel.add(lblJudul, BorderLayout.NORTH);
        headerPanel.add(lblUser, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Panel Menu Utama (Kontrol Akses Role)
        JPanel menuPanel = new JPanel(new GridLayout(0, 2, 12, 12));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        JButton btnKasir = new JButton("Transaksi Kasir");
        btnKasir.addActionListener(e -> tampilkanInfoMenu("Transaksi Kasir"));

        JButton btnStokOpname = new JButton("Stok Opname");
        btnStokOpname.addActionListener(e -> new FormStokOpname(this).setVisible(true));

        JButton btnPembelian = new JButton("Pembelian Bahan");
        btnPembelian.addActionListener(e -> tampilkanInfoMenu("Pembelian Bahan"));

        JButton btnMasterMenu = new JButton("Master Menu");
        btnMasterMenu.addActionListener(e -> new FormMenu().setVisible(true));

        JButton btnKelolaResep = new JButton("Kelola Resep");
        btnKelolaResep.addActionListener(e -> new FormResep().setVisible(true));

        // Menu yang bisa diakses semua role (ADMIN & KASIR)
        menuPanel.add(btnKasir);
        menuPanel.add(btnStokOpname);

        // Menu khusus ADMIN
        if (pengguna.isAdmin()) {
            menuPanel.add(btnPembelian);
            menuPanel.add(btnMasterMenu);
            menuPanel.add(btnKelolaResep);
        }

        mainPanel.add(menuPanel, BorderLayout.CENTER);

        // Footer: Tombol Logout
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> prosesLogout());

        JPanel footerPanel = new JPanel();
        footerPanel.add(btnLogout);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void tampilkanInfoMenu(String namaMenu) {
        JOptionPane.showMessageDialog(
                this,
                "Fitur " + namaMenu + " akan dihubungkan pada tahap integrasi berikutnya.",
                namaMenu,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void prosesLogout() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar dari sesi " + pengguna.getUsername() + "?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            FormLogin.clearSession();
            dispose();
            new FormLogin().setVisible(true);
        }
    }
}