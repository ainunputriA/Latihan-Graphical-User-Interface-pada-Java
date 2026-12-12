
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class guidatabase extends JFrame {

    private JTextField tfId, tfNama, tfEmail, tfNomorTelepon,
            tfTanggalDaftar, tfStatusAkun;

    private JPasswordField tfPassword;

    private JButton btnAdd, btnDelete, btnRefresh;
    private JTable table;
    private DefaultTableModel model;

    // Database connection info
    private static final String URL = "jdbc:mysql://localhost:3306/klikkodb";
    private static final String USER = "root";
    private static final String PASS = "";

    public guidatabase() {

        super("Manajemen Pengguna KLIKKO - JDBC + Swing");

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(7, 2, 5, 5));

        inputPanel.add(new JLabel("ID Pengguna:"));
        tfId = new JTextField(15);
        inputPanel.add(tfId);

        inputPanel.add(new JLabel("Nama:"));
        tfNama = new JTextField(15);
        inputPanel.add(tfNama);

        inputPanel.add(new JLabel("Email:"));
        tfEmail = new JTextField(15);
        inputPanel.add(tfEmail);

        inputPanel.add(new JLabel("Password:"));
        tfPassword = new JPasswordField(15);
        inputPanel.add(tfPassword);

        inputPanel.add(new JLabel("Nomor Telepon:"));
        tfNomorTelepon = new JTextField(15);
        inputPanel.add(tfNomorTelepon);

        inputPanel.add(new JLabel("Tanggal Daftar (YYYY-MM-DD):"));
        tfTanggalDaftar = new JTextField(15);
        inputPanel.add(tfTanggalDaftar);

        inputPanel.add(new JLabel("Status Akun:"));
        tfStatusAkun = new JTextField(15);
        inputPanel.add(tfStatusAkun);

        // Button Panel
        JPanel buttonPanel = new JPanel();

        btnAdd = new JButton("Add");
        btnDelete = new JButton("Delete");
        btnRefresh = new JButton("Refresh");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);

        // Table
        model = new DefaultTableModel(new String[]{
            "ID Pengguna",
            "Nama",
            "Email",
            "Nomor Telepon",
            "Tanggal Daftar",
            "Status Akun"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // Layout
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Action Listeners
        btnAdd.addActionListener(e -> addPengguna());
        btnDelete.addActionListener(e -> deletePengguna());
        btnRefresh.addActionListener(e -> loadPengguna());

        // Frame Setup
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadPengguna();
        setVisible(true);
    }

    // READ - Menampilkan data pengguna
    private void loadPengguna() {

        String sql = "SELECT id_pengguna, nama, email, "
                + "nomor_telepon, tanggal_daftar, status_akun "
                + "FROM pengguna ORDER BY id_pengguna";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            model.setRowCount(0);

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getString("id_pengguna"),
                    rs.getString("nama"),
                    rs.getString("email"),
                    rs.getString("nomor_telepon"),
                    rs.getString("tanggal_daftar"),
                    rs.getString("status_akun")
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error loading data: " + e.getMessage());
        }
    }

    // CREATE - Menambahkan data pengguna
    private void addPengguna() {

        String id = tfId.getText().trim();
        String nama = tfNama.getText().trim();
        String email = tfEmail.getText().trim();
        String password = new String(tfPassword.getPassword());
        String nomorTelepon = tfNomorTelepon.getText().trim();
        String tanggalDaftar = tfTanggalDaftar.getText().trim();
        String statusAkun = tfStatusAkun.getText().trim();

        // Validasi input
        if (id.isEmpty() || nama.isEmpty()
                || email.isEmpty() || password.isEmpty()
                || nomorTelepon.isEmpty()
                || tanggalDaftar.isEmpty()
                || statusAkun.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Semua kolom harus diisi!");

            return;
        }

        String sql = "INSERT INTO pengguna "
                + "(id_pengguna, nama, email, password, "
                + "nomor_telepon, tanggal_daftar, status_akun) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.setString(5, nomorTelepon);
            ps.setDate(6, Date.valueOf(tanggalDaftar));
            ps.setString(7, statusAkun);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Pengguna berhasil ditambahkan!");

            // Mengosongkan kolom input
            tfId.setText("");
            tfNama.setText("");
            tfEmail.setText("");
            tfPassword.setText("");
            tfNomorTelepon.setText("");
            tfTanggalDaftar.setText("");
            tfStatusAkun.setText("");

            loadPengguna();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this,
                    "Format tanggal harus YYYY-MM-DD!");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error adding data: " + e.getMessage());
        }
    }

    // DELETE - Menghapus data pengguna
    private void deletePengguna() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(this,
                    "Pilih data yang ingin dihapus!");

            return;
        }

        String id = model.getValueAt(selectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus pengguna " + id + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(this,
                        "Pengguna berhasil dihapus!");

            } else {

                JOptionPane.showMessageDialog(this,
                        "Data pengguna tidak ditemukan!");
            }

            loadPengguna();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error deleting data: " + e.getMessage());
        }
    }

    // Main Method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(guidatabase::new);
    }
}
