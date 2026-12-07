package com.mycompany.campust_lf.view;

import com.mycompany.campust_lf.*;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import com.mycompany.campust_lf.controller.LaporanController;
import com.mycompany.campust_lf.repository.LaporanRepository;
import com.mycompany.campust_lf.service.LaporanService;

public class CampusLostFoundView extends Application {

    // File data untuk persistensi
    private static final String DATA_FILE = "laporan_data.dat";

    // Controller menjadi satu-satunya akses View ke logika aplikasi.
    private LaporanController controller;

    // Stylesheet (opsional, aplikasi tetap jalan jika file tidak ditemukan)
    private URL cssUrl;

    // Komponen Input Barang Hilang
    private TextField txtNamaHilang, txtCiriHilang;
    private TextField txtLokasiHilang, txtWaktuHilang, txtPelapor, txtNoTelp, txtEmail;
    private ComboBox<String> cmbKategoriHilang;
    private TextField txtKategoriCustomHilang;
    private Button btnSimpanHilang, btnResetHilang;

    // Komponen Input Barang Temuan
    private TextField txtNamaTemuan, txtCiriTemuan;
    private TextField txtLokasiTemuan, txtWaktuTemuan, txtPenemu;
    private ComboBox<String> cmbKategoriTemuan;
    private TextField txtKategoriCustomTemuan;
    private ComboBox<String> cmbOpsiTitip;
    private Button btnSimpanTemuan, btnResetTemuan;

    // Panel detail laporan (terpisah per jenis laporan)
    private TextArea areaHilang, areaTemuan;
    private Label lblJumlahHilang, lblJumlahTemuan;

    // Kontrol ubah status (per jenis laporan)
    private ComboBox<Barang> cmbStatusHilang, cmbStatusTemuan;
    private Button btnStatusHilang, btnStatusTemuan;

    // Statistik di header
    private Label lblStatHilang, lblStatTemuan;

    private static final List<String> KATEGORI_OPSI = List.of(
            "Dokumen", "Elektronik", "Aksesoris", "Pakaian",
            "Perlengkapan", "Kunci", "Lainnya..."
    );

    /** Menyiapkan tampilan utama aplikasi JavaFX.
     * @param stage jendela utama aplikasi
     */
    @Override
    public void start(Stage stage) {
        cssUrl = CampusLostFoundView.class.getResource("../style.css");
        try {
            controller = new LaporanController(new LaporanService(new LaporanRepository(DATA_FILE)));
        } catch (java.io.IOException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Memuat Data",
                    ex.getMessage() + "\nAplikasi akan memakai file pemulihan laporan_data_recovery.dat agar data lama tidak tertimpa.");
            controller = new LaporanController(createRecoveryService());
        }

        // 1. Header
        Label lblJudul = new Label("SmartLiving: CampusLost & Found");
        lblJudul.getStyleClass().add("app-title");
        Label lblSubjudul = new Label("Sistem Pelaporan Barang Hilang & Temuan Kampus");
        lblSubjudul.getStyleClass().add("app-subtitle");
        VBox judulBox = new VBox(2, lblJudul, lblSubjudul);

        lblStatHilang = new Label();
        lblStatHilang.getStyleClass().addAll("stat-chip", "stat-hilang");
        lblStatTemuan = new Label();
        lblStatTemuan.getStyleClass().addAll("stat-chip", "stat-temuan");
        VBox statBox = new VBox(6, lblStatHilang, lblStatTemuan);
        statBox.setAlignment(Pos.CENTER_RIGHT);

        Region spacerHeader = new Region();
        HBox.setHgrow(spacerHeader, Priority.ALWAYS);
        HBox headerBox = new HBox(12, judulBox, spacerHeader, statBox);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.getStyleClass().add("header");

        // 2. Panel kiri (form) + kanan (detail laporan) untuk masing-masing jenis laporan
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        VBox formHilang = buatFormBarangHilang();
        VBox formTemuan = buatFormBarangTemuan();

        VBox panelHilang = buatPanelLaporan(true);
        VBox panelTemuan = buatPanelLaporan(false);

        Tab tabHilang = new Tab("Barang Hilang", buatHalamanTab(formHilang, panelHilang));
        Tab tabTemuan = new Tab("Barang Temuan", buatHalamanTab(formTemuan, panelTemuan));
        tabPane.getTabs().addAll(tabHilang, tabTemuan);

        // 3. Pasang event handler; data telah dimuat oleh service

        setupEventHandlers();

        // 4. Tampilkan data yang sudah dimuat
        refreshTampilan();

