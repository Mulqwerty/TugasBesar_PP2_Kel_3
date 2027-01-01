package view;

import dao.BahanDAO;
import dao.BahanDAOImpl;
import dao.StokOpnameDAO;
import dao.StokOpnameDAOImpl;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Bahan;
import model.Pengguna;
import model.StokOpname;
import util.FormatUtil;

public class FormStokOpname extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final BahanDAO bahanDAO = new BahanDAOImpl();
    private final StokOpnameDAO opnameDAO = new StokOpnameDAOImpl();

    private final JComboBox<Bahan> cmbBahan = new JComboBox<>();
    private final JTextField txtStokSistem = new JTextField();
    private final JTextField txtStokFisik = new JTextField();
    private final JTextField txtSelisih = new JTextField();
    private final JTextField txtKeterangan = new JTextField();

    private final DefaultTableModel modelStokSaatIni = new DefaultTableModel(
            new String[]{"Nama Bahan", "Stok Sistem", "Stok Minimum", "Satuan", "Status"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabelStokSaatIni = new JTable(modelStokSaatIni);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Tanggal", "Bahan", "Stok Sistem", "Stok Fisik",
                         "Selisih", "Keterangan"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(tableModel);

    public FormStokOpname(JFrame owner) {
        super(owner, true);
        setTitle("Stok Opname & Daftar Stok Bahan - Kedai Kopi");
        setSize(900, 640);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtStokSistem.setEditable(false);
        txtSelisih.setEditable(false);

        JPanel panelUtama = new JPanel(new BorderLayout(10, 10));
        panelUtama.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblInfo = new JLabel(
                "Info: Stok Sistem otomatis bertambah dari Pembelian Bahan (+) dan berkurang dari Transaksi Kasir (-). Isi Stok Fisik saat cek gudang."
        );
        lblInfo.setFont(new Font("SansSerif", Font.ITALIC, 12));

        JPanel panelInput = new JPanel(new GridLayout(5, 2, 8, 6));
        panelInput.setBorder(BorderFactory.createTitledBorder("Input Pengecekan Stok Fisik"));
        panelInput.add(new JLabel("Pilih Bahan"));
        panelInput.add(cmbBahan);
        panelInput.add(new JLabel("Stok Sistem Saat Ini"));
        panelInput.add(txtStokSistem);
        panelInput.add(new JLabel("Stok Fisik (hasil hitung nyata)"));
        panelInput.add(txtStokFisik);
        panelInput.add(new JLabel("Selisih (Fisik - Sistem)"));
        panelInput.add(txtSelisih);
        panelInput.add(new JLabel("Keterangan (wajib jika ada selisih)"));
        panelInput.add(txtKeterangan);

        JButton btnHitung = new JButton("Hitung Selisih");
        JButton btnSimpan = new JButton("Simpan Opname");
        JButton btnRefresh = new JButton("Segarkan Data");

        JPanel panelTombol = new JPanel();
        panelTombol.add(btnHitung);
        panelTombol.add(btnSimpan);
        panelTombol.add(btnRefresh);

        JPanel panelAtas = new JPanel(new BorderLayout(8, 8));
        panelAtas.add(lblInfo, BorderLayout.NORTH);
        panelAtas.add(panelInput, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        tabelStokSaatIni.setRowHeight(23);
        tabelStokSaatIni.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelStokSaatIni.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabelStokSaatIni.getSelectedRow();
                if (baris >= 0 && baris < cmbBahan.getItemCount()) {
                    cmbBahan.setSelectedIndex(baris);
                }
            }
        });

        JScrollPane scrollStok = new JScrollPane(tabelStokSaatIni);
        scrollStok.setBorder(BorderFactory.createTitledBorder(
                "Daftar Stok Bahan Saat Ini (klik baris untuk memilih bahan)"
        ));

        tabel.setRowHeight(23);
        JScrollPane scrollRiwayat = new JScrollPane(tabel);
        scrollRiwayat.setBorder(BorderFactory.createTitledBorder("Riwayat Stok Opname"));

        JSplitPane splitTabel = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                scrollStok,
                scrollRiwayat
        );
        splitTabel.setResizeWeight(0.45);
        splitTabel.setDividerLocation(165);

        panelUtama.add(panelAtas, BorderLayout.NORTH);
        panelUtama.add(splitTabel, BorderLayout.CENTER);
        setContentPane(panelUtama);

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
            modelStokSaatIni.setRowCount(0);

            List<Bahan> daftarBahan = bahanDAO.findAll();
            for (Bahan bahan : daftarBahan) {
                cmbBahan.addItem(bahan);
                modelStokSaatIni.addRow(new Object[]{
                    bahan.getNamaBahan(),
                    FormatUtil.formatAngka(bahan.getStok()),
                    FormatUtil.formatAngka(bahan.getStokMinimum()),
                    bahan.getSatuan(),
                    bahan.isStokMenipis() ? "MENIPIS" : "Aman"
                });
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
            txtStokSistem.setText(FormatUtil.formatAngka(bahan.getStok()) + " " + bahan.getSatuan());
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
                "Data stok opname berhasil disimpan. Stok sistem telah disesuaikan dengan stok fisik.");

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
                String tanggal = o.getTanggal() != null
                        ? o.getTanggal().format(FORMAT_TANGGAL)
                        : "-";
                tableModel.addRow(new Object[]{
                    tanggal,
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