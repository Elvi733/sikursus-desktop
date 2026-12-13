package dao;

import config.Database;
import java.sql.*;
import java.util.*;
import model.Kehadiran;
import util.LookupItem;

/** Seluruh SQL modul Kehadiran berada di sini (bukan di JFrame). */
public class KehadiranDAO {
    private static final String SELECT =
            "SELECT h.id_kehadiran,h.id_pendaftaran,h.pertemuan,h.tanggal,h.status,h.keterangan,"
            + "ps.nim,ps.nama AS nama_peserta,k.nama_kelas "
            + "FROM kehadiran h "
            + "JOIN pendaftaran p ON p.id_pendaftaran=h.id_pendaftaran "
            + "JOIN peserta ps ON ps.id_peserta=p.id_peserta "
            + "JOIN kelas k ON k.id_kelas=p.id_kelas ";

    private Kehadiran map(ResultSet r) throws SQLException {
        Kehadiran x = new Kehadiran();
        x.setIdKehadiran(r.getInt("id_kehadiran"));
        x.setIdPendaftaran(r.getInt("id_pendaftaran"));
        x.setPertemuan(r.getInt("pertemuan"));
        x.setTanggal(r.getDate("tanggal"));
        x.setStatus(r.getString("status"));
        x.setKeterangan(r.getString("keterangan"));
        x.setNim(r.getString("nim"));
        x.setNamaPeserta(r.getString("nama_peserta"));
        x.setNamaKelas(r.getString("nama_kelas"));
        return x;
    }

    private void bind(PreparedStatement p, Kehadiran x) throws SQLException {
        p.setInt(1, x.getIdPendaftaran());
        p.setInt(2, x.getPertemuan());
        p.setDate(3, x.getTanggal());
        p.setString(4, x.getStatus());
        p.setString(5, x.getKeterangan());
    }

    public boolean insert(Kehadiran x) throws SQLException {
        String s = "INSERT INTO kehadiran(id_pendaftaran,pertemuan,tanggal,status,keterangan) VALUES(?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(s)) {
            bind(p, x);
            return p.executeUpdate() == 1;
        }
    }

    public boolean update(Kehadiran x) throws SQLException {
        String s = "UPDATE kehadiran SET id_pendaftaran=?,pertemuan=?,tanggal=?,status=?,keterangan=? WHERE id_kehadiran=?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(s)) {
            bind(p, x);
            p.setInt(6, x.getIdKehadiran());
            return p.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM kehadiran WHERE id_kehadiran=?")) {
            p.setInt(1, id);
            return p.executeUpdate() > 0;
        }
    }

    /** True jika pendaftaran tersebut sudah punya catatan pada pertemuan yang sama (kecuali baris excludeId). */
    public boolean exists(int idPendaftaran, int pertemuan, int excludeId) throws SQLException {
        String s = "SELECT 1 FROM kehadiran WHERE id_pendaftaran=? AND pertemuan=? AND id_kehadiran<>?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(s)) {
            p.setInt(1, idPendaftaran);
            p.setInt(2, pertemuan);
            p.setInt(3, excludeId);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    public List<Kehadiran> findAll() throws SQLException { return search(""); }

    public List<Kehadiran> search(String q) throws SQLException { return search(q, 0, 0); }

    /** Pencarian dengan filter opsional: idKelas = 0 -> semua kelas, pertemuan = 0 -> semua pertemuan. */
    public List<Kehadiran> search(String q, int idKelas, int pertemuan) throws SQLException {
        List<Kehadiran> o = new ArrayList<>();
        String s = SELECT + "WHERE (ps.nim LIKE ? OR ps.nama LIKE ? OR k.nama_kelas LIKE ? OR h.status LIKE ? OR h.keterangan LIKE ?) "
                + "AND (?=0 OR p.id_kelas=?) AND (?=0 OR h.pertemuan=?) "
                + "ORDER BY h.tanggal DESC, h.id_kehadiran DESC";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(s)) {
            String z = "%" + (q == null ? "" : q.trim()) + "%";
            for (int i = 1; i <= 5; i++) p.setString(i, z);
            p.setInt(6, idKelas); p.setInt(7, idKelas);
            p.setInt(8, pertemuan); p.setInt(9, pertemuan);
            try (ResultSet r = p.executeQuery()) { while (r.next()) o.add(map(r)); }
        }
        return o;
    }

    /** Daftar kelas untuk filter. */
    public List<LookupItem> kelasLookup() throws SQLException {
        List<LookupItem> o = new ArrayList<>();
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id_kelas,nama_kelas FROM kelas ORDER BY nama_kelas"); ResultSet r = p.executeQuery()) {
            while (r.next()) o.add(new LookupItem(r.getInt(1), r.getString(2)));
        }
        return o;
    }
}
