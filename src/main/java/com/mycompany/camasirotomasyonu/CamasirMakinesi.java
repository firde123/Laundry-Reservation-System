package com.mycompany.camasirotomasyonu;

public class CamasirMakinesi extends Makine {

    public CamasirMakinesi(int id, String ad, String durum, int kapasiteKg) {
        super(id, ad, durum, kapasiteKg);
    }

    @Override
    public int getCalismaSuresiDakika() {
        return 60;
    }

    @Override
    public String getIslemAdimlari() {
        return "Su Alma -> Yıkama (40°C) -> Durulama -> Sıkma (1200 Devir)";
    }

    @Override
    public String getTur() {
        return "Çamaşır Makinesi (" + getKapasiteKg() + " kg)";
    }
}