/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.camasirotomasyonu;

/**
 *
 * @author ftutu
 */
public class KurutmaMakinesi extends Makine {
    private boolean isiPompali;

   public KurutmaMakinesi(int id, String ad, String durum,
                      int kapasiteKg, boolean isiPompali) {
    super(id, ad, durum, kapasiteKg);
    this.isiPompali = isiPompali;
}
    public boolean isIsiPompali() { return isiPompali; }
    public void setIsiPompali(boolean isiPompali) { this.isiPompali = isiPompali; }

    @Override
    public int getCalismaSuresiDakika() {
        return 45;
    }

    @Override
    public String getIslemAdimlari() {
        return "Isıtma -> Nem Sensörü Kontrolü -> Kurutma -> Soğutma";
    }
@Override
public String getTur() {
    return "Kurutma Makinesi (" + getKapasiteKg() + " kg)"
            + (isiPompali ? " (Isı Pompalı)" : "");
}
}
