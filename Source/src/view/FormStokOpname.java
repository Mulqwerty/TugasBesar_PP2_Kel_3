
package view;

import dao.BahanDAO;
import dao.BahanDAOImpl;
import dao.StokOpnameDAO;
import dao.StokOpnameDAOImpl;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Bahan;
import model.Pengguna;
import model.StokOpname;
import java.time.LocalDateTime;

public class FormStokOpname extends JFrame {

    private final BahanDAO bahanDAO = new BahanDAOImpl();
    private final StokOpnameDAO opnameDAO = new StokOpnameDAOImpl();

    private final JComboBox<Bahan> cmbBahan = new JComboBox<>();
    private final JTextField txtStokSistem = new JTextField();
    private final JTextField txtStokFisik = new JTextField();
    private final JTextField txtSelisih = new JTextField();
    private final JTextField txtKeterangan = new JTextField();

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"ID", "Bahan", "Stok Sistem", "Stok Fisik",
                     "Selisih", "Keterangan"}, 0
    );

    private final JTable tabel = new JTable(tableModel);

    public FormStokOpname() {
        setTitle("Form Stok Opname");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtStokSistem.setEditable(false);
        txtSelisih.setEditable(false);

        JPanel panelInput = new JPanel(new GridLayout(6, 2, 8, 8));
        panelInput.add(new JLabel("Pilih Bahan"));
        panelInput.add(cmbBahan);
        panelInput.add(new JLabel("Stok Sistem"));
        panelInput.add(txtStokSistem);
        panelInput.add(new JLabel("Stok Fisik"));
        panelInput.add(txtStokFisik);
        panelInput.add(new JLabel("Selisih"));
        panelInput.add(txtSelisih);
        panelInput.add(new JLabel("Keterangan"));
        panelInput.add(txtKeterangan);

        JButton btnHitung = new JButton("Hitung Selisih");
        JButton btnSimpan = new JButton("Simpan Opname");
        JButton btnRefresh = new JButton("Refresh");

        JPanel panelTombol = new JPanel();
        panelTombol.add(btnHitung);
        panelTombol.add(btnSimpan);
        panelTombol.add(btnRefresh);

        JPanel panelAtas = new JPanel(new BorderLayout(8, 8));
        panelAtas.add(panelInput, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        add(panelAtas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        cmbBahan.addActionListener(e -> tampilkanStokSistem());
        btnHitung.addActionListener(e -> hitungSelisih());
        btnSimpan.addActionListener(e -> simpanOpname());
        btnRefresh.addActionListener(e -> muatBahan());

        muatBahan();
    }

    private void muatBahan() {
        try {
            cmbBahan.removeAllItems();

            List<Bahan> daftarBahan = bahanDAO.findAll();
            for (Bahan bahan : daftarBahan) {
                cmbBahan.addItem(bahan);
            }

            tampilkanStokSistem();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal mengambil data bahan: " + e.getMessage());
        }
    }

    private void tampilkanStokSistem() {
        Bahan bahan = (Bahan) cmbBahan.getSelectedItem();

        if (bahan != null) {
            txtStokSistem.setText(bahan.getStok().toPlainString());
        } else {
            txtStokSistem.setText("");
        }

        txtStokFisik.setText("");
        txtSelisih.setText("");
    }

    private void hitungSelisih() {
        try {
            BigDecimal fisik = new BigDecimal(txtStokFisik.getText().trim());
            BigDecimal sistem = new BigDecimal(txtStokSistem.getText().trim());

            if (fisik.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                    "Stok fisik tidak boleh negatif!");
            }

            txtSelisih.setText(fisik.subtract(sistem).toPlainString());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Masukkan stok fisik berupa angka yang valid.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void simpanOpname() {
        Bahan bahan = (Bahan) cmbBahan.getSelectedItem();

        if (bahan == null) {
            JOptionPane.showMessageDialog(this, "Pilih bahan terlebih dahulu.");
            return;
        }

        try {
            BigDecimal stokFisik =
                new BigDecimal(txtStokFisik.getText().trim());

            StokOpname opname = new StokOpname();
            opname.setIdBahan(bahan.getIdBahan());
            opname.setTanggal(LocalDateTime.now());
            opname.setStokFisik(stokFisik);
            opname.setKeterangan(txtKeterangan.getText().trim());

            // ID pengguna sementara perlu disesuaikan
            // dengan pengguna yang sedang login.
            Pengguna pengguna = FormLogin.getCurrentUser();

        if (pengguna == null) {
            JOptionPane.showMessageDialog(this,
                "Sesi pengguna tidak ditemukan. Silakan login kembali.");
            return;
        }

        opname.setIdPengguna(pengguna.getIdPengguna());

            opnameDAO.simpan(opname);

            JOptionPane.showMessageDialog(this,
                "Data stok opname berhasil disimpan.");

            tampilkanRiwayat();
            muatBahan();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Stok fisik harus berupa angka.");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal menyimpan opname: " + e.getMessage());
        }
    }

    private void tampilkanRiwayat() {
        try {
            tableModel.setRowCount(0);

            for (StokOpname o : opnameDAO.findAll()) {
                tableModel.addRow(new Object[]{
                    o.getIdOpname(),
                    o.getIdBahan(),
                    o.getStokSistem(),
                    o.getStokFisik(),
                    o.getSelisih(),
                    o.getKeterangan()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal memuat riwayat: " + e.getMessage());
        }
    }
}

