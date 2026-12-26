/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.camasirotomasyonu;

/**
 *
 * @author ftutu
 */
public class Rezervasyon {
    private String rezervasyonId;
    private String ogrenciNo;
    private String ogrenciAdi;
    private int makineId;
    private String makineAdi;
    private String tarih;
    private String saatDilimi;

    public Rezervasyon(String rezervasyonId, String ogrenciNo, String ogrenciAdi,
                       int makineId, String makineAdi, String tarih, String saatDilimi) {
        this.rezervasyonId = rezervasyonId;
        this.ogrenciNo = ogrenciNo;
        this.ogrenciAdi = ogrenciAdi;
        this.makineId = makineId;
        this.makineAdi = makineAdi;
        this.tarih = tarih;
        this.saatDilimi = saatDilimi;
    }

    public String getRezervasyonId() { return rezervasyonId; }
    public String getOgrenciNo() { return ogrenciNo; }
    public String getOgrenciAdi() { return ogrenciAdi; }
    public int getMakineId() { return makineId; }
    public String getMakineAdi() { return makineAdi; }
    public String getTarih() { return tarih; }
    public String getSaatDilimi() { return saatDilimi; }

    public String toDosyaSatiri() {
        return String.join(";", rezervasyonId, ogrenciNo, ogrenciAdi,
                String.valueOf(makineId), makineAdi, tarih, saatDilimi);
    }

    public static Rezervasyon dosyadanOlustur(String satir) {
        String[] p = satir.split(";");
        if (p.length != 7) return null;
        return new Rezervasyon(p[0], p[1], p[2], Integer.parseInt(p[3]), p[4], p[5], p[6]);
    }
}
