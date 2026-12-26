/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.camasirotomasyonu;

/**
 *
 * @author ftutu
 */
public abstract class Makine {
     private int id;
    private String ad;
    private String durum;
    private int kapasiteKg;

    public Makine(int id, String ad, String durum,int kapasiteKg) {
        this.id = id;
        this.ad = ad;
        this.durum = durum;
          this.kapasiteKg = kapasiteKg;
    }

    public abstract int getCalismaSuresiDakika();
    public abstract String getIslemAdimlari();
    public abstract String getTur();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }

    public int getKapasiteKg() {
    return kapasiteKg;
}

public void setKapasiteKg(int kapasiteKg) {
    this.kapasiteKg = kapasiteKg;
}
    @Override
    public String toString() {
        return ad + " (" + getTur() + ")";
    }
}

