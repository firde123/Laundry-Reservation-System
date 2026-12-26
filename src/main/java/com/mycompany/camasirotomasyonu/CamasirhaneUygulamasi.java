package com.mycompany.camasirotomasyonu;
import com.mycompany.camasirotomasyonu.CamasirMakinesi;
import com.mycompany.camasirotomasyonu.DosyaRezervasyonServisi;
import com.mycompany.camasirotomasyonu.IRezervasyonServisi;
import com.mycompany.camasirotomasyonu.KurutmaMakinesi;
import com.mycompany.camasirotomasyonu.Makine;
import com.mycompany.camasirotomasyonu.Rezervasyon;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class CamasirhaneUygulamasi extends Application {

    // GSB Kurumsal Renk Paleti
    private static final String GSB_KIRMIZI = "#B91C1C";
    private static final String GSB_KOYU_KIRMIZI = "#991B1B";
    private static final String GSB_LACIVERT = "#1E293B";
    private static final String ARKA_PLAN = "#F1F5F9";

    private final IRezervasyonServisi servis = new DosyaRezervasyonServisi();
    private final List<Makine> makineler = new ArrayList<>();

    // 08:00 - 17:00 arası kesintisiz saat dilimleri
    private final List<String> saatDilimleri = Arrays.asList(
            "08:00 - 09:00",
            "09:00 - 10:00",
            "10:00 - 11:00",
            "11:00 - 12:00",
            "12:00 - 13:00",
            "13:00 - 14:00",
            "14:00 - 15:00",
            "15:00 - 16:00",
            "16:00 - 17:00"
    );
    //ObservableList, içeriği değiştiğinde kendisine bağlı JavaFX bileşenlerine değişikliği bildirebilen bir listedir.

    private final ObservableList<Rezervasyon> tabloVerisi = FXCollections.observableArrayList();
// Rezervasyonları tablo halinde gösterir 
    private TableView<Rezervasyon> tablo;
    //ComboBox:Açılır Seçim kutusunu oluşturur 
    private ComboBox<Makine> cbMakine;
    private DatePicker dpTarih;
    private ComboBox<String> cbSaat;
private ComboBox<String> cbSure;
    private PasswordField txtTcNo;
    private TextField txtOgrAd, txtAra;
    private Label lblMakineDetay, lblToplamRandevu, lblTabloBaslik;
    private GridPane dolulukGrid;

    @Override
    public void start(Stage stage) {
        makineleriHazirla();

        BorderPane anaDuzen = new BorderPane();
        anaDuzen.setStyle("-fx-background-color: " + ARKA_PLAN + ";");
        anaDuzen.setTop(ustBaslikOlustur());

        TabPane sekmeler = new TabPane();
        //Kullanıcının sekmeleri kapatmasını engeller.
        sekmeler.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        sekmeler.setStyle("-fx-background-color: transparent;");

        //Birinci sekmenin iç düzeni
        BorderPane sekme1Duzen = new BorderPane();
        sekme1Duzen.setPadding(new Insets(16));
                        //Randevu bilgilerinin girildiği formu sol tarafa yerleştirir.
        sekme1Duzen.setLeft(solPanelOlustur());
        BorderPane.setMargin(sekme1Duzen.getLeft(), new Insets(0, 16, 0, 0));
        sekme1Duzen.setCenter(matrisPanelOlustur());
        Tab tabMatris = new Tab("Makine Doluluk & Randevu Al", sekme1Duzen);
//Matris dememizin sebebi, sekmede makinelerin ve saatlerin satır-sütun şeklinde gösterilmesidir.
        Tab tabListe = new Tab("Kayıtlı Randevular & İptal", listePanelOlustur());

        sekmeler.getTabs().addAll(tabMatris, tabListe);
        anaDuzen.setCenter(sekmeler);
        anaDuzen.setBottom(altBilgiOlustur());

        ekraniGuncelle();

        Scene sahne = new Scene(anaDuzen, 1280, 760);
        stage.setTitle("T.C. GENÇLİK VE SPOR BAKANLIĞI - Öğrenci Yurdu Çamaşırhane Otomasyonu");
        stage.setScene(sahne);
        stage.setMinWidth(1050);
        stage.setMinHeight(650);
        stage.show();
    }

    private void makineleriHazirla() {
        // 20 adet Çamaşır Makinesi (id: 1 - 20)
        for (int i = 1; i <= 20; i++) {
            int kapasite;

if (i <= 10) {
    kapasite = 9;
} else {
    kapasite = 12;
}
            makineler.add(new CamasirMakinesi(i, "Çamaşır #" + i, "Aktif", kapasite));
        }
        // 10 adet Kurutma Makinesi (id: 21 - 30)
      for (int i = 1; i <= 10; i++) {
    int kapasite;
    boolean isiPompali;

    if (i <= 5) {
        kapasite = 9;
    } else {
        kapasite = 12;
    }

    if (i % 2 == 1) {
        isiPompali = true;
    } else {
        isiPompali = false;
    }

    makineler.add(new KurutmaMakinesi(
        20 + i, "Kurutma #" + i, "Aktif", kapasite, isiPompali
    ));
}
    }

    private VBox ustBaslikOlustur() {
        VBox disKutu = new VBox();

        HBox header = new HBox(18);
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: linear-gradient(to right, " + GSB_KIRMIZI + ", " + GSB_KOYU_KIRMIZI + ");");

        VBox logoKutusu = new VBox(2);
        logoKutusu.setAlignment(Pos.CENTER);
        logoKutusu.setPadding(new Insets(8, 12, 8, 12));
        logoKutusu.setStyle("-fx-border-color: rgba(255,255,255,0.6); -fx-border-width: 1.5; -fx-border-radius: 8;");
        Label lblKurum = new Label("T.C. GSB");
        lblKurum.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblKurum.setStyle("-fx-text-fill: white;");
        Label lblKyk = new Label("KYK YURT");
        lblKyk.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9));
        lblKyk.setStyle("-fx-text-fill: #FECACA;");
        logoKutusu.getChildren().addAll(lblKurum, lblKyk);

        VBox baslikKutusu = new VBox(3);
        Label lblBaslik = new Label("GSB ÖĞRENCİ YURDU ÇAMAŞIRHANE OTOMASYONU");
        lblBaslik.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        lblBaslik.setStyle("-fx-text-fill: white;");

        Label lblAlt = new Label("20 Çamaşır + 10 Kurutma  •  08:00 - 17:00 Kesintisiz  •  Sınırsız Randevu");
        lblAlt.setFont(Font.font("Segoe UI", 12));
        lblAlt.setStyle("-fx-text-fill: #FEE2E2;");
        baslikKutusu.getChildren().addAll(lblBaslik, lblAlt);

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        lblToplamRandevu = new Label("Toplam Randevu: 0");
        lblToplamRandevu.setStyle("-fx-background-color: rgba(0,0,0,0.28); -fx-text-fill: white; " +
                "-fx-padding: 8 16; -fx-background-radius: 16; -fx-font-weight: bold; " +
                "-fx-border-color: rgba(255,255,255,0.35); -fx-border-radius: 16;");

        header.getChildren().addAll(logoKutusu, baslikKutusu, bosluk, lblToplamRandevu);

        Region altSerit = new Region();
        altSerit.setPrefHeight(4);
        altSerit.setStyle("-fx-background-color: " + GSB_LACIVERT + ";");

        disKutu.getChildren().addAll(header, altSerit);
        return disKutu;
    }

    private VBox solPanelOlustur() {
        VBox panel = new VBox(9);
        panel.setPadding(new Insets(18));
        panel.setPrefWidth(310);
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                "-fx-border-color: " + GSB_LACIVERT + "; -fx-border-width: 2; -fx-border-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        Label lblFormBaslik = new Label("Randevu Bilgileri");
        lblFormBaslik.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblFormBaslik.setStyle("-fx-text-fill: " + GSB_KIRMIZI + ";");

        dpTarih = new DatePicker(LocalDate.now());
        dpTarih.setMaxWidth(Double.MAX_VALUE);

        // Takvimde geçmiş günleri gri ve tıklanamaz göster
        dpTarih.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #94A3B8;");
                }
            }
        });

        // Kullanıcı elle geçmiş tarih yazıp seçerse anında uyarı ver
        dpTarih.setOnAction(e -> {
            LocalDate secilen = dpTarih.getValue();
            if (secilen != null && secilen.isBefore(LocalDate.now())) {
                uyariGoster(Alert.AlertType.WARNING, "Geçersiz Tarih",
                        "Geçmiş bir tarih seçemezsiniz! Lütfen bugün veya sonraki bir tarihi seçin.");
                dpTarih.setValue(LocalDate.now());
            }
            matrisiOlustur();
        });

        txtTcNo = new PasswordField();
        txtTcNo.setPromptText("11 haneli T.C. Kimlik No (gizli)");

        txtOgrAd = new TextField();

        //FXCollections.observableArrayList(): Listeyi JavaFX'in kullanabileceği gözlemlenebilir listeye dönüştürür. 
        cbMakine = new ComboBox<>(FXCollections.observableArrayList(makineler));
        cbMakine.setMaxWidth(Double.MAX_VALUE);
        cbMakine.getSelectionModel().selectFirst();

        lblMakineDetay = new Label();
        lblMakineDetay.setWrapText(true);
        lblMakineDetay.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 8; -fx-background-radius: 6; " +
                "-fx-border-color: #E2E8F0; -fx-border-radius: 6; -fx-text-fill: #334155; -fx-font-size: 11px;");
        makineDetayGuncelle(cbMakine.getValue());
        cbMakine.setOnAction(e -> makineDetayGuncelle(cbMakine.getValue()));

        cbSaat = new ComboBox<>(FXCollections.observableArrayList(saatDilimleri));
        cbSaat.setMaxWidth(Double.MAX_VALUE);
