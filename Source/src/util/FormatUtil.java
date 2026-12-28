package util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public final class FormatUtil {

    private static final DecimalFormatSymbols SIMBOL_ID;

    static {
        SIMBOL_ID = new DecimalFormatSymbols();
        SIMBOL_ID.setGroupingSeparator('.');
        SIMBOL_ID.setDecimalSeparator(',');
    }

    private FormatUtil() {
    }

    /**
     * Format angka dengan pemisah ribuan titik (.) dan desimal koma (,) jika ada.
     * Contoh: 2000.00 -> "2.000", 200000 -> "200.000", 1500.50 -> "1.500,5"
     */
    public static String formatAngka(BigDecimal nilai) {
        if (nilai == null) {
            return "0";
        }
        DecimalFormat df = new DecimalFormat("#,##0.##", SIMBOL_ID);
        return df.format(nilai);
    }

    /**
     * Format nominal uang ke Rupiah.
     * Contoh: 22000.00 -> "Rp 22.000"
     */
    public static String formatRupiah(BigDecimal nilai) {
        return "Rp " + formatAngka(nilai);
    }

    /**
     * Mengembalikan teks berformat ("Rp 22.000" atau "1.500,5") menjadi BigDecimal
     * agar aman saat data dari tabel dibaca kembali ke JTextField / proses simpan.
     */
    public static BigDecimal parseAngka(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new NumberFormatException("Angka tidak boleh kosong!");
        }
        String bersih = teks.trim()
                .replace("Rp", "")
                .replace(" ", "")
                .replace(".", "")
                .replace(",", ".");
        return new BigDecimal(bersih);
    }
}