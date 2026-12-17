package views.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import javax.swing.JTable;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 *
 * @author Al
 */
public class CetakPDF {
    
    // font yang digunakan
    private static final Font FONT_JUDUL = new Font(Font.FontFamily.TIMES_ROMAN, 16, Font.BOLD);
    private static final Font FONT_SUBJUDUL = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.BOLD);
    private static final Font FONT_NORMAL = new Font(Font.FontFamily.TIMES_ROMAN, 10, Font.NORMAL);
    private static final Font FONT_HEADER_TABEL = new Font(Font.FontFamily.TIMES_ROMAN, 10, Font.BOLD);
    private static final Font FONT_SMALL = new Font(Font.FontFamily.TIMES_ROMAN, 8, Font.NORMAL);
    
    // export jtable ke pdf dengan header lengkap
    public static boolean exportToPDF(JTable table, String namaFile, String judulLaporan, 
                                     Map<String, String> infoLaporan, Map<String, String> footerInfo) {
        try {
            // buat dokumen pdf ukuran a4 landscape jika kolom banyak, portrait jika sedikit
            Rectangle pageSize = table.getColumnCount() > 6 ? PageSize.A4.rotate() : PageSize.A4;
            Document document = new Document(pageSize, 36, 36, 50, 50);
            PdfWriter.getInstance(document, new FileOutputStream(namaFile));
            document.open();
            
            // header nama sekolah
            Paragraph namaSekolah = new Paragraph("MTs Darul Ulum Kepel", FONT_JUDUL);
            namaSekolah.setAlignment(Element.ALIGN_CENTER);
            document.add(namaSekolah);
            
            // alamat sekolah
            Paragraph alamat = new Paragraph("Jl. Raya Kepel, Kec. Kepel, Kab. Madrasah", FONT_SMALL);
            alamat.setAlignment(Element.ALIGN_CENTER);
            alamat.setSpacingAfter(10);
            document.add(alamat);
            
            // garis pemisah
            document.add(new LineSeparator());
            document.add(Chunk.NEWLINE);
            
            // judul laporan
            Paragraph judul = new Paragraph(judulLaporan, FONT_SUBJUDUL);
            judul.setAlignment(Element.ALIGN_CENTER);
            judul.setSpacingAfter(15);
            document.add(judul);
            
            // info laporan tahun pelajaran semester kelas dll
            if (infoLaporan != null && !infoLaporan.isEmpty()) {
                for (Map.Entry<String, String> entry : infoLaporan.entrySet()) {
                    Paragraph info = new Paragraph(entry.getKey() + ": " + entry.getValue(), FONT_NORMAL);
                    document.add(info);
                }
                document.add(Chunk.NEWLINE);
            }
            
            // tanggal cetak
            String tanggalCetak = new SimpleDateFormat("dd MMMM yyyy HH:mm 'WIB'").format(new Date());
            Paragraph tglCetak = new Paragraph("Dicetak: " + tanggalCetak, FONT_SMALL);
            tglCetak.setSpacingAfter(10);
            document.add(tglCetak);
            
            // tabel data
            PdfPTable pdfTable = new PdfPTable(table.getColumnCount());
            pdfTable.setWidthPercentage(100);
            pdfTable.setSpacingBefore(10);
            
            // header tabel dengan background
            // buat font putih untuk header
            Font fontHeaderPutih = new Font(Font.FontFamily.TIMES_ROMAN, 10, Font.BOLD, BaseColor.WHITE);
            PdfPCell headerCell;
            for (int col = 0; col < table.getColumnCount(); col++) {
                headerCell = new PdfPCell(new Phrase(table.getColumnName(col), fontHeaderPutih));
                headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                headerCell.setBackgroundColor(new BaseColor(20, 77, 50));
                headerCell.setPadding(8);
                pdfTable.addCell(headerCell);
            }
            
            // data tabel dengan border dan padding
            PdfPCell dataCell;
            for (int row = 0; row < table.getRowCount(); row++) {
                for (int col = 0; col < table.getColumnCount(); col++) {
                    Object value = table.getValueAt(row, col);
                    String cellValue = value != null ? value.toString() : "";
                    dataCell = new PdfPCell(new Phrase(cellValue, FONT_NORMAL));
                    dataCell.setPadding(5);
                    
                    // rata tengah untuk kolom angka
                    if (col > 1 && isNumeric(cellValue)) {
                        dataCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    }
                    
                    pdfTable.addCell(dataCell);
                }
            }
            
            document.add(pdfTable);
            
            // footer summary total
            if (footerInfo != null && !footerInfo.isEmpty()) {
                document.add(Chunk.NEWLINE);
                for (Map.Entry<String, String> entry : footerInfo.entrySet()) {
                    Paragraph footer = new Paragraph(entry.getKey() + ": " + entry.getValue(), FONT_NORMAL);
                    footer.setAlignment(Element.ALIGN_LEFT);
                    document.add(footer);
                }
            }
            
            document.close();
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            views.dialog.info.ModalGagal.showGagal(null, "Gagal Export PDF", 
                    "Gagal menyimpan file PDF: " + e.getMessage());
            return false;
        }
    }
    
    // export jtable ke pdf sederhana tanpa header kompleks
    public static boolean exportToPDFSimple(JTable table, String namaFile, String judulLaporan) {
        return exportToPDF(table, namaFile, judulLaporan, null, null);
    }
    
    // cek apakah string adalah angka
    private static boolean isNumeric(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }
        try {
            Double.parseDouble(str.replace("%", "").replace(",", ""));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
