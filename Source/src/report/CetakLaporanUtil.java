
package report;

import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.text.MessageFormat;
import javax.swing.JTable;

public class CetakLaporanUtil {

    private CetakLaporanUtil() {
        // Mencegah class dibuat menjadi objek.
    }

    /**
     * Menampilkan dialog cetak untuk pratinjau dan pengaturan halaman.
     */
    public static void pratinjau(JTable tabel, String judul) {
        try {
            PrinterJob printerJob = PrinterJob.getPrinterJob();
            printerJob.setJobName(judul);

            printerJob.setPrintable(
                    tabel.getPrintable(
                            JTable.PrintMode.FIT_WIDTH,
                            new MessageFormat(judul),
                            null
                    )
            );

            printerJob.printDialog();

        } catch (Exception ex) {
            throw new RuntimeException(
                    "Gagal menampilkan pratinjau laporan: "
                    + ex.getMessage(), ex
            );
        }
    }

    public static void cetak(JTable tabel, String judul) {
        PrinterJob printerJob = PrinterJob.getPrinterJob();
        printerJob.setJobName(judul);

        printerJob.setPrintable(
                tabel.getPrintable(
                        JTable.PrintMode.FIT_WIDTH,
                        new MessageFormat(judul),
                        null
                )
        );

        if (printerJob.printDialog()) {
            try {
                printerJob.print();

            } catch (PrinterException ex) {
                throw new RuntimeException(
                        "Gagal mencetak laporan: " + ex.getMessage(), ex
                );
            }
        }
    }
}
