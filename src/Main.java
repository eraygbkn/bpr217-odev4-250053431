import model.Bolum;
import model.Hasta;
import model.Randevu;
import model.RandevuDurumu;
import siralama.BolumVeSaateGoreKarsilastirici;
import siralama.SaateGoreKarsilastirici;
import yapi.Yardimci;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        // 1. İlk satır
        System.out.println("BPR217 Ödev 4 | Eray Göğebakan | 250053431");
        System.out.println();

        Poliklinik poliklinik = new Poliklinik();

        // 2. Tüm bölümler ve muayene süreleri
        System.out.println("--- Bölümler ve Muayene Süreleri ---");
        for (Bolum bolum : Bolum.values()) {
            System.out.println(bolum + " - " + bolum.getMuayeneDakikasi() + " dk");
        }
        System.out.println();

        // 3. En az 6 hasta kaydetme ve aynı hasta numaralı nesneyi tekrar ekleme testi
        System.out.println("--- Hasta Kayıt İşlemleri ---");
        Hasta ayse = new Hasta(100101, "Ayşe Yılmaz", 1995);
        Hasta mehmet = new Hasta(100102, "Mehmet Kaya", 1988);
        Hasta zeynep = new Hasta(100103, "Zeynep Demir", 2001);
        Hasta ali = new Hasta(100104, "Ali Şahin", 1979);
        Hasta fatma = new Hasta(100105, "Fatma Çelik", 1992);
        Hasta burak = new Hasta(100106, "Burak Aydın", 2004);

        System.out.println("Ayşe kaydedildi mi: " + poliklinik.hastaKaydet(ayse));
        System.out.println("Mehmet kaydedildi mi: " + poliklinik.hastaKaydet(mehmet));
        System.out.println("Zeynep kaydedildi mi: " + poliklinik.hastaKaydet(zeynep));
        System.out.println("Ali kaydedildi mi: " + poliklinik.hastaKaydet(ali));
        System.out.println("Fatma kaydedildi mi: " + poliklinik.hastaKaydet(fatma));
        System.out.println("Burak kaydedildi mi: " + poliklinik.hastaKaydet(burak));

        Hasta ayniNumaraliHasta = new Hasta(100101, "Ayşe Y. (Kopya)", 1995);
        boolean tekrarEklendi = poliklinik.hastaKaydet(ayniNumaraliHasta);
        System.out.println("Aynı hastaNo (100101) tekrar kaydedildi mi: " + tekrarEklendi);
        System.out.println("Kayıtlı hasta kümesinin boyutu: " + poliklinik.kayitliHastaSayisi());
        System.out.println();

        // 4. En az 3 farklı bölümde toplam 10 randevu oluşturma + kayıtsız hasta hatası
        System.out.println("--- Randevu Oluşturma ---");
        poliklinik.randevuOlustur(ayse, Bolum.DAHILIYE, "10:15");
        poliklinik.randevuOlustur(mehmet, Bolum.ORTOPEDI, "09:30");
        poliklinik.randevuOlustur(zeynep, Bolum.GOZ, "11:00");
        poliklinik.randevuOlustur(ali, Bolum.DAHILIYE, "09:00");
        poliklinik.randevuOlustur(fatma, Bolum.ORTOPEDI, "10:45");
        poliklinik.randevuOlustur(burak, Bolum.DAHILIYE, "08:45");
        poliklinik.randevuOlustur(ayse, Bolum.GOZ, "09:20");
        poliklinik.randevuOlustur(mehmet, Bolum.DAHILIYE, "13:00");
        poliklinik.randevuOlustur(zeynep, Bolum.ORTOPEDI, "11:30");
        poliklinik.randevuOlustur(ali, Bolum.GOZ, "10:00");
        System.out.println("10 randevu oluşturuldu.");

        Hasta kayitsizHasta = new Hasta(999999, "Kayıtsız Kişi", 2000);
        try {
            poliklinik.randevuOlustur(kayitsizHasta, Bolum.KBB, "14:00");
        } catch (IllegalArgumentException hata) {
            System.out.println("Yakalanan randevu hatası: " + hata.getMessage());
        }
        System.out.println();

        // 5. Bölüm başına bekleyen sayısı, en kalabalık bölüm ve tahmini bekleme süresi
        ozetYazdir(poliklinik, "--- Bölüm Durum Özeti (İlk) ---");

        // 6. İki bölümden sıradaki hastayı çağırma, TAMAMLANDI / GELMEDI yapma ve hata testi
        System.out.println("--- Hasta Çağırma ve Durum Güncelleme ---");
        Randevu ilkCagrilan = poliklinik.siradakiniCagir(Bolum.DAHILIYE);
        Randevu ikinciCagrilan = poliklinik.siradakiniCagir(Bolum.ORTOPEDI);

        if (ilkCagrilan != null) {
            ilkCagrilan.durumGuncelle(RandevuDurumu.TAMAMLANDI);
            System.out.println("Güncellendi: " + ilkCagrilan);
        }
        if (ikinciCagrilan != null) {
            ikinciCagrilan.durumGuncelle(RandevuDurumu.GELMEDI);
            System.out.println("Güncellendi: " + ikinciCagrilan);
        }

        try {
            if (ilkCagrilan != null) {
                ilkCagrilan.durumGuncelle(RandevuDurumu.BEKLIYOR);
            }
        } catch (IllegalStateException hata) {
            System.out.println("Yakalanan durum hatası: " + hata.getMessage());
        }
        System.out.println();

        ozetYazdir(poliklinik, "--- Bölüm Durum Özeti (Güncel) ---");

        // 7. İki karşılaştırıcı ile ayrı ayrı sıralı yazdırma
        System.out.println("--- Randevular (Saate Göre Sıralı) ---");
        poliklinik.randevulariSiraliYazdir(new SaateGoreKarsilastirici());
        System.out.println();

        System.out.println("--- Randevular (Bölüm ve Saate Göre Sıralı) ---");
        poliklinik.randevulariSiraliYazdir(new BolumVeSaateGoreKarsilastirici());
        System.out.println();

        // 8. Generic Yardimci.listeyiYazdir metodunu iki farklı liste tipiyle çağırma
        List<Hasta> hastaListesi = poliklinik.kayitliHastalariListele();
        List<Randevu> randevuListesi = poliklinik.randevulariListele();
        Yardimci.listeyiYazdir("Kayıtlı Hastalar", hastaListesi);
        System.out.println();
        Yardimci.listeyiYazdir("Oluşturulma Sırasına Göre Randevular", randevuListesi);
    }

    private static void ozetYazdir(Poliklinik poliklinik, String baslik) {
        System.out.println(baslik);
        Map<Bolum, Integer> bekleyenSayilari = poliklinik.bolumBazindaBekleyenSayisi();
        for (Bolum bolum : Bolum.values()) {
            int bekleyen = bekleyenSayilari.get(bolum);
            int tahminiSure = poliklinik.tahminiBeklemeDakikasi(bolum);
            System.out.println(
                    bolum + ": " + bekleyen + " kişi bekliyor | Tahmini bekleme: " + tahminiSure + " dk"
            );
        }
        Bolum enKalabalik = poliklinik.enKalabalikBolum();
        System.out.println("En kalabalık bölüm: " + (enKalabalik == null ? "Yok" : enKalabalik));
        System.out.println();
    }
}
