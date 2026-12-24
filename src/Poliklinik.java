import model.Bolum;
import model.Hasta;
import model.Randevu;
import model.RandevuDurumu;
import yapi.Kuyruk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Poliklinik {
    private Set<Hasta> kayitliHastalar = new HashSet<>();
    private List<Randevu> randevular = new ArrayList<>();
    private Map<Bolum, Kuyruk<Randevu>> bekleyenler = new HashMap<>();

    public boolean hastaKaydet(Hasta hasta) {
        if (hasta == null) {
            throw new IllegalArgumentException("Kaydedilecek hasta boş olamaz.");
        }
        return kayitliHastalar.add(hasta);
    }

    public Randevu randevuOlustur(Hasta hasta, Bolum bolum, String saat) {
        if (!kayitliHastalar.contains(hasta)) {
            throw new IllegalArgumentException(
                    "Randevu oluşturulamadı: Hasta kayıtlı değil (" + hasta.getHastaNo() + ")."
            );
        }

        Randevu yeniRandevu = new Randevu(hasta, bolum, saat);
        randevular.add(yeniRandevu);

        if (!bekleyenler.containsKey(bolum)) {
            bekleyenler.put(bolum, new Kuyruk<>());
        }
        bekleyenler.get(bolum).ekle(yeniRandevu);
        return yeniRandevu;
    }

    public Randevu siradakiniCagir(Bolum bolum) {
        Kuyruk<Randevu> bolumKuyrugu = bekleyenler.get(bolum);
        if (bolumKuyrugu == null || bolumKuyrugu.bosMu()) {
            System.out.println(bolum.getGorunenAd() + " bölümünde bekleyen hasta yok");
            return null;
        }

        Randevu cagirilanRandevu = bolumKuyrugu.siradakiniAl();
        cagirilanRandevu.durumGuncelle(RandevuDurumu.MUAYENEDE);
        System.out.println(
                bolum.getGorunenAd() + " bölümünde sıradaki hasta çağrıldı: "
                        + cagirilanRandevu.getHasta().getAdSoyad()
        );
        return cagirilanRandevu;
    }

    public Map<Bolum, Integer> bolumBazindaBekleyenSayisi() {
        Map<Bolum, Integer> bekleyenSayilari = new LinkedHashMap<>();
        for (Bolum bolum : Bolum.values()) {
            Kuyruk<Randevu> bolumKuyrugu = bekleyenler.get(bolum);
            int sayi = (bolumKuyrugu == null) ? 0 : bolumKuyrugu.boyut();
            bekleyenSayilari.put(bolum, sayi);
        }
        return bekleyenSayilari;
    }

    public Bolum enKalabalikBolum() {
        Map<Bolum, Integer> bekleyenSayilari = bolumBazindaBekleyenSayisi();
        Bolum enKalabalik = null;
        int enYuksekSayi = 0;

        for (Bolum bolum : Bolum.values()) {
            int bekleyenSayisi = bekleyenSayilari.get(bolum);
            if (bekleyenSayisi > enYuksekSayi) {
                enYuksekSayi = bekleyenSayisi;
                enKalabalik = bolum;
            }
        }
        return enKalabalik;
    }

    public int tahminiBeklemeDakikasi(Bolum bolum) {
        Kuyruk<Randevu> bolumKuyrugu = bekleyenler.get(bolum);
        if (bolumKuyrugu == null) {
            return 0;
        }
        return bolumKuyrugu.boyut() * bolum.getMuayeneDakikasi();
    }

    public void randevulariSiraliYazdir(Comparator<Randevu> karsilastirici) {
        List<Randevu> kopya = new ArrayList<>(randevular);
        kopya.sort(karsilastirici);
        for (Randevu randevu : kopya) {
            System.out.println(randevu);
        }
    }

    public int kayitliHastaSayisi() {
        return kayitliHastalar.size();
    }

    public List<Hasta> kayitliHastalariListele() {
        return new ArrayList<>(kayitliHastalar);
    }

    public List<Randevu> randevulariListele() {
        return new ArrayList<>(randevular);
    }
}
