package view;

import dao.KehadiranDAO;
import dao.PendaftaranDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;
import util.LookupItem;
import util.Validation;

/** UAS III - Modul Kehadiran: mencatat kehadiran peserta pada setiap pertemuan kelas. */
public class KehadiranFrame extends JFrame {
    private final JComboBox<LookupItem> pendaftaran = new JComboBox<>();
    private final JComboBox<Integer> pertemuan = new JComboBox<>();
    private final JTextField tanggal = new JTextField(ViewUtil.today());
    private final JComboBox<String> status = new JComboBox<>(Kehadiran.STATUS);
    private final JTextField keterangan = new JTextField();
    private final JTextField search = new JTextField(18);
    private final JTable table = new JTable(ViewUtil.tableModel("ID", "Pendaftaran", "NIM", "Peserta", "Kelas", "Pertemuan", "Tanggal", "Status", "Keterangan"));
    private final KehadiranDAO dao = new KehadiranDAO();
    private final JComboBox<Object> filterKelas = new JComboBox<>();
    private final JComboBox<Object> filterPertemuan = new JComboBox<>();
    private final JLabel[] cardValue = new JLabel[5];
    private static final Color AMBER = new Color(217, 119, 6);
    private int selected = -1;
    private boolean picking = false;

    public KehadiranFrame() {
        super("Kehadiran Peserta - SIKURSUS Desktop");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        ViewUtil.setupFrame(this, 1150, 740);
        for (int i = 1; i <= Kehadiran.MAX_PERTEMUAN; i++) pertemuan.addItem(i);
        build();
        loadLookups();
        loadFilters();
        load("");
    }

