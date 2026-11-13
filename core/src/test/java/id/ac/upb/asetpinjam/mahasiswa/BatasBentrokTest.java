package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.Test;

/**
 * Pengujian batas waktu bentrok peminjaman aset (Minggu 7).
 * Keputusan A-01: peminjaman yang selesai tepat saat peminjaman lain mulai dianggap TIDAK bentrok
 * berdasarkan prinsip interval setengah terbuka [mulai, selesai).
 */
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulai() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        jadwal.tambah(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 11, 13);

        // Keputusan A-01: Waktu selesai yang sama persis dengan waktu mulai dianggap TIDAK bentrok
        assertThat(jadwal.bentrok(baru)).isFalse();
    }
}
