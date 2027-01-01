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
import report.FormLaporan;

public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;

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
        setSize(560, 420);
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

        JButton btnStokOpname = new JButton("Stok Opname");
        btnStokOpname.setToolTipText("Lihat stok bahan saat ini dan catat pengecekan stok fisik");
        btnStokOpname.addActionListener(e -> new FormStokOpname(this).setVisible(true));

        if (pengguna.isAdmin()) {
            // Menu khusus ADMIN (pantau riwayat & kelola operasional, tanpa input transaksi kasir)
            JButton btnRiwayatAdmin = new JButton("Riwayat Transaksi Kasir");
            btnRiwayatAdmin.setToolTipText("Pantau daftar transaksi dari kasir beserta rincian pesanan");
            btnRiwayatAdmin.addActionListener(e -> new FormRiwayatPenjualan().setVisible(true));

            JButton btnLaporan = new JButton("Laporan Penjualan");
            btnLaporan.setToolTipText("Rekap penjualan per periode beserta pratinjau dan cetak");
            btnLaporan.addActionListener(e -> new FormLaporan().setVisible(true));

            JButton btnPembelian = new JButton("Pembelian Bahan");
            btnPembelian.setToolTipText("Catat restok bahan baku dari supplier (stok otomatis bertambah)");
            btnPembelian.addActionListener(e -> new FormPembelianBahan(pengguna).setVisible(true));

            JButton btnMasterMenu = new JButton("Master Menu");
            btnMasterMenu.setToolTipText("Kelola daftar menu minuman dan makanan kedai");
            btnMasterMenu.addActionListener(e -> new FormMenu().setVisible(true));

            JButton btnKelolaResep = new JButton("Kelola Resep");
            btnKelolaResep.setToolTipText("Atur takaran bahan baku untuk setiap menu");
            btnKelolaResep.addActionListener(e -> new FormResep().setVisible(true));

            menuPanel.add(btnRiwayatAdmin);
            menuPanel.add(btnLaporan);
            menuPanel.add(btnPembelian);
            menuPanel.add(btnStokOpname);
            menuPanel.add(btnMasterMenu);
            menuPanel.add(btnKelolaResep);
        } else {
            // Menu khusus KASIR (input pesanan, cek riwayat transaksi, dan stok opname shift)
            JButton btnKasir = new JButton("Transaksi Kasir");
            btnKasir.setToolTipText("Input pesanan pelanggan (stok bahan otomatis berkurang sesuai resep)");
            btnKasir.addActionListener(e -> new FormPenjualan(pengguna.getIdPengguna()).setVisible(true));

            JButton btnRiwayatKasir = new JButton("Riwayat Transaksi");
            btnRiwayatKasir.setToolTipText("Cek daftar transaksi dan rincian pesanan untuk pengecekan harian");
            btnRiwayatKasir.addActionListener(e -> new FormRiwayatPenjualan().setVisible(true));

            menuPanel.add(btnKasir);
            menuPanel.add(btnRiwayatKasir);
            menuPanel.add(btnStokOpname);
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