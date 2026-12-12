package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class KeputusanMinggu09Test {

    private static LocalDateTime jam(int h) {
        return LocalDateTime.of(2026, 3, 2, h, 0);
    }

    @Test
    void ditolakDanDibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam p1 = new Peminjam("P1", "Budi");
        Peminjam p2 = new Peminjam("P2", "Ani");
        Ruang ruang = new Ruang("R-1", "Ruang 1", 20);

        Peminjaman ditolak = new Peminjaman("1", p1, ruang, jam(9), jam(11));
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman dibatalkan = new Peminjaman("2", p1, ruang, jam(13), jam(15));
        dibatalkan.ubahStatus(StatusPeminjaman.DISETUJUI);
        dibatalkan.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(dibatalkan);

        assertThat(jadwal.bentrok(new Peminjaman("3", p2, ruang, jam(9), jam(11)))).isFalse();
        assertThatCode(() -> jadwal.ajukan(new Peminjaman("4", p2, ruang, jam(13), jam(15))))
                .doesNotThrowAnyException();
    }

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = new Peminjam("P1", "Budi");

        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = new Peminjaman("k" + i, budi, new Laptop("L-" + i, "Laptop " + i, "i5", "INV-" + i), jam(8), jam(9));
            jadwal.tambah(p); // status masih DIAJUKAN
        }

        Peminjaman baru = new Peminjaman("k-baru", budi, new Laptop("L-BARU", "Laptop Baru", "i5", "INV-BARU"), jam(8), jam(9));
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }
}