cbSaat.setPromptText("Saat seçiniz");
        cbSure = new ComboBox<>(FXCollections.observableArrayList(
                "15 dk",
                "30 dk",
                "45 dk",
                "60 dk (En fazla 1 saat)"
        ));
        cbSure.setMaxWidth(Double.MAX_VALUE);
cbSure.setPromptText("Süre seçiniz");
        Button btnKaydet = new Button("✓  Randevuyu Onayla");
        btnKaydet.setMaxWidth(Double.MAX_VALUE);
        btnKaydet.setPrefHeight(42);
        btnKaydet.setStyle("-fx-background-color: " + GSB_KIRMIZI + "; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 6; -fx-cursor: hand;");
        btnKaydet.setOnAction(e -> randevuKaydet());

        Label lblBilgi = new Label("İpucu: Sağdaki tablodan yeşil (BOŞ) bir kutuya tıklayarak makine ve saati hızlıca seçebilirsiniz. Geçmiş tarih ve saatlere randevu alınamaz.");
        lblBilgi.setWrapText(true);
        lblBilgi.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");

       panel.getChildren().addAll(
    lblFormBaslik,
    new Separator(),
    new Label("Tarih Seçin:"), dpTarih,
    new Label("T.C. Kimlik No:"), txtTcNo,
    new Label("Ad Soyad:"), txtOgrAd,
    new Label("Makine Seçimi:"), cbMakine,
    lblMakineDetay,
    new Label("Saat Dilimi:"), cbSaat,
    new Label("Kullanım Süresi (Maks 1 Saat):"), cbSure,
    btnKaydet,
    new Separator(),
    lblBilgi
);
return panel;
    }
