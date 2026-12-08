package view;

import dao.UserDAO;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.UserSession;
import util.Validation;

/** UAS I - Profil Saya: lihat/ubah profil sendiri, foto profil, dan ganti password. */
public class ProfilFrame extends JFrame {
    private static final long MAX_FOTO_BYTES = 2L * 1024 * 1024;
    private static final int FOTO_SIZE = 140;

    private final UserDAO userDAO = new UserDAO();

    private final JLabel lblFoto = new JLabel("", SwingConstants.CENTER);
    private final JTextField txtUsername = new JTextField();
    private final JTextField txtRole = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JPasswordField pwdLama = new JPasswordField();
    private final JPasswordField pwdBaru = new JPasswordField();
    private final JPasswordField pwdKonfirmasi = new JPasswordField();

    private final char defaultEchoChar = pwdLama.getEchoChar();
    private String fotoPath; // path relatif/absolut foto yang tersimpan di database

    public ProfilFrame() {
        super("Profil Saya - SIKURSUS Desktop");
        ViewUtil.setupFrame(this, 760, 820);
        build();
        loadProfil();
    }

    private void build() {
        JPanel root = ViewUtil.root("Profil Saya");
        JPanel body = ViewUtil.body();

        // ---- Bagian data profil ----
        JPanel foto = new JPanel(new BorderLayout(0, 8));
        foto.setBackground(ViewUtil.CARD);
        lblFoto.setPreferredSize(new Dimension(FOTO_SIZE, FOTO_SIZE));
        lblFoto.setBorder(BorderFactory.createLineBorder(ViewUtil.BORDER));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(new Color(243, 232, 255));
        lblFoto.setForeground(ViewUtil.MUTED);
        JButton btnFoto = ViewUtil.neutralButton("Pilih Foto");
        btnFoto.addActionListener(e -> pilihFoto());
        JButton btnHapusFoto = ViewUtil.neutralButton("Hapus Foto");
        btnHapusFoto.addActionListener(e -> { fotoPath = null; tampilFoto(); });
        JPanel fotoBtn = new JPanel(new GridLayout(2, 1, 0, 6));
        fotoBtn.setBackground(ViewUtil.CARD);
        fotoBtn.add(btnFoto);
        fotoBtn.add(btnHapusFoto);
        foto.add(lblFoto, BorderLayout.CENTER);
        foto.add(fotoBtn, BorderLayout.SOUTH);

        txtUsername.setEditable(false);
        txtRole.setEditable(false);
        JPanel form = ViewUtil.formPanel();
        form.setBackground(ViewUtil.CARD);
        ViewUtil.addFormRow(form, 0, "Username", txtUsername);
        ViewUtil.addFormRow(form, 1, "Role", txtRole);
        ViewUtil.addFormRow(form, 2, "Nama Lengkap", txtNama);
        ViewUtil.addFormRow(form, 3, "Email", txtEmail);
        ViewUtil.addFormRow(form, 4, "No. HP", txtHp);
        txtUsername.setBackground(new Color(241, 245, 249));
        txtRole.setBackground(new Color(241, 245, 249));

        JButton btnSimpan = ViewUtil.successButton("Simpan Profil");
        btnSimpan.addActionListener(e -> simpanProfil());
        JButton btnMuat = ViewUtil.neutralButton("Batalkan Perubahan");
        btnMuat.addActionListener(e -> loadProfil());

        JPanel dataPanel = new JPanel(new BorderLayout(18, 0));
        dataPanel.setBackground(ViewUtil.CARD);
        dataPanel.add(foto, BorderLayout.WEST);
        dataPanel.add(form, BorderLayout.CENTER);
        dataPanel.add(ViewUtil.actionPanel(btnSimpan, btnMuat), BorderLayout.SOUTH);

        // ---- Bagian ganti password ----
        JPanel pwForm = ViewUtil.formPanel();
        pwForm.setBackground(ViewUtil.CARD);
        ViewUtil.addFormRow(pwForm, 0, "Password Lama", pwdLama);
        ViewUtil.addFormRow(pwForm, 1, "Password Baru", pwdBaru);
        ViewUtil.addFormRow(pwForm, 2, "Konfirmasi Password", pwdKonfirmasi);
        JCheckBox chkTampil = new JCheckBox("Tampilkan kata sandi");
        ViewUtil.addFormRow(pwForm, 3, "", chkTampil);
        chkTampil.setBackground(ViewUtil.CARD);
        chkTampil.setFocusPainted(false);
        chkTampil.addActionListener(e -> tampilkanPassword(chkTampil.isSelected()));
        JButton btnPw = ViewUtil.updateButton("Ganti Password");
        btnPw.addActionListener(e -> gantiPassword());
        JPanel pwPanel = new JPanel(new BorderLayout());
        pwPanel.setBackground(ViewUtil.CARD);
        pwPanel.add(pwForm, BorderLayout.CENTER);
        pwPanel.add(ViewUtil.actionPanel(btnPw), BorderLayout.SOUTH);
        pwPanel.add(ViewUtil.note("Password baru minimal 6 karakter dan harus berbeda dari password lama."), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 14));
        center.setBackground(ViewUtil.BG);
        center.add(ViewUtil.section("Data Profil", dataPanel));
        center.add(ViewUtil.section("Ganti Password", pwPanel));
        body.add(center, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
    }

