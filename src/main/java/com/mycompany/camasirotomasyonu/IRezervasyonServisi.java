/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.camasirotomasyonu;

/**
 *
 * @author ftutu
 */
import java.time.LocalDate;
import java.util.List;

public interface IRezervasyonServisi {
    List<Rezervasyon> tumRezervasyonlariGetir();
    boolean saatMusaitMi(int makineId, String tarih, String saatDilimi);
    boolean ogrencininBuHaftaRandevusuVarMi(String ogrenciNo, LocalDate tarih);
    void rezervasyonEkle(Rezervasyon rezervasyon) throws Exception;
    void rezervasyonSil(String rezervasyonId) throws Exception;
    List<Rezervasyon> ogrenciyeGoreGetir(String ogrenciNo);
}
