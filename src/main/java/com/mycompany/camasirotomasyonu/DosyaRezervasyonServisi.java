/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.camasirotomasyonu;

/**
 *
 * @author ftutu
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DosyaRezervasyonServisi implements IRezervasyonServisi {
    private final String dosyaYolu = "rezervasyonlar.txt";

    public DosyaRezervasyonServisi() {
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            try {
                dosya.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public List<Rezervasyon> tumRezervasyonlariGetir() {
        List<Rezervasyon> liste = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosyaYolu), StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (!satir.trim().isEmpty()) {
                    Rezervasyon r = Rezervasyon.dosyadanOlustur(satir);
                    if (r != null) liste.add(r);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return liste;
    }

    @Override
    public boolean saatMusaitMi(int makineId, String tarih, String saatDilimi) {
        return tumRezervasyonlariGetir().stream().noneMatch(r ->
                r.getMakineId() == makineId &&
                r.getTarih().equals(tarih) &&
                r.getSaatDilimi().equals(saatDilimi)
        );
    }

    @Override
    public boolean ogrencininBuHaftaRandevusuVarMi(String ogrenciNo, LocalDate secilenTarih) {
        LocalDate haftaBasi = secilenTarih.with(DayOfWeek.MONDAY);
        LocalDate haftaSonu = secilenTarih.with(DayOfWeek.SUNDAY);

        return tumRezervasyonlariGetir().stream().anyMatch(r -> {
            if (!r.getOgrenciNo().equalsIgnoreCase(ogrenciNo.trim())) return false;
            LocalDate kayitTarihi = LocalDate.parse(r.getTarih());
            return (!kayitTarihi.isBefore(haftaBasi) && !kayitTarihi.isAfter(haftaSonu));
        });
    }

    @Override
    public void rezervasyonEkle(Rezervasyon rezervasyon) throws Exception {
        // Haftalık sınır kaldırıldı: Öğrenciler boş olan her saat diliminden istediği kadar randevu alabilir.
        if (!saatMusaitMi(rezervasyon.getMakineId(), rezervasyon.getTarih(), rezervasyon.getSaatDilimi())) {
            throw new Exception("Seçilen makine, tarih ve saat dilimi zaten dolu!");
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dosyaYolu, true), StandardCharsets.UTF_8))) {
            bw.write(rezervasyon.toDosyaSatiri());
            bw.newLine();
        }
    }

    @Override
    public void rezervasyonSil(String rezervasyonId) throws Exception {
        List<Rezervasyon> kalanlar = tumRezervasyonlariGetir().stream()
                .filter(r -> !r.getRezervasyonId().equals(rezervasyonId))
                .collect(Collectors.toList());

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dosyaYolu, false), StandardCharsets.UTF_8))) {
            for (Rezervasyon r : kalanlar) {
                bw.write(r.toDosyaSatiri());
                bw.newLine();
            }
        }
    }

    @Override
    public List<Rezervasyon> ogrenciyeGoreGetir(String ogrenciNo) {
        return tumRezervasyonlariGetir().stream()
                .filter(r -> r.getOgrenciNo().equalsIgnoreCase(ogrenciNo.trim()))
                .collect(Collectors.toList());
    }
}