//Şimdi sağ taraftaki makine doluluk panelini oluşturmaya başladık.
    private VBox matrisPanelOlustur() {
        VBox kutu = new VBox(14);
        kutu.setPadding(new Insets(18));
        kutu.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                "-fx-border-color: #CBD5E1; -fx-border-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);");

        HBox ustSatir = new HBox(12);
        ustSatir.setAlignment(Pos.CENTER_LEFT);

        lblTabloBaslik = new Label("Günlük Makine Doluluk / Boşluk Tablosu");
        lblTabloBaslik.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        lblTabloBaslik.setStyle("-fx-text-fill: " + GSB_LACIVERT + ";");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Label lblBos = new Label("  BOŞ (Tıkla Seç)  ");
        lblBos.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-font-weight: bold; " +
                "-fx-padding: 5 10; -fx-background-radius: 12; -fx-font-size: 11px;");

        Label lblDolu = new Label("  DOLU  ");
        lblDolu.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; " +
                "-fx-padding: 5 10; -fx-background-radius: 12; -fx-font-size: 11px;");

        Label lblGecti = new Label("  GEÇTİ  ");
        lblGecti.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #64748B; -fx-font-weight: bold; " +
                "-fx-padding: 5 10; -fx-background-radius: 12; -fx-font-size: 11px;");

        ustSatir.getChildren().addAll(lblTabloBaslik, bosluk, lblBos, lblDolu, lblGecti);

        dolulukGrid = new GridPane();
        dolulukGrid.setHgap(8);
        dolulukGrid.setVgap(8);
        dolulukGrid.setPadding(new Insets(10));

        ScrollPane scroll = new ScrollPane(dolulukGrid);
        scroll.setFitToWidth(false);
        scroll.setPannable(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: white;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        kutu.getChildren().addAll(ustSatir, new Separator(), scroll);
        return kutu;
    }

    /**
     * Verilen tarih ve saat diliminin şu anki zamana göre geçip geçmediğini kontrol eder.
     */
    private boolean zamanGectiMi(LocalDate secilenTarih, String saatDilimi) {
        LocalDate bugun = LocalDate.now();
        if (secilenTarih.isBefore(bugun)) {
            return true;
        }
        if (secilenTarih.isEqual(bugun)) {
            String[] parcalar = saatDilimi.split("-");
            String bitisStr = parcalar[1].trim();
            LocalTime bitisSaati = LocalTime.parse(bitisStr);
            return LocalTime.now().isAfter(bitisSaati);
        }
        return false;
    }

    private void matrisiOlustur() {
        dolulukGrid.getChildren().clear();
        LocalDate secilen = dpTarih.getValue() != null ? dpTarih.getValue() : LocalDate.now();
        String secilenTarih = secilen.toString();
        String gorselTarih = secilen.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        lblTabloBaslik.setText("Günlük Makine Doluluk / Boşluk Tablosu (" + gorselTarih + ")");

        Label kose = new Label("Makine \\ Saat");
        kose.setStyle("-fx-font-weight: bold; -fx-text-fill: " + GSB_LACIVERT + ";");
        kose.setMinWidth(100);
        dolulukGrid.add(kose, 0, 0);

        for (int col = 0; col < saatDilimleri.size(); col++) {
            Label lblSaat = new Label(saatDilimleri.get(col));
            lblSaat.setStyle("-fx-font-weight: bold; -fx-text-fill: " + GSB_LACIVERT + "; -fx-font-size: 11px;");
            lblSaat.setAlignment(Pos.CENTER);
            lblSaat.setMinWidth(92);
            dolulukGrid.add(lblSaat, col + 1, 0);
        }

        for (int row = 0; row < makineler.size(); row++) {
            Makine m = makineler.get(row);
            Label lblMak = new Label(m.getAd());
            lblMak.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");
            lblMak.setMinWidth(100);
            dolulukGrid.add(lblMak, 0, row + 1);

            for (int col = 0; col < saatDilimleri.size(); col++) {
                String saat = saatDilimleri.get(col);
                boolean gecti = zamanGectiMi(secilen, saat);
                boolean musait = servis.saatMusaitMi(m.getId(), secilenTarih, saat);

                Button btnHucre = new Button();
                btnHucre.setMinWidth(92);
                btnHucre.setPrefHeight(38);

                if (gecti) {
                    btnHucre.setText("GEÇTİ");
                    btnHucre.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #64748B; " +
                            "-fx-font-weight: bold; -fx-background-radius: 6; " +
                            "-fx-border-color: #CBD5E1; -fx-border-radius: 6;");
                    btnHucre.setDisable(true);
                } else if (musait) {
                    btnHucre.setText("BOŞ");
                    btnHucre.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; " +
                            "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; " +
                            "-fx-border-color: #86EFAC; -fx-border-radius: 6;");
                    btnHucre.setOnAction(e -> {
                        cbMakine.setValue(m);
                        cbSaat.setValue(saat);
                    });
                } else {
                    btnHucre.setText("DOLU");
                    btnHucre.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; " +
                            "-fx-font-weight: bold; -fx-background-radius: 6; " +
                            "-fx-border-color: #FCA5A5; -fx-border-radius: 6;");
                    btnHucre.setDisable(true);
                }
                dolulukGrid.add(btnHucre, col + 1, row + 1);
            }
        }
    }

    private VBox listePanelOlustur() {
        VBox panel = new VBox(14);
        panel.setPadding(new Insets(20));

        HBox aracCubugu = new HBox(10);
        aracCubugu.setAlignment(Pos.CENTER_LEFT);

        txtAra = new TextField();
        txtAra.setPromptText("T.C. Kimlik No ile ara...");
        txtAra.setPrefWidth(240);

        Button btnAra = new Button("Ara");
        btnAra.setStyle("-fx-background-color: " + GSB_LACIVERT + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnAra.setOnAction(e -> {
            String tc = txtAra.getText().trim();
            if (tc.isEmpty()) tabloVerisi.setAll(servis.tumRezervasyonlariGetir());
            else tabloVerisi.setAll(servis.ogrenciyeGoreGetir(tc));
        });

        Button btnTumu = new Button("Tümünü Göster");
        btnTumu.setStyle("-fx-background-color: #64748B; -fx-text-fill: white; -fx-cursor: hand;");
        btnTumu.setOnAction(e -> {
            txtAra.clear();
            tabloVerisi.setAll(servis.tumRezervasyonlariGetir());
        });

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Button btnSil = new Button("Seçili Randevuyu İptal Et");
        btnSil.setStyle("-fx-background-color: " + GSB_KIRMIZI + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnSil.setOnAction(e -> randevuSil());

        aracCubugu.getChildren().addAll(txtAra, btnAra, btnTumu, bosluk, btnSil);

        tablo = new TableView<>();
        tablo.setItems(tabloVerisi);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tablo, Priority.ALWAYS);

        TableColumn<Rezervasyon, String> cTcNo = new TableColumn<>("T.C. Kimlik No");
        cTcNo.setCellValueFactory(new PropertyValueFactory<>("ogrenciNo"));

        TableColumn<Rezervasyon, String> cOgrAd = new TableColumn<>("Ad Soyad");
        cOgrAd.setCellValueFactory(new PropertyValueFactory<>("ogrenciAdi"));

        TableColumn<Rezervasyon, String> cMakine = new TableColumn<>("Makine");
        cMakine.setCellValueFactory(new PropertyValueFactory<>("makineAdi"));

        TableColumn<Rezervasyon, String> cTarih = new TableColumn<>("Tarih");
        cTarih.setCellValueFactory(new PropertyValueFactory<>("tarih"));

        TableColumn<Rezervasyon, String> cSaat = new TableColumn<>("Saat Dilimi");
        cSaat.setCellValueFactory(new PropertyValueFactory<>("saatDilimi"));

        tablo.getColumns().addAll(cTcNo, cOgrAd, cMakine, cTarih, cSaat);
        tablo.setPlaceholder(new Label("Henüz kayıtlı bir rezervasyon bulunmamaktadır."));

        panel.getChildren().addAll(aracCubugu, tablo);
        return panel;
    }

    private HBox altBilgiOlustur() {
        HBox footer = new HBox();
        footer.setPadding(new Insets(8, 20, 8, 20));
        footer.setAlignment(Pos.CENTER);
        footer.setStyle("-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-width: 1 0 0 0;");

        Label lblFooter = new Label("T.C. Gençlik ve Spor Bakanlığı  •  Kredi ve Yurtlar Genel Müdürlüğü  •  Sistem Aktif");
        lblFooter.setStyle("-fx-text-fill: #475569; -fx-font-size: 11px; -fx-font-weight: bold;");
        footer.getChildren().add(lblFooter);
        return footer;
    }

   

    private void makineDetayGuncelle(Makine m) {
        if (m == null) return;
        lblMakineDetay.setText("Standart Süre: " + m.getCalismaSuresiDakika() + " dk | Durum: " + m.getDurum() +
                "\nAdımlar: " + m.getIslemAdimlari());
    }

    private void randevuKaydet() {
        String tcNo = txtTcNo.getText().trim();
        String ogrAd = txtOgrAd.getText().trim();
        Makine m = cbMakine.getValue();

        // Klavyeden tarih yazılıp Enter'a basılmadıysa, kutudaki metni DatePicker'a işle
        String yazilanTarih = dpTarih.getEditor().getText().trim();
        if (!yazilanTarih.isEmpty()) {
            try {
                LocalDate parsed = LocalDate.parse(yazilanTarih, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                dpTarih.setValue(parsed);
            } catch (Exception ex) {
                uyariGoster(Alert.AlertType.WARNING, "Geçersiz Tarih Formatı",
                        "Lütfen tarihi GG.AA.YYYY formatında girin (Örn: 19.12.2026).");
                return;
            }
        }

        LocalDate tarih = dpTarih.getValue();
        String saat = cbSaat.getValue();
        String sure = cbSure.getValue();

        if (tcNo.isEmpty() || ogrAd.isEmpty() || tarih == null || saat == null || sure == null) {
            uyariGoster(Alert.AlertType.WARNING, "Eksik Bilgi", "Lütfen tüm alanları eksiksiz doldurun.");
            return;
        }
//Kimlik numarası belirtildiği gibi 11 haneli mi
        if (!tcNo.matches("\\d{11}")) {
            uyariGoster(Alert.AlertType.WARNING, "Geçersiz T.C. Kimlik No",
                    "T.C. Kimlik Numarası 11 haneli olmalı ve yalnızca rakamlardan oluşmalıdır.");
            return;
        }

        if (tarih.isBefore(LocalDate.now())) {
            uyariGoster(Alert.AlertType.WARNING, "Geçersiz Tarih",
                    "Geçmiş bir tarihe randevu alınamaz! Lütfen bugün veya sonraki bir tarihi seçin.");
            return;
        }

        if (zamanGectiMi(tarih, saat)) {
            uyariGoster(Alert.AlertType.WARNING, "Süre Geçti",
                    "Seçtiğiniz saat dilimi (" + saat + ") geçmişte kalmış!\nLütfen ileri bir saat dilimi veya tarih seçin.");
            return;
        }

        String id = UUID.randomUUID().toString().substring(0, 8);
        Rezervasyon r = new Rezervasyon(id, tcNo, ogrAd, m.getId(), m.getAd(), tarih.toString(), saat);

        try {
            servis.rezervasyonEkle(r);
            ekraniGuncelle();
            txtTcNo.clear();
            txtOgrAd.clear();
            uyariGoster(Alert.AlertType.INFORMATION, "Başarılı",
                    "Randevunuz oluşturuldu ve matris güncellendi!\nMakine: " + m.getAd() +
                    "\nSaat: " + saat + "\nSeçilen Süre: " + sure);
        } catch (Exception ex) {
            uyariGoster(Alert.AlertType.ERROR, "Kayıt Reddedildi", ex.getMessage());
        }
    }
      private void randevuSil() {
        Rezervasyon secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            uyariGoster(Alert.AlertType.WARNING, "Seçim Yapın", "Lütfen iptal etmek istediğiniz randevuyu tablodan seçin.");
            return;
        }

        try {
            servis.rezervasyonSil(secili.getRezervasyonId());
            ekraniGuncelle();
            uyariGoster(Alert.AlertType.INFORMATION, "İptal Edildi", "Randevu iptal edildi, makine saati tekrar BOŞ olarak güncellendi.");
        } catch (Exception ex) {
            uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
        }
    }

    private void ekraniGuncelle() {
        List<Rezervasyon> tum = servis.tumRezervasyonlariGetir();
        tabloVerisi.setAll(tum);
        lblToplamRandevu.setText("Toplam Randevu: " + tum.size());
        matrisiOlustur();
    }

    private void uyariGoster(Alert.AlertType tip, String baslik, String mesaj) {
        Alert alert = new Alert(tip);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}