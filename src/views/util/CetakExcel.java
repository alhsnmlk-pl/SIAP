package views.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;
import javax.swing.JTable;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 *
 * @author Al
 */
public class CetakExcel {
    
    // export jtable ke excel dengan header lengkap
    public static boolean exportToExcel(JTable table, String namaFile, String judulLaporan,
                                       Map<String, String> infoLaporan, Map<String, String> footerInfo) {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Laporan");
            
            int rowNum = 0;
            
            // style untuk judul bold besar center
            CellStyle styleJudul = workbook.createCellStyle();
            Font fontJudul = workbook.createFont();
            fontJudul.setBold(true);
            fontJudul.setFontHeightInPoints((short) 16);
            styleJudul.setFont(fontJudul);
            styleJudul.setAlignment(HorizontalAlignment.CENTER);
            
            // style untuk subjudul bold medium
            CellStyle styleSubjudul = workbook.createCellStyle();
            Font fontSubjudul = workbook.createFont();
            fontSubjudul.setBold(true);
            fontSubjudul.setFontHeightInPoints((short) 12);
            styleSubjudul.setFont(fontSubjudul);
            styleSubjudul.setAlignment(HorizontalAlignment.CENTER);
            
            // style untuk info normal
            CellStyle styleInfo = workbook.createCellStyle();
            Font fontInfo = workbook.createFont();
            fontInfo.setFontHeightInPoints((short) 10);
            styleInfo.setFont(fontInfo);
            
            // style untuk header tabel bold background hijau putih
            CellStyle styleHeader = workbook.createCellStyle();
            Font fontHeader = workbook.createFont();
            fontHeader.setBold(true);
            fontHeader.setColor(IndexedColors.WHITE.getIndex());
            fontHeader.setFontHeightInPoints((short) 11);
            styleHeader.setFont(fontHeader);
            styleHeader.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
            styleHeader.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            styleHeader.setAlignment(HorizontalAlignment.CENTER);
            styleHeader.setVerticalAlignment(VerticalAlignment.CENTER);
            styleHeader.setBorderTop(BorderStyle.THIN);
            styleHeader.setBorderBottom(BorderStyle.THIN);
            styleHeader.setBorderLeft(BorderStyle.THIN);
            styleHeader.setBorderRight(BorderStyle.THIN);
            
            // style untuk data tabel border padding
            CellStyle styleData = workbook.createCellStyle();
            Font fontData = workbook.createFont();
            fontData.setFontHeightInPoints((short) 10);
            styleData.setFont(fontData);
            styleData.setBorderTop(BorderStyle.THIN);
            styleData.setBorderBottom(BorderStyle.THIN);
            styleData.setBorderLeft(BorderStyle.THIN);
            styleData.setBorderRight(BorderStyle.THIN);
            styleData.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // style untuk data angka center aligned
            CellStyle styleDataAngka = workbook.createCellStyle();
            styleDataAngka.cloneStyleFrom(styleData);
            styleDataAngka.setAlignment(HorizontalAlignment.CENTER);
            
            // header nama sekolah
            Row rowSekolah = sheet.createRow(rowNum++);
            Cell cellSekolah = rowSekolah.createCell(0);
            cellSekolah.setCellValue("MTs Darul Ulum Kepel");
            cellSekolah.setCellStyle(styleJudul);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, table.getColumnCount() - 1));
            
            // alamat
            Row rowAlamat = sheet.createRow(rowNum++);
            Cell cellAlamat = rowAlamat.createCell(0);
            cellAlamat.setCellValue("Jl. Raya Kepel, Kec. Kepel, Kab. Madrasah");
            CellStyle styleAlamat = workbook.createCellStyle();
            styleAlamat.setAlignment(HorizontalAlignment.CENTER);
            cellAlamat.setCellStyle(styleAlamat);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, table.getColumnCount() - 1));
            
            // baris kosong
            rowNum++;
            
            // judul laporan
            Row rowJudul = sheet.createRow(rowNum++);
            Cell cellJudul = rowJudul.createCell(0);
            cellJudul.setCellValue(judulLaporan);
            cellJudul.setCellStyle(styleSubjudul);
            sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, table.getColumnCount() - 1));
            
            // baris kosong
            rowNum++;
            
            // info laporan
            if (infoLaporan != null && !infoLaporan.isEmpty()) {
                for (Map.Entry<String, String> entry : infoLaporan.entrySet()) {
                    Row rowInfo = sheet.createRow(rowNum++);
                    Cell cellKey = rowInfo.createCell(0);
                    cellKey.setCellValue(entry.getKey());
                    cellKey.setCellStyle(styleInfo);
                    
                    Cell cellValue = rowInfo.createCell(1);
                    cellValue.setCellValue(": " + entry.getValue());
                    cellValue.setCellStyle(styleInfo);
                }
            }
            
            // tanggal cetak
            String tanggalCetak = new SimpleDateFormat("dd MMMM yyyy HH:mm 'WIB'").format(new Date());
            Row rowTanggal = sheet.createRow(rowNum++);
            Cell cellTanggal = rowTanggal.createCell(0);
            cellTanggal.setCellValue("Dicetak");
            cellTanggal.setCellStyle(styleInfo);
            Cell cellTanggalValue = rowTanggal.createCell(1);
            cellTanggalValue.setCellValue(": " + tanggalCetak);
            cellTanggalValue.setCellStyle(styleInfo);
            
            // baris kosong
            rowNum++;
            
            // header tabel
            Row headerRow = sheet.createRow(rowNum++);
            for (int col = 0; col < table.getColumnCount(); col++) {
                Cell headerCell = headerRow.createCell(col);
                headerCell.setCellValue(table.getColumnName(col));
                headerCell.setCellStyle(styleHeader);
            }
            
            // data tabel
            for (int row = 0; row < table.getRowCount(); row++) {
                Row dataRow = sheet.createRow(rowNum++);
                for (int col = 0; col < table.getColumnCount(); col++) {
                    Cell dataCell = dataRow.createCell(col);
                    Object value = table.getValueAt(row, col);
                    String cellValue = value != null ? value.toString() : "";
                    dataCell.setCellValue(cellValue);
                    
                    // gunakan style angka jika kolom lebih dari 2 dan berisi angka
                    if (col > 1 && isNumeric(cellValue)) {
                        dataCell.setCellStyle(styleDataAngka);
                    } else {
                        dataCell.setCellStyle(styleData);
                    }
                }
            }
            
            // footer summary
            if (footerInfo != null && !footerInfo.isEmpty()) {
                rowNum++;
                CellStyle styleBold = workbook.createCellStyle();
                Font fontBold = workbook.createFont();
                fontBold.setBold(true);
                styleBold.setFont(fontBold);
                
                for (Map.Entry<String, String> entry : footerInfo.entrySet()) {
                    Row footerRow = sheet.createRow(rowNum++);
                    Cell cellFooterKey = footerRow.createCell(0);
                    cellFooterKey.setCellValue(entry.getKey());
                    cellFooterKey.setCellStyle(styleBold);
                    
                    Cell cellFooterValue = footerRow.createCell(1);
                    cellFooterValue.setCellValue(": " + entry.getValue());
                    cellFooterValue.setCellStyle(styleInfo);
                }
            }
            
            // auto size kolom
            for (int col = 0; col < table.getColumnCount(); col++) {
                sheet.autoSizeColumn(col);
                // tambah sedikit padding
                int currentWidth = sheet.getColumnWidth(col);
                sheet.setColumnWidth(col, currentWidth + 1000);
            }
            
            // tulis ke file
            FileOutputStream outputStream = new FileOutputStream(namaFile);
            workbook.write(outputStream);
            workbook.close();
            outputStream.close();
            
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            views.dialog.info.ModalGagal.showGagal(null, "Gagal Export Excel",
                    "Gagal menyimpan file Excel: " + e.getMessage());
            return false;
        }
    }
    
    // export jtable ke excel sederhana tanpa header kompleks
    public static boolean exportToExcelSimple(JTable table, String namaFile, String judulLaporan) {
        return exportToExcel(table, namaFile, judulLaporan, null, null);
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