    /** Menampilkan/menyembunyikan isi ketiga kolom password sekaligus. */
    private void tampilkanPassword(boolean tampil) {
        for (JPasswordField f : new JPasswordField[] {pwdLama, pwdBaru, pwdKonfirmasi}) {
            f.setEchoChar(tampil ? (char) 0 : defaultEchoChar);
        }
    }

    private User sessionUser() {
        User u = UserSession.getCurrentUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Sesi berakhir. Silakan login ulang.");
            dispose();
        }
        return u;
    }

    private void loadProfil() {
        User s = sessionUser();
        if (s == null) return;
        try {
            User u = userDAO.findById(s.getIdUser());
            if (u == null) u = s;
            txtUsername.setText(u.getUsername());
            txtRole.setText(u.getRole());
            txtNama.setText(u.getNamaLengkap() == null ? "" : u.getNamaLengkap());
            txtEmail.setText(u.getEmail() == null ? "" : u.getEmail());
            txtHp.setText(u.getNoHp() == null ? "" : u.getNoHp());
            fotoPath = u.getFotoProfil();
            tampilFoto();
        } catch (SQLException ex) {
            ViewUtil.sqlError(this, "Memuat profil", ex);
        }
    }

    private void tampilFoto() {
        lblFoto.setIcon(null);
        lblFoto.setText("Belum ada foto");
        if (fotoPath == null || fotoPath.trim().isEmpty()) return;
        File f = new File(fotoPath);
        if (!f.isFile()) { lblFoto.setText("Foto tidak ditemukan"); return; }
        ImageIcon raw = new ImageIcon(f.getAbsolutePath());
        if (raw.getIconWidth() <= 0) { lblFoto.setText("Foto tidak valid"); return; }
        Image scaled = raw.getImage().getScaledInstance(FOTO_SIZE - 4, FOTO_SIZE - 4, Image.SCALE_SMOOTH);
        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(scaled));
    }

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih foto profil (PNG/JPG, maks. 2 MB)");
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (png, jpg, jpeg)", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File src = fc.getSelectedFile();
        String name = src.getName().toLowerCase(Locale.ROOT);
        if (!(name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg"))) {
            JOptionPane.showMessageDialog(this, "Format foto harus PNG atau JPG.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (src.length() > MAX_FOTO_BYTES) {
            JOptionPane.showMessageDialog(this, "Ukuran foto maksimal 2 MB.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User s = sessionUser();
        if (s == null) return;
        try {
            Path dir = new File("foto_profil").toPath();
            Files.createDirectories(dir);
            String ext = name.substring(name.lastIndexOf('.'));
            Path dest = dir.resolve("user_" + s.getIdUser() + ext);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            fotoPath = dest.toString().replace('\\', '/');
            tampilFoto();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyalin foto: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanProfil() {
        User s = sessionUser();
        if (s == null) return;
        try {
            String nama = Validation.required(txtNama.getText(), "Nama lengkap");
            String email = Validation.required(txtEmail.getText(), "Email");
            if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                throw new IllegalArgumentException("Format email tidak valid");
            }
            String hp = txtHp.getText().trim();
            if (!hp.isEmpty() && !hp.matches("^[0-9+]{8,20}$")) {
                throw new IllegalArgumentException("No. HP hanya boleh angka (8-20 digit)");
            }
            if (userDAO.updateProfil(s.getIdUser(), nama, email, hp, fotoPath)) {
                // Perbarui sesi agar dashboard menampilkan data terbaru
                UserSession.setCurrentUser(userDAO.findById(s.getIdUser()));
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui.");
                loadProfil();
            } else {
                JOptionPane.showMessageDialog(this, "Profil tidak ditemukan.", "Gagal", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ViewUtil.sqlError(this, "Menyimpan profil", ex);
        }
    }

    private void gantiPassword() {
        User s = sessionUser();
        if (s == null) return;
        char[] lama = pwdLama.getPassword();
        char[] baru = pwdBaru.getPassword();
        char[] konf = pwdKonfirmasi.getPassword();
        try {
            if (lama.length == 0) throw new IllegalArgumentException("Password lama wajib diisi");
            if (baru.length < 6) throw new IllegalArgumentException("Password baru minimal 6 karakter");
            if (!Arrays.equals(baru, konf)) throw new IllegalArgumentException("Konfirmasi password tidak sama");
            if (Arrays.equals(lama, baru)) throw new IllegalArgumentException("Password baru harus berbeda dari password lama");
            if (userDAO.changePassword(s.getIdUser(), lama, baru)) {
                JOptionPane.showMessageDialog(this, "Password berhasil diganti.");
                pwdLama.setText(""); pwdBaru.setText(""); pwdKonfirmasi.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Password lama salah.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ViewUtil.sqlError(this, "Mengganti password", ex);
        } finally {
            Arrays.fill(lama, '\0'); Arrays.fill(baru, '\0'); Arrays.fill(konf, '\0');
        }
    }
}
