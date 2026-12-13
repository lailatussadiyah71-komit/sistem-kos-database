import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

// JFrame = Top-level Container
public class SistemKosDB extends JFrame implements ActionListener {

    // Warna tema pink
    private static final Color PINK_MUDA = new Color(255, 228, 238);
    private static final Color PINK = new Color(255, 182, 208);
    private static final Color PINK_TUA = new Color(194, 24, 91);

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    // Atomic Component
    private final JComboBox<String> cmbKamar = new JComboBox<>(
            new String[] {"1", "2", "3", "4", "5", "6"});
    private final JTextField txtNama = new JTextField();
    private final JTextField txtMasuk = new JTextField();
    private final JTextField txtTempo = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnLunas = new JButton("Tandai Lunas");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblStatus = new JLabel(" ", JLabel.CENTER);

    private final PenghuniDAO dao = new PenghuniDAO();
    private List<Penghuni> daftar = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Kamar", "Nama Penghuni", "Tanggal Masuk",
                "Jatuh Tempo", "Harga/Bulan (Rp)", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public SistemKosDB() {
        super("Sistem Kos - Pemilik");
        setSize(760, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));               // Layout 1: BorderLayout
        getContentPane().setBackground(PINK_MUDA);

        JLabel judul = new JLabel("SISTEM KOS PINK", JLabel.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        judul.setForeground(PINK_TUA);

        // JPanel = Intermediate Container
        JPanel panelForm = new JPanel(new GridLayout(5, 2, 8, 6)); // Layout 2: GridLayout
        panelForm.setBackground(PINK_MUDA);
        panelForm.add(new JLabel("Nomor Kamar:"));
        panelForm.add(cmbKamar);
        panelForm.add(new JLabel("Nama Penghuni:"));
        panelForm.add(txtNama);
        panelForm.add(new JLabel("Tanggal Masuk (dd-mm-yyyy):"));
        panelForm.add(txtMasuk);
        panelForm.add(new JLabel("Jatuh Tempo (dd-mm-yyyy):"));
        panelForm.add(txtTempo);
        panelForm.add(new JLabel("Harga per Bulan (Rp):"));
        panelForm.add(txtHarga);
        cmbKamar.setBackground(Color.WHITE);

        JPanel panelTombol = new JPanel(new FlowLayout()); // Layout 3: FlowLayout
        panelTombol.setBackground(PINK_MUDA);
        for (JButton tombol : new JButton[] {btnTambah, btnUbah, btnLunas, btnHapus, btnRefresh}) {
            tombol.setBackground(PINK);
            tombol.setForeground(PINK_TUA);
            panelTombol.add(tombol);
        }

        JPanel panelAtas = new JPanel(new BorderLayout(0, 10));
        panelAtas.setBackground(PINK_MUDA);
        panelAtas.setBorder(BorderFactory.createEmptyBorder(10, 15, 0, 15));
        panelAtas.add(judul, BorderLayout.NORTH);
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        tabel.getTableHeader().setBackground(PINK);
        tabel.getTableHeader().setForeground(PINK_TUA);
        tabel.setSelectionBackground(PINK);
        tabel.setRowHeight(22);

        // JScrollPane = Intermediate Container
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBackground(PINK_MUDA);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Penghuni"));

        add(panelAtas, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        lblStatus.setForeground(PINK_TUA);
        add(lblStatus, BorderLayout.SOUTH);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        pasangEventListener();
        jalankan("Memuat data...", () -> { }, "Data dimuat.");   // READ saat dibuka
    }

    private void pasangEventListener() {
        // Event Listener Interface: ActionListener
        btnTambah.addActionListener(this);
        btnLunas.addActionListener(this);
        btnHapus.addActionListener(this);
        btnUbah.addActionListener(this);
        btnRefresh.addActionListener(this);

        // Saat baris dipilih, datanya ditampilkan di form
        tabel.getSelectionModel().addListSelectionListener(e -> isiForm());

        // Event Adapter Class: KeyAdapter (harga hanya menerima angka)
        txtHarga.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && !Character.isISOControl(c)) {
                    e.consume();
                }
            }
        });

        // Event Adapter Class: WindowAdapter (konfirmasi sebelum keluar)
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int jawab = JOptionPane.showConfirmDialog(SistemKosDB.this,
                        "Yakin ingin keluar?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (jawab == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });
    }

    // Event Method Override dari ActionListener
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnTambah) {
            tambah();
        } else if (e.getSource() == btnUbah) {
            ubah();
        } else if (e.getSource() == btnLunas) {
            tandaiLunas();
        } else if (e.getSource() == btnHapus) {
            hapus();
        } else if (e.getSource() == btnRefresh) {
            jalankan("Memuat data...", () -> { }, "Data dimuat.");
        }
    }

    // Pekerjaan database yang akan dijalankan di thread terpisah
    private interface Tugas {
        void kerjakan() throws SQLException;
    }

    // Pola: tombol nonaktif -> DB di thread -> invokeLater -> perbarui GUI
    private void jalankan(String prosesnya, Tugas tugas, String selesai) {
        setSibuk(true);
        lblStatus.setText(prosesnya);

        new Thread(() -> {
            try {
                Thread.sleep(1000); // simulasi proses lama agar status terlihat
                tugas.kerjakan();
                List<Penghuni> hasil = dao.ambilSemua();
                SwingUtilities.invokeLater(() -> {
                    tampilkan(hasil);
                    setSibuk(false);
                    lblStatus.setText(selesai);
                });
            } catch (SQLIntegrityConstraintViolationException e) {
                gagal("Kamar tersebut sudah terisi!");
            } catch (SQLException e) {
                gagal("Database error: " + e.getMessage());
            } catch (InterruptedException e) {
                gagal("Proses dibatalkan.");
            }
        }).start();
    }

    private void gagal(String isi) {
        SwingUtilities.invokeLater(() -> {
            setSibuk(false);
            lblStatus.setText("Gagal.");
            pesan(isi);
        });
    }

    private void setSibuk(boolean sibuk) {
        for (JButton tombol : new JButton[] {btnTambah, btnUbah, btnLunas, btnHapus, btnRefresh}) {
            tombol.setEnabled(!sibuk);
        }
        tabel.setEnabled(!sibuk);
    }

    private void tampilkan(List<Penghuni> hasil) {
        daftar = hasil;
        model.setRowCount(0);
        for (Penghuni p : hasil) {
            model.addRow(new Object[] {p.kamar, p.nama, p.tanggalMasuk.format(FORMAT_TANGGAL),
                p.jatuhTempo.format(FORMAT_TANGGAL), p.harga, p.status});
        }
        kosongkanForm();
    }

    private Penghuni terpilih() {
        int baris = tabel.getSelectedRow();
        return baris == -1 ? null : daftar.get(baris);
    }

    private void isiForm() {
        Penghuni p = terpilih();
        if (p != null) {
            cmbKamar.setSelectedItem(String.valueOf(p.kamar));
            txtNama.setText(p.nama);
            txtMasuk.setText(p.tanggalMasuk.format(FORMAT_TANGGAL));
            txtTempo.setText(p.jatuhTempo.format(FORMAT_TANGGAL));
            txtHarga.setText(String.valueOf(p.harga));
        }
    }

    private void kosongkanForm() {
        txtNama.setText("");
        txtMasuk.setText("");
        txtTempo.setText("");
        txtHarga.setText("");
    }

    // Membaca dan memeriksa isi form; hasilnya null jika ada yang salah
    private Penghuni bacaForm(int id) {
        String nama = txtNama.getText().trim();
        String masuk = txtMasuk.getText().trim();
        String tempo = txtTempo.getText().trim();
        String harga = txtHarga.getText().trim();
        if (nama.isEmpty() || masuk.isEmpty() || tempo.isEmpty() || harga.isEmpty()) {
            pesan("Semua data harus diisi!");
            return null;
        }
        try {
            LocalDate tglMasuk = LocalDate.parse(masuk, FORMAT_TANGGAL);
            LocalDate tglTempo = LocalDate.parse(tempo, FORMAT_TANGGAL);
            if (!tglTempo.isAfter(tglMasuk)) {
                pesan("Jatuh tempo harus setelah tanggal masuk!");
                return null;
            }
            int kamar = Integer.parseInt((String) cmbKamar.getSelectedItem());
            return new Penghuni(id, kamar, nama, tglMasuk, tglTempo,
                    Integer.parseInt(harga), "Belum Bayar");
        } catch (DateTimeParseException ex) {
            pesan("Format tanggal salah! Contoh: 13-12-2026");
        } catch (NumberFormatException ex) {
            pesan("Harga harus berupa angka yang wajar!");
        }
        return null;
    }

    private void tambah() {
        Penghuni p = bacaForm(0);
        if (p != null) {
            jalankan("Saving...", () -> dao.tambah(p), "Data berhasil ditambahkan.");
        }
    }

    private void ubah() {
        Penghuni lama = terpilih();
        if (lama == null) {
            pesan("Pilih penghuni di tabel dulu.");
            return;
        }
        Penghuni p = bacaForm(lama.id);
        if (p != null) {
            jalankan("Saving...", () -> dao.ubah(p), "Data berhasil diubah.");
        }
    }

    private void tandaiLunas() {
        Penghuni p = terpilih();
        if (p == null) {
            pesan("Pilih penghuni di tabel dulu.");
            return;
        }
        if (p.status.equals("Lunas")) {
            pesan("Penghuni ini sudah lunas.");
            return;
        }
        jalankan("Saving...", () -> dao.bayar(p), "Pembayaran tersimpan.");
    }

    private void hapus() {
        Penghuni p = terpilih();
        if (p == null) {
            pesan("Pilih penghuni di tabel dulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus data " + p.nama + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            jalankan("Deleting...", () -> dao.hapus(p.id), "Data berhasil dihapus.");
        }
    }

    private void pesan(String isi) {
        JOptionPane.showMessageDialog(this, isi);
    }

    public static void main(String[] args) {
        // Warna pink untuk kotak dialog
        UIManager.put("OptionPane.background", PINK_MUDA);
        UIManager.put("Panel.background", PINK_MUDA);
        UIManager.put("Button.background", PINK);
        SwingUtilities.invokeLater(() -> new SistemKosDB().setVisible(true));
    }
}
