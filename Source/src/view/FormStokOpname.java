
package view;

import util.FormatUtil;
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

public class FormStokOpname extends JDialog {

    private final BahanDAO bahanDAO = new BahanDAOImpl();
    private final StokOpnameDAO opnameDAO = new StokOpnameDAOImpl();

    private final JComboBox<Bahan> cmbBahan = new JComboBox<>();
    private final JTextField txtStokSistem = new JTextField();
    private final JTextField txtStokFisik = new JTextField();
    private final JTextField txtSelisih = new JTextField();
    private final JTextField txtKeterangan = new JTextField();

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"Tanggal", "Bahan", "Stok Sistem", "Stok Fisik",
                     "Selisih", "Keterangan"}, 0
    );

    private final JTable tabel = new JTable(tableModel);

    public FormStokOpname(JFrame owner) {
        super(owner, true);
        tabel.setDefaultEditor(Object.class, null);
        setTitle("Form Stok Opname");
        setSize(800, 500);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtStokSistem.setEditable(false);
        txtSelisih.setEditable(false);

        JPanel panelInput = new JPanel(new GridLayout(5, 2, 8, 8));
        panelInput.add(new JLabel("Pilih Bahan"));
        panelInput.add(cmbBahan);
        panelInput.add(new JLabel("Stok Sistem"));
        panelInput.add(txtStokSistem);
        panelInput.add(new JLabel("Stok Fisik"));
        panelInput.add(txtStokFisik);
        panelInput.add(new JLabel("Selisih"));
        panelInput.add(txtSelisih);
        panelInput.add(new JLabel("Keterangan (wajib jika ada selisih)"));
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
        btnHitung.addActionListener(e -> {
            try {
                hitungSelisih();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        btnSimpan.addActionListener(e -> simpanOpname());
        btnRefresh.addActionListener(e -> muatBahan());

        txtStokFisik.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { perbaruiSelisih(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { perbaruiSelisih(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { perbaruiSelisih(); }
        });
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
            tampilkanRiwayat();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal mengambil data bahan: " + e.getMessage());
        }
    }

    private void tampilkanStokSistem() {
        Bahan bahan = (Bahan) cmbBahan.getSelectedItem();

        if (bahan != null) {
            txtStokSistem.setText(FormatUtil.formatAngka(bahan.getStok()));
        } else {
            txtStokSistem.setText("");
        }

        txtKeterangan.setText("");
        txtStokFisik.setText("");
        txtSelisih.setText("");
    }

    static BigDecimal bacaStok(String input) {
        String nilai = input.trim();
        if (!nilai.matches("[0-9]{1,8}([.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException("Masukkan stok 0 sampai 99999999,99 dengan maksimal dua desimal.");
        }
        return new BigDecimal(nilai.replace(",", "."));
    }

    private void perbaruiSelisih() {
        try {
            hitungSelisih();
        } catch (IllegalArgumentException e) {
            txtSelisih.setText("");
        }
    }

    private StokOpname hitungSelisih() {
        Bahan bahan = (Bahan) cmbBahan.getSelectedItem();
        if (bahan == null) throw new IllegalArgumentException("Pilih bahan terlebih dahulu.");
        StokOpname opname = new StokOpname();
        opname.setIdBahan(bahan.getIdBahan());
        opname.setStokSistem(bahan.getStok());
        opname.setStokFisik(bacaStok(txtStokFisik.getText()));
        txtSelisih.setText(FormatUtil.formatAngka(opname.getSelisih()));
        return opname;
    }

    private void simpanOpname() {
        try {
            StokOpname opname = hitungSelisih();
            String ket = txtKeterangan.getText().trim();
            if (opname.getSelisih().signum() != 0 && ket.isEmpty()) {
                throw new IllegalArgumentException("Isi keterangan untuk selisih stok.");
            }
            if (ket.length() > 255) {
                throw new IllegalArgumentException("Keterangan maksimal 255 karakter.");
            }
            Pengguna pengguna = FormLogin.getCurrentUser();
            if (pengguna == null) {
                throw new IllegalArgumentException("Silakan login kembali.");
            }
            opname.setIdPengguna(pengguna.getIdPengguna());
            opname.setTanggal(LocalDateTime.now());
            opname.setKeterangan(ket);
            opnameDAO.simpan(opname);

            JOptionPane.showMessageDialog(this,
                "Data stok opname berhasil disimpan.");

            muatBahan();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Stok fisik harus berupa angka.");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal menyimpan opname: " + e.getMessage());
        }
    }

    private String namaBahan(int id) {
        for (int i = 0; i < cmbBahan.getItemCount(); i++) {
            Bahan bahan = cmbBahan.getItemAt(i);
            if (bahan.getIdBahan() == id) return bahan.toString();
        }
        return "ID " + id;
    }

    private void tampilkanRiwayat() {
        try {
            tableModel.setRowCount(0);

            for (StokOpname o : opnameDAO.findAll()) {
                tableModel.addRow(new Object[]{
                    o.getTanggal(),
                    namaBahan(o.getIdBahan()),
                    FormatUtil.formatAngka(o.getStokSistem()),
                    FormatUtil.formatAngka(o.getStokFisik()),
                    FormatUtil.formatAngka(o.getSelisih()),
                    o.getKeterangan()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal memuat riwayat: " + e.getMessage());
        }
    }
}