    private void build() {
        JPanel root = ViewUtil.root("Kehadiran Peserta");
        JPanel body = ViewUtil.body();
        JPanel form = ViewUtil.formPanel();
        ViewUtil.addFormRow(form, 0, "Peserta/Pendaftaran", pendaftaran);
        ViewUtil.addFormRow(form, 1, "Pertemuan", pertemuan);
        ViewUtil.addFormRow(form, 2, "Tanggal (yyyy-MM-dd)", tanggal);
        ViewUtil.addFormRow(form, 3, "Status", status);
        ViewUtil.addFormRow(form, 4, "Keterangan", keterangan);

        JButton simpan = ViewUtil.primaryButton("Simpan");
        JButton ubah = ViewUtil.updateButton("Ubah");
        JButton hapus = ViewUtil.dangerButton("Hapus");
        JButton reset = ViewUtil.neutralButton("Reset");
        JPanel formBox = new JPanel(new BorderLayout());
        formBox.setBackground(ViewUtil.BG);
        formBox.add(form, BorderLayout.CENTER);
        formBox.add(ViewUtil.actionPanel(simpan, ubah, hapus, reset), BorderLayout.SOUTH);

        JButton cari = ViewUtil.updateButton("Cari");
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
        filter.setBackground(ViewUtil.BG);
        filter.add(new JLabel("Cari"));
        ViewUtil.styleInput(search);
        search.setPreferredSize(new Dimension(230, 34));
        filter.add(search);
        filter.add(cari);
        filter.add(Box.createHorizontalStrut(12));
        filter.add(new JLabel("Kelas"));
        ViewUtil.styleInput(filterKelas);
        filterKelas.setPreferredSize(new Dimension(170, 34));
        filter.add(filterKelas);
        filter.add(new JLabel("Pertemuan"));
        ViewUtil.styleInput(filterPertemuan);
        filterPertemuan.setPreferredSize(new Dimension(130, 34));
        filter.add(filterPertemuan);

        JPanel tableBox = new JPanel(new BorderLayout(0, 8));
        tableBox.setBackground(ViewUtil.CARD);
        tableBox.add(filter, BorderLayout.NORTH);
        tableBox.add(ViewUtil.tableScroll(table), BorderLayout.CENTER);

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setBackground(ViewUtil.BG);
        north.add(summaryCards(), BorderLayout.NORTH);
        north.add(ViewUtil.section("Form Kehadiran", formBox), BorderLayout.CENTER);
        body.add(north, BorderLayout.NORTH);
        body.add(ViewUtil.section("Data Kehadiran", tableBox), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        simpan.addActionListener(e -> save());
        ubah.addActionListener(e -> update());
        hapus.addActionListener(e -> delete());
        reset.addActionListener(e -> clear());
        cari.addActionListener(e -> load(search.getText()));
        search.addActionListener(e -> load(search.getText()));
        filterKelas.addActionListener(e -> { if (!picking) load(search.getText()); });
        filterPertemuan.addActionListener(e -> { if (!picking) load(search.getText()); });
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) pick(); });
        getRootPane().setDefaultButton(simpan);
    }

    private JPanel summaryCards() {
        JPanel row = new JPanel(new GridLayout(1, 5, 12, 0));
        row.setBackground(ViewUtil.BG);
        String[] names = {"Total Catatan", "Hadir", "Izin", "Sakit", "Alpa"};
        Color[] colors = {ViewUtil.PRIMARY_DARK, ViewUtil.SUCCESS, ViewUtil.PRIMARY, AMBER, ViewUtil.DANGER};
        for (int i = 0; i < 5; i++) {
            JPanel card = new JPanel(new BorderLayout(0, 2));
            card.setBackground(ViewUtil.CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 5, 0, 0, colors[i]),
                    BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ViewUtil.BORDER), new EmptyBorder(8, 12, 8, 12))));
            JLabel t = new JLabel(names[i]);
            t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            t.setForeground(ViewUtil.MUTED);
            cardValue[i] = new JLabel("0");
            cardValue[i].setFont(new Font("Segoe UI", Font.BOLD, 22));
            cardValue[i].setForeground(colors[i]);
            card.add(t, BorderLayout.NORTH);
            card.add(cardValue[i], BorderLayout.CENTER);
            row.add(card);
        }
        return row;
    }

    private void loadFilters() {
        picking = true;
        try {
            filterKelas.removeAllItems();
            filterKelas.addItem("Semua Kelas");
            for (LookupItem x : dao.kelasLookup()) filterKelas.addItem(x);
            filterPertemuan.removeAllItems();
            filterPertemuan.addItem("Semua");
            for (int i = 1; i <= Kehadiran.MAX_PERTEMUAN; i++) filterPertemuan.addItem(i);
        } catch (SQLException ex) { ViewUtil.sqlError(this, "Memuat filter", ex); }
        finally { picking = false; }
        load("");
    }

    /** Status berwarna di tabel (warna mengikuti palet SIKURSUS). */
    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, focus, r, c);
            setBorder(new EmptyBorder(0, 7, 0, 7));
            String s = v == null ? "" : v.toString();
            Color col = "HADIR".equals(s) ? ViewUtil.SUCCESS : "IZIN".equals(s) ? ViewUtil.PRIMARY
                    : "SAKIT".equals(s) ? AMBER : "ALPA".equals(s) ? ViewUtil.DANGER : ViewUtil.TEXT;
            setForeground(col);
            setFont(getFont().deriveFont(Font.BOLD));
            return this;
        }
    }

    private void loadLookups() {
        try {
            pendaftaran.removeAllItems();
            for (LookupItem x : new PendaftaranDAO().lookup()) pendaftaran.addItem(x);
        } catch (SQLException ex) { ViewUtil.sqlError(this, "Memuat pilihan pendaftaran", ex); }
    }

    private Kehadiran data() {
        LookupItem p = (LookupItem) pendaftaran.getSelectedItem();
        if (p == null) throw new IllegalArgumentException("Peserta/Pendaftaran wajib dipilih");
        Kehadiran x = new Kehadiran();
        x.setIdKehadiran(Math.max(selected, 0));
        x.setIdPendaftaran(p.getId());
        x.setPertemuan((Integer) pertemuan.getSelectedItem());
        x.setTanggal(Validation.date(tanggal.getText(), "Tanggal"));
        x.setStatus(status.getSelectedItem().toString());
        x.setKeterangan(keterangan.getText());
        return x;
    }

    private void checkDuplicate(Kehadiran x) throws SQLException {
        if (dao.exists(x.getIdPendaftaran(), x.getPertemuan(), x.getIdKehadiran()))
            throw new IllegalArgumentException("Kehadiran peserta ini pada pertemuan " + x.getPertemuan() + " sudah tercatat.\nGunakan Ubah untuk memperbaikinya.");
    }

    private void save() {
        try {
            Kehadiran x = data();
            x.setIdKehadiran(0);
            checkDuplicate(x);
            dao.insert(x);
            load("");
            clear();
        } catch (Exception ex) { handle(ex, "Menyimpan kehadiran"); }
    }

    private void update() {
        if (selected < 0) { JOptionPane.showMessageDialog(this, "Pilih data kehadiran pada tabel terlebih dahulu."); return; }
        try {
            Kehadiran x = data();
            checkDuplicate(x);
            dao.update(x);
            load("");
            clear();
        } catch (Exception ex) { handle(ex, "Mengubah kehadiran"); }
    }

    private void delete() {
        if (selected < 0) { JOptionPane.showMessageDialog(this, "Pilih data kehadiran pada tabel terlebih dahulu."); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus data kehadiran?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(selected); load(""); clear(); } catch (SQLException ex) { ViewUtil.sqlError(this, "Menghapus kehadiran", ex); }
    }

    private void load(String q) {
        try {
            Object fk = filterKelas.getSelectedItem();
            Object fp = filterPertemuan.getSelectedItem();
            int idKelas = fk instanceof LookupItem ? ((LookupItem) fk).getId() : 0;
            int per = fp instanceof Integer ? (Integer) fp : 0;
            List<Kehadiran> list = dao.search(q, idKelas, per);
            int[] n = new int[4];
            DefaultTableModel m = (DefaultTableModel) table.getModel();
            m.setRowCount(0);
            for (Kehadiran x : list) {
                for (int i = 0; i < 4; i++) if (Kehadiran.STATUS[i].equals(x.getStatus())) n[i]++;
                m.addRow(new Object[]{x.getIdKehadiran(), x.getIdPendaftaran(), x.getNim(), x.getNamaPeserta(), x.getNamaKelas(), x.getPertemuan(), x.getTanggal(), x.getStatus(), x.getKeterangan()});
            }
            cardValue[0].setText(String.valueOf(list.size()));
            for (int i = 0; i < 4; i++) cardValue[i + 1].setText(String.valueOf(n[i]));
        } catch (SQLException ex) { ViewUtil.sqlError(this, "Memuat kehadiran", ex); }
    }

    private void pick() {
        int r = table.getSelectedRow();
        if (r < 0 || picking) return;
        picking = true;
        try {
            selected = Integer.parseInt(table.getValueAt(r, 0).toString());
            ViewUtil.selectLookup(pendaftaran, Integer.parseInt(table.getValueAt(r, 1).toString()));
            pertemuan.setSelectedItem(Integer.valueOf(table.getValueAt(r, 5).toString()));
            tanggal.setText(table.getValueAt(r, 6).toString());
            status.setSelectedItem(table.getValueAt(r, 7));
            Object k = table.getValueAt(r, 8);
            keterangan.setText(k == null ? "" : k.toString());
        } finally { picking = false; }
    }

    private void clear() {
        selected = -1;
        pertemuan.setSelectedIndex(0);
        tanggal.setText(ViewUtil.today());
        status.setSelectedIndex(0);
        keterangan.setText("");
        table.clearSelection();
        loadLookups();
        pendaftaran.requestFocus();
    }

    private void handle(Exception ex, String action) {
        if (ex instanceof SQLException) ViewUtil.sqlError(this, action, (SQLException) ex);
        else JOptionPane.showMessageDialog(this, ex.getMessage());
    }
}
