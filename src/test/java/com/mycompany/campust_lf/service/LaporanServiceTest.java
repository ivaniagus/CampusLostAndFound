package com.mycompany.campust_lf.service;

import com.mycompany.campust_lf.*;
import com.mycompany.campust_lf.repository.LaporanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class LaporanServiceTest {
    @TempDir Path tempDir;

    private LaporanService createService() throws IOException {
        return new LaporanService(new LaporanRepository(tempDir.resolve("laporan.dat").toString()));
    }

    @Test
    void addLostCreatesIdAndPersistsReport() throws IOException {
        LaporanService service = createService();
        BarangHilang result = service.addLost("Dompet", "Aksesoris", "Hitam", "Gedung A", "Senin",
                "Budi", "081234567890", "budi@example.com");
        assertEquals("HL-001", result.getIdBarang());
        assertEquals(1, service.getByType(BarangHilang.class).size());
        assertEquals(1, new LaporanService(new LaporanRepository(tempDir.resolve("laporan.dat").toString())).getAll().size());
    }

    @Test
    void addFoundAcceptsBoundaryAndValidOption() throws IOException {
        LaporanService service = createService();
        BarangDitemukan result = service.addFound("Kunci", "Kunci", "Biru", "Kantin", "Selasa", "Ani", "POS");
        assertEquals("TM-001", result.getIdBarang());
        assertTrue(service.isActive(result));
    }

    @Test
    void invalidPhoneThrowsException() throws IOException {
        LaporanService service = createService();
        assertThrows(IllegalArgumentException.class, () -> service.addLost("Dompet", "Aksesoris", "Hitam",
                "Gedung A", "Senin", "Budi", "123", "budi@example.com"));
    }

    @Test
    void blankRequiredFieldThrowsException() throws IOException {
        LaporanService service = createService();
        assertThrows(IllegalArgumentException.class, () -> service.addFound(" ", "Kunci", "Biru",
                "Kantin", "Selasa", "Ani", "POS"));
    }

    @Test
    void updateStatusRejectsWrongStatusForReportType() throws IOException {
        LaporanService service = createService();
        BarangHilang report = service.addLost("Dompet", "Aksesoris", "Hitam", "Gedung A", "Senin",
                "Budi", "081234567890", "budi@example.com");
        assertThrows(IllegalArgumentException.class,
                () -> service.updateStatus(report.getIdBarang(), LaporanService.STATUS_TEMUAN_SELESAI));
    }

    @Test
    void updateStatusMarksLostReportAsCompleted() throws IOException {
        LaporanService service = createService();
        BarangHilang report = service.addLost("Dompet", "Aksesoris", "Hitam", "Gedung A", "Senin",
                "Budi", "081234567890", "budi@example.com");
        service.updateStatus(report.getIdBarang(), LaporanService.STATUS_HILANG_SELESAI);
        assertFalse(service.isActive(report));
    }
}
