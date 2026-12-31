package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC. WAJIB PreparedStatement (tidak boleh menggabung string SQL dengan input),
 * try-with-resources, dan SQLException dibungkus DataAksesException.
 * Pembuatan objek dari baris database gunakan AsetFactory (minggu 10).
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String KOLOM_SELECT =
            "kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        if (sumberKoneksi == null) {
            throw new IllegalArgumentException("Sumber koneksi tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        String sql = "INSERT INTO aset (" + KOLOM_SELECT + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = sumberKoneksi.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            isiAtributKhusus(ps, aset, 6);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset dengan kode " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        if (kode == null) {
            return Optional.empty();
        }
        String sql = "SELECT " + KOLOM_SELECT + " FROM aset WHERE kode = ?";
        try (Connection conn = sumberKoneksi.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapBaris(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset dengan kode " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        String sql = "SELECT " + KOLOM_SELECT + " FROM aset ORDER BY kode";
        List<Aset> hasil = new ArrayList<>();
        try (Connection conn = sumberKoneksi.get();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapBaris(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil semua data aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        String sql = "UPDATE aset SET nama = ?, jenis = ?, status = ?, kondisi = ?, "
                + "kapasitas = ?, spesifikasi = ?, nomor_inventaris = ?, laboratorium = ?, tingkat_risiko = ? "
                + "WHERE kode = ?";
        try (Connection conn = sumberKoneksi.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getJenis().name());
            ps.setString(3, aset.getStatus().name());
            ps.setString(4, aset.getKondisi().name());
            isiAtributKhusus(ps, aset, 5);
            ps.setString(10, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset dengan kode " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        if (kode == null) {
            return false;
        }
        String sql = "DELETE FROM aset WHERE kode = ?";
        try (Connection conn = sumberKoneksi.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset dengan kode " + kode, e);
        }
    }

    private static void isiAtributKhusus(PreparedStatement ps, Aset aset, int startIdx) throws SQLException {
        ps.setNull(startIdx, Types.INTEGER);
        ps.setNull(startIdx + 1, Types.VARCHAR);
        ps.setNull(startIdx + 2, Types.VARCHAR);
        ps.setNull(startIdx + 3, Types.VARCHAR);
        ps.setNull(startIdx + 4, Types.VARCHAR);

        if (aset instanceof Ruang ruang) {
            ps.setInt(startIdx, ruang.getKapasitas());
        } else if (aset instanceof Laptop laptop) {
            ps.setString(startIdx + 1, laptop.getSpesifikasi());
            ps.setString(startIdx + 2, laptop.getNomorInventaris());
        } else if (aset instanceof AlatLab alatLab) {
            ps.setString(startIdx + 3, alatLab.getLaboratorium());
            ps.setString(startIdx + 4, alatLab.getTingkatRisiko().name());
        }
    }

    private static Aset mapBaris(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        StatusAset status = StatusAset.valueOf(rs.getString("status"));
        Kondisi kondisi = Kondisi.valueOf(rs.getString("kondisi"));

        Aset aset = switch (jenis) {
            case RUANG -> AsetFactory.buat(jenis, kode, nama, String.valueOf(rs.getInt("kapasitas")));
            case LAPTOP -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("spesifikasi"), rs.getString("nomor_inventaris"));
            case ALAT_LAB -> AsetFactory.buat(jenis, kode, nama,
                    rs.getString("laboratorium"), rs.getString("tingkat_risiko"));
        };
        aset.setStatus(status);
        aset.setKondisi(kondisi);
        return aset;
    }
}
