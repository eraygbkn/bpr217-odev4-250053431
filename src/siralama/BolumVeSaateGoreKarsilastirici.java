package siralama;

import model.Randevu;
import java.util.Comparator;

public class BolumVeSaateGoreKarsilastirici implements Comparator<Randevu> {
    @Override
    public int compare(Randevu birinci, Randevu ikinci) {
        int bolumSonucu = birinci.getBolum().compareTo(ikinci.getBolum());
        if (bolumSonucu != 0) {
            return bolumSonucu;
        }
        return birinci.getSaat().compareTo(ikinci.getSaat());
    }
}
