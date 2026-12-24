package model;

public class Randevu {
    private final Hasta hasta;
    private final Bolum bolum;
    private final String saat;
    private RandevuDurumu durum;

    public Randevu(Hasta hasta, Bolum bolum, String saat) {
        if (hasta == null) {
            throw new IllegalArgumentException("Randevu için hasta boş olamaz.");
        }
        if (bolum == null) {
            throw new IllegalArgumentException("Randevu için bölüm boş olamaz.");
        }
        if (!saatGecerliMi(saat)) {
            throw new IllegalArgumentException(
                    "Saat \"SS:DD\" biçiminde olmalıdır (ör. \"09:30\"): " + saat
            );
        }

        this.hasta = hasta;
        this.bolum = bolum;
        this.saat = saat;
        this.durum = RandevuDurumu.BEKLIYOR;
    }

    private boolean saatGecerliMi(String kontrolEdilecekSaat) {
        if (kontrolEdilecekSaat == null || kontrolEdilecekSaat.length() != 5) {
            return false;
        }
        if (kontrolEdilecekSaat.charAt(2) != ':') {
            return false;
        }
        for (int indeks = 0; indeks < 5; indeks++) {
            if (indeks == 2) {
                continue;
            }
            if (!Character.isDigit(kontrolEdilecekSaat.charAt(indeks))) {
                return false;
            }
        }
        int saatDegeri = Integer.parseInt(kontrolEdilecekSaat.substring(0, 2));
        int dakikaDegeri = Integer.parseInt(kontrolEdilecekSaat.substring(3, 5));
        return saatDegeri >= 0 && saatDegeri <= 23 && dakikaDegeri >= 0 && dakikaDegeri <= 59;
    }

    public void durumGuncelle(RandevuDurumu yeniDurum) {
        if (yeniDurum == null) {
            throw new IllegalArgumentException("Yeni randevu durumu boş olamaz.");
        }
        if (this.durum.kapandiMi()) {
            throw new IllegalStateException(
                    "Kapanmış randevunun durumu değiştirilemez (mevcut durum: " + this.durum + ")."
            );
        }
        this.durum = yeniDurum;
    }

    public Hasta getHasta() {
        return hasta;
    }

    public Bolum getBolum() {
        return bolum;
    }

    public String getSaat() {
        return saat;
    }

    public RandevuDurumu getDurum() {
        return durum;
    }

    @Override
    public String toString() {
        return saat + " | " + bolum + " | " + hasta.getAdSoyad()
                + " (" + hasta.getHastaNo() + ") | " + durum;
    }
}
