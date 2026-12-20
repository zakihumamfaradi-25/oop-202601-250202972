package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class AturanMahasiswaTest {

    private static LocalDateTime jam(int h) {
        return LocalDateTime.of(2026, 3, 2, h, 0);
    }

    @Test
    void factoryMembuatSemuaJenisAsetDenganValid() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-10", "Aula", "50");
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-10", "ThinkPad", "i7/16GB", "INV-10");
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-10", "Mikroskop", "Lab Biologi", "sedang");

        assertThat(ruang).isInstanceOf(Ruang.class);
        assertThat(((Ruang) ruang).getKapasitas()).isEqualTo(50);
        assertThat(laptop).isInstanceOf(Laptop.class);
        assertThat(((Laptop) laptop).getSpesifikasi()).isEqualTo("i7/16GB");
        assertThat(alat).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) alat).getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
    }

    @Test
    void factoryMenolakAtributSalahJumlahAtauFormat() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "bukan-angka"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", "EKSTREM"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMendukungPergantianStrategi() {
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5/8GB", "INV-1");
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());
        LayananDenda kustom = new LayananDenda((a, h) -> 10_000L * h);

        assertThat(flat.hitung(laptop, 3)).isEqualTo(laptop.hitungDenda(3));
        assertThat(progresif.hitung(laptop, 30)).isGreaterThan(flat.hitung(laptop, 30));
        assertThat(kustom.hitung(laptop, 2)).isEqualTo(20_000L);
    }

    @Test
    void dendaProgresifNolDiHariKeNolDanSamaDenganFlatDiHariPertama() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-2", "Ruang Rapat", "15");
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());

        assertThat(progresif.hitung(ruang, 0)).isZero();
        assertThat(progresif.hitung(ruang, 1)).isEqualTo(flat.hitung(ruang, 1));
    }

    @Test
    void asetRusakBeratAtauStatusRusakTidakBisaDipinjam() {
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-3", "Lab Komputer", "30");
        assertThat(ruang.bisaDipinjam()).isTrue();

        ruang.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(ruang.bisaDipinjam()).isFalse();

        ruang.setKondisi(Kondisi.BAIK);
        ruang.setStatus(StatusAset.RUSAK);
        assertThat(ruang.bisaDipinjam()).isFalse();
    }

    @Test
    void peminjamSamaBolehMeminjamAsetSamaDuaKaliDiHariSamaJikaTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam ani = new Peminjam("P-ANI", "Ani");
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-4", "Ruang Diskusi", "12");

        jadwal.ajukan(new Peminjaman("1", ani, ruang, jam(8), jam(10)));
        assertThatCode(() -> jadwal.ajukan(new Peminjaman("2", ani, ruang, jam(10), jam(12))))
                .doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void alurStatusPeminjamanLengkapSampaiDikembalikan() {
        Peminjam budi = new Peminjam("P-BUDI", "Budi");
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-2", "Osiloskop", "Lab Elektro", "TINGGI");
        Peminjaman p = new Peminjaman("PJM-1", budi, alat, jam(9), jam(11));

        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        p.ubahStatus(StatusPeminjaman.TERLAMBAT);
        p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);

        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIKEMBALIKAN);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIPINJAM))
                .isInstanceOf(StatusTidakSahException.class);
    }

    @Test
    void tarifDendaSesuaiVarianAktif() {
        long tarifDasar = Varian.aktif().dendaPerHari;
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-5", "Ruang", "10");
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-5", "Laptop", "i5", "INV-5");
        Aset alat = AsetFactory.buat(JenisAset.ALAT_LAB, "T-5", "Alat", "Lab", "RENDAH");

        assertThat(ruang.hitungDenda(2)).isEqualTo(2L * 1 * tarifDasar);
        assertThat(laptop.hitungDenda(2)).isEqualTo(2L * 2 * tarifDasar);
        assertThat(alat.hitungDenda(2)).isEqualTo(2L * 4 * tarifDasar);
    }
}