        // 5. Root Layout
        VBox root = new VBox(14, headerBox, tabPane);
        root.setPadding(new Insets(16));
        root.getStyleClass().add("root-pane");

        Scene scene = new Scene(root, 1120, 720);
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        stage.setTitle("SmartLiving - CampusLost & Found");
        stage.setMinWidth(980);
        stage.setMinHeight(660);
        stage.setScene(scene);
        stage.show();
    }

    // ===== LAYOUT =====

    private HBox buatHalamanTab(VBox form, VBox panelLaporan) {
        form.setMinWidth(400);
        form.setPrefWidth(420);
        form.setMaxWidth(440);
        HBox.setHgrow(panelLaporan, Priority.ALWAYS);
        HBox halaman = new HBox(16, form, panelLaporan);
        halaman.setPadding(new Insets(16, 0, 0, 0));
        return halaman;
    }

    /**
     * Panel detail laporan + kontrol ubah status (satu baris kecil di atas area output).
     * untukHilang = true  -> laporan kehilangan, tombol "Tandai Sudah Ditemukan"
     * untukHilang = false -> laporan temuan,     tombol "Tandai Sudah Diklaim"
     */
    private VBox buatPanelLaporan(boolean untukHilang) {
        Label lblJudul = new Label(untukHilang
                ? "Detail Laporan Kehilangan" : "Detail Laporan Temuan");
        lblJudul.getStyleClass().add("card-title");

        Label lblJumlah = new Label("0 laporan");
        lblJumlah.getStyleClass().add("count-badge");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox barJudul = new HBox(8, lblJudul, spacer, lblJumlah);
        barJudul.setAlignment(Pos.CENTER_LEFT);

        // Baris kontrol ubah status
        Label lblUbah = new Label("Ubah status:");
        lblUbah.getStyleClass().add("field-label");

        ComboBox<Barang> cmbStatus = new ComboBox<>();
        cmbStatus.setPromptText("Pilih ID laporan aktif");
        cmbStatus.setMaxWidth(Double.MAX_VALUE);
        cmbStatus.setConverter(new StringConverter<Barang>() {
            @Override
            public String toString(Barang b) {
                return b == null ? "" : b.getIdBarang() + "  -  " + b.getNamaBarang();
            }

            @Override
            public Barang fromString(String s) {
                return null;
            }
        });
        HBox.setHgrow(cmbStatus, Priority.ALWAYS);

        Button btnStatus = new Button(untukHilang ? "Tandai Sudah Ditemukan" : "Tandai Sudah Diklaim");
        btnStatus.getStyleClass().add("btn-accent");
        btnStatus.disableProperty().bind(cmbStatus.valueProperty().isNull());

        HBox barKontrol = new HBox(10, lblUbah, cmbStatus, btnStatus);
        barKontrol.setAlignment(Pos.CENTER_LEFT);
        barKontrol.getStyleClass().add("control-bar");

        TextArea area = new TextArea();
        area.setEditable(false);
        area.setWrapText(false);
        area.getStyleClass().add("output-area");
        area.setPromptText(untukHilang
                ? "Laporan kehilangan yang tersimpan akan muncul di sini..."
                : "Laporan barang temuan yang tersimpan akan muncul di sini...");
        VBox.setVgrow(area, Priority.ALWAYS);

        if (untukHilang) {
            cmbStatusHilang = cmbStatus;
            btnStatusHilang = btnStatus;
            areaHilang = area;
            lblJumlahHilang = lblJumlah;
        } else {
            cmbStatusTemuan = cmbStatus;
            btnStatusTemuan = btnStatus;
            areaTemuan = area;
            lblJumlahTemuan = lblJumlah;
        }

        VBox card = new VBox(12, barJudul, barKontrol, area);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buatFormBarangHilang() {
        GridPane grid = buatGridDasar();

        txtNamaHilang = new TextField();
        txtNamaHilang.setPromptText("Contoh: KTM / Dompet / Tumbler");
        cmbKategoriHilang = new ComboBox<>();
        txtKategoriCustomHilang = new TextField();
        VBox kategoriHilangBox = buatKategoriComboBox(cmbKategoriHilang, txtKategoriCustomHilang);
        txtCiriHilang = new TextField();
        txtCiriHilang.setPromptText("Contoh: Warna hitam, stiker Unila");
        txtLokasiHilang = new TextField();
        txtLokasiHilang.setPromptText("Contoh: Gedung Ilmu Komputer Lt. 2");
        txtWaktuHilang = new TextField();
        txtWaktuHilang.setPromptText("Contoh: 18 Nov 2026, 10:00 WIB");
        txtPelapor = new TextField();
        txtPelapor.setPromptText("Nama lengkap pelapor");
        txtNoTelp = new TextField();
        txtNoTelp.setPromptText("Contoh: 081234567890");
        txtEmail = new TextField();
        txtEmail.setPromptText("Contoh: mahasiswa@students.unila.ac.id");

        tambahBarisGrid(grid, 0, "Nama Barang", txtNamaHilang);
        tambahBarisGrid(grid, 1, "Kategori", kategoriHilangBox);
        tambahBarisGrid(grid, 2, "Ciri-ciri Khusus", txtCiriHilang);
        tambahBarisGrid(grid, 3, "Lokasi Hilang", txtLokasiHilang);
        tambahBarisGrid(grid, 4, "Waktu Hilang", txtWaktuHilang);
        tambahBarisGrid(grid, 5, "Nama Pelapor", txtPelapor);
        tambahBarisGrid(grid, 6, "No. Telepon", txtNoTelp);
        tambahBarisGrid(grid, 7, "Email", txtEmail);

        btnSimpanHilang = new Button("Simpan Laporan Hilang");
        btnSimpanHilang.getStyleClass().add("btn-primary");
        btnResetHilang = new Button("Reset");
        btnResetHilang.getStyleClass().add("btn-ghost");

        return buatKartuForm("Form Laporan Kehilangan", grid, btnResetHilang, btnSimpanHilang);
    }

    private VBox buatFormBarangTemuan() {
        GridPane grid = buatGridDasar();

        txtNamaTemuan = new TextField();
        txtNamaTemuan.setPromptText("Contoh: Kunci Motor / Flashdisk");
        cmbKategoriTemuan = new ComboBox<>();
        txtKategoriCustomTemuan = new TextField();
        VBox kategoriTemuanBox = buatKategoriComboBox(cmbKategoriTemuan, txtKategoriCustomTemuan);
        txtCiriTemuan = new TextField();
        txtCiriTemuan.setPromptText("Contoh: Gantungan kunci biru");
        txtLokasiTemuan = new TextField();
        txtLokasiTemuan.setPromptText("Contoh: Kantin FMIPA");
        txtWaktuTemuan = new TextField();
        txtWaktuTemuan.setPromptText("Contoh: 18 Nov 2026, 13:30 WIB");
        txtPenemu = new TextField();
        txtPenemu.setPromptText("Nama lengkap penemu");

        cmbOpsiTitip = new ComboBox<>();
        cmbOpsiTitip.getItems().addAll("POS", "BAWA SENDIRI");
        cmbOpsiTitip.setValue("POS");
        cmbOpsiTitip.setMaxWidth(Double.MAX_VALUE);

        tambahBarisGrid(grid, 0, "Nama Barang", txtNamaTemuan);
        tambahBarisGrid(grid, 1, "Kategori", kategoriTemuanBox);
        tambahBarisGrid(grid, 2, "Ciri-ciri Khusus", txtCiriTemuan);
        tambahBarisGrid(grid, 3, "Lokasi Temuan", txtLokasiTemuan);
        tambahBarisGrid(grid, 4, "Waktu Temuan", txtWaktuTemuan);
        tambahBarisGrid(grid, 5, "Nama Penemu", txtPenemu);
        tambahBarisGrid(grid, 6, "Opsi Titip", cmbOpsiTitip);

        btnSimpanTemuan = new Button("Simpan Laporan Temuan");
        btnSimpanTemuan.getStyleClass().add("btn-success");
        btnResetTemuan = new Button("Reset");
        btnResetTemuan.getStyleClass().add("btn-ghost");

        return buatKartuForm("Form Laporan Barang Temuan", grid, btnResetTemuan, btnSimpanTemuan);
    }

    private VBox buatKartuForm(String judul, GridPane grid, Button btnReset, Button btnSimpan) {
        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("card-title");

        HBox buttonBox = new HBox(10, btnReset, btnSimpan);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        VBox kartu = new VBox(14, lblJudul, grid, buttonBox);
        kartu.getStyleClass().add("card");
        return kartu;
    }

    private GridPane buatGridDasar() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        ColumnConstraints colLabel = new ColumnConstraints();
        colLabel.setMinWidth(110);
        colLabel.setPrefWidth(110);
        ColumnConstraints colInput = new ColumnConstraints();
        colInput.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(colLabel, colInput);
        return grid;
    }

    private void tambahBarisGrid(GridPane grid, int baris, String teksLabel, Node inputNode) {
        Label label = new Label(teksLabel);
        label.getStyleClass().add("field-label");
        GridPane.setValignment(label, javafx.geometry.VPos.TOP);
        GridPane.setMargin(label, new Insets(7, 0, 0, 0));
        grid.add(label, 0, baris);
        grid.add(inputNode, 1, baris);
    }

    private VBox buatKategoriComboBox(ComboBox<String> cmbKategori, TextField txtCustom) {
        cmbKategori.getItems().addAll(KATEGORI_OPSI);
        cmbKategori.setValue(KATEGORI_OPSI.get(0));
        cmbKategori.setMaxWidth(Double.MAX_VALUE);

        txtCustom.setPromptText("Tulis kategori sendiri...");
        txtCustom.setManaged(false);
        txtCustom.setVisible(false);
        txtCustom.setMaxWidth(Double.MAX_VALUE);

        cmbKategori.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isLainnya = "Lainnya...".equals(newVal);
            txtCustom.setManaged(isLainnya);
            txtCustom.setVisible(isLainnya);
            if (!isLainnya) txtCustom.clear();
        });

        return new VBox(6, cmbKategori, txtCustom);
    }

    // ===== EVENT HANDLER =====

    private void setupEventHandlers() {
        btnSimpanHilang.setOnAction(event -> {
            try {
                BarangHilang report = controller.addLost(
                        txtNamaHilang.getText(), getKategoriValue(cmbKategoriHilang, txtKategoriCustomHilang),
                        txtCiriHilang.getText(), txtLokasiHilang.getText(), txtWaktuHilang.getText(),
                        txtPelapor.getText(), txtNoTelp.getText(), txtEmail.getText());
                refreshTampilan();
                resetFormHilang();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Berhasil Disimpan",
                        "Laporan barang hilang '" + report.getNamaBarang() + "' (ID: " + report.getIdBarang() + ") berhasil disimpan!");
            } catch (IllegalArgumentException ex) {
                tampilkanAlert(Alert.AlertType.WARNING, "Input Tidak Valid", ex.getMessage());
            } catch (java.io.IOException ex) {
                tampilkanAlert(Alert.AlertType.ERROR, "Gagal Menyimpan", "Data tidak dapat disimpan: " + ex.getMessage());
            }
        });
        btnResetHilang.setOnAction(event -> resetFormHilang());

        btnSimpanTemuan.setOnAction(event -> {
            try {
                BarangDitemukan report = controller.addFound(
                        txtNamaTemuan.getText(), getKategoriValue(cmbKategoriTemuan, txtKategoriCustomTemuan),
                        txtCiriTemuan.getText(), txtLokasiTemuan.getText(), txtWaktuTemuan.getText(),
                        txtPenemu.getText(), cmbOpsiTitip.getValue());
                refreshTampilan();
                resetFormTemuan();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Berhasil Disimpan",
                        "Laporan barang temuan '" + report.getNamaBarang() + "' (ID: " + report.getIdBarang() + ") berhasil disimpan!");
            } catch (IllegalArgumentException ex) {
                tampilkanAlert(Alert.AlertType.WARNING, "Input Tidak Valid", ex.getMessage());
            } catch (java.io.IOException ex) {
                tampilkanAlert(Alert.AlertType.ERROR, "Gagal Menyimpan", "Data tidak dapat disimpan: " + ex.getMessage());
            }
        });
        btnResetTemuan.setOnAction(event -> resetFormTemuan());
        btnStatusHilang.setOnAction(event -> ubahStatus(cmbStatusHilang, LaporanService.STATUS_HILANG_SELESAI,
                "Tandai laporan kehilangan sebagai SUDAH DITEMUKAN?"));
        btnStatusTemuan.setOnAction(event -> ubahStatus(cmbStatusTemuan, LaporanService.STATUS_TEMUAN_SELESAI,
                "Tandai barang temuan sebagai SUDAH DIKLAIM?"));
    }

    private void ubahStatus(ComboBox<Barang> cmb, String statusBaru, String pertanyaan) {
        Barang dipilih = cmb.getValue();
        if (dipilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Belum Memilih Laporan",
                    "Pilih ID laporan terlebih dahulu!");
            return;
        }

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Ubah Status");
        konfirmasi.setHeaderText(dipilih.getIdBarang() + " - " + dipilih.getNamaBarang());
        konfirmasi.setContentText(pertanyaan);
        terapkanGayaDialog(konfirmasi);
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isEmpty() || hasil.get() != ButtonType.OK) {
            return;
        }

        try {
            controller.updateStatus(dipilih.getIdBarang(), statusBaru);
            refreshTampilan();
            tampilkanAlert(Alert.AlertType.INFORMATION, "Status Diperbarui",
                    "Status laporan " + dipilih.getIdBarang() + " sekarang: " + statusBaru);
        } catch (IllegalArgumentException ex) {
            tampilkanAlert(Alert.AlertType.WARNING, "Tidak Dapat Mengubah Status", ex.getMessage());
        } catch (java.io.IOException ex) {
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Menyimpan", ex.getMessage());
        }
    }

    // ===== TAMPILAN =====

    private void tampilkanAlert(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        terapkanGayaDialog(alert);
        alert.showAndWait();
    }

    private void terapkanGayaDialog(Alert alert) {
        if (cssUrl != null) {
            alert.getDialogPane().getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    private boolean isAktif(Barang barang) { return controller.isActive(barang); }

    private <T extends Barang> List<T> ambilLaporan(Class<T> jenis) {
        return controller.getByType(jenis);
    }

    /** Memperbarui area detail (dipisah per jenis), pilihan ID, dan statistik header. */
    private void refreshTampilan() {
        List<BarangHilang> hilang = ambilLaporan(BarangHilang.class);
        List<BarangDitemukan> temuan = ambilLaporan(BarangDitemukan.class);

        isiArea(areaHilang, lblJumlahHilang, hilang);
        isiArea(areaTemuan, lblJumlahTemuan, temuan);

        isiPilihanId(cmbStatusHilang, hilang);
        isiPilihanId(cmbStatusTemuan, temuan);

        long hilangAktif = hilang.stream().filter(this::isAktif).count();
        long temuanAktif = temuan.stream().filter(this::isAktif).count();
        lblStatHilang.setText("Hilang aktif: " + hilangAktif + " / " + hilang.size());
        lblStatTemuan.setText("Temuan tersedia: " + temuanAktif + " / " + temuan.size());
    }

    private void isiArea(TextArea area, Label lblJumlah, List<? extends Barang> data) {
        lblJumlah.setText(data.size() + " laporan");
        StringBuilder sb = new StringBuilder();
        // Laporan terbaru ditampilkan paling atas
        for (int i = data.size() - 1; i >= 0; i--) {
            sb.append(data.get(i).getDetailInfo()).append("\n");
        }
        area.setText(sb.toString());
        area.positionCaret(0);
    }

    private void isiPilihanId(ComboBox<Barang> cmb, List<? extends Barang> data) {
        List<Barang> aktif = new ArrayList<>();
        for (int i = data.size() - 1; i >= 0; i--) {
            if (isAktif(data.get(i))) aktif.add(data.get(i));
        }
        cmb.getItems().setAll(aktif);
        cmb.setValue(null);
        cmb.setDisable(aktif.isEmpty());
        cmb.setPromptText(aktif.isEmpty() ? "Tidak ada laporan aktif" : "Pilih ID laporan aktif");
    }

    private void resetFormHilang() {
        txtNamaHilang.clear();
        resetKategori(cmbKategoriHilang, txtKategoriCustomHilang);
        txtCiriHilang.clear();
        txtLokasiHilang.clear();
        txtWaktuHilang.clear();
        txtPelapor.clear();
        txtNoTelp.clear();
        txtEmail.clear();
    }

    private void resetFormTemuan() {
        txtNamaTemuan.clear();
        resetKategori(cmbKategoriTemuan, txtKategoriCustomTemuan);
        txtCiriTemuan.clear();
        txtLokasiTemuan.clear();
        txtWaktuTemuan.clear();
        txtPenemu.clear();
        cmbOpsiTitip.setValue("POS");
    }

    private void resetKategori(ComboBox<String> cmbKategori, TextField txtCustom) {
        cmbKategori.setValue(KATEGORI_OPSI.get(0));
        txtCustom.clear();
        txtCustom.setManaged(false);
        txtCustom.setVisible(false);
    }

    private String getKategoriValue(ComboBox<String> cmbKategori, TextField txtCustom) {
        String selected = cmbKategori.getValue();
        if ("Lainnya...".equals(selected)) {
            return txtCustom.getText().trim().isEmpty() ? "Lainnya" : txtCustom.getText().trim();
        }
        return selected != null ? selected : "";
    }

    private LaporanService createRecoveryService() {
        try { return new LaporanService(new LaporanRepository("laporan_data_recovery.dat")); }
        catch (java.io.IOException ex) { throw new IllegalStateException("Tidak dapat menginisialisasi penyimpanan laporan.", ex); }
    }

    /** Titik masuk aplikasi JavaFX. @param args argumen aplikasi */
    public static void main(String[] args) {
        launch(args);
    }
}
