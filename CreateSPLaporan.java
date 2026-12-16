import java.sql.*;

public class CreateSPLaporan {
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_siap", "root", "ala251105");
            Statement stmt = conn.createStatement();
            
            System.out.println("Creating stored procedures for Laporan Absensi...\n");
            
            // 1. SP Laporan Rekap Harian
            System.out.println("1. Creating sp_laporan_rekap_harian...");
            stmt.execute("DROP PROCEDURE IF EXISTS sp_laporan_rekap_harian");
            stmt.execute(
                "CREATE PROCEDURE sp_laporan_rekap_harian(" +
                "    IN p_tanggal DATE, " +
                "    IN p_id_kelas VARCHAR(36) " +
                ") " +
                "BEGIN " +
                "    SELECT tanggal, nis, nama_lengkap, nama_kelas, " +
                "        TIME(berangkat_pada) AS waktu_berangkat, " +
                "        TIME(pulang_pada) AS waktu_pulang, " +
                "        status " +
                "    FROM view_data_absensi " +
                "    WHERE tanggal = p_tanggal " +
                "        AND (p_id_kelas IS NULL OR id_kelas = p_id_kelas) " +
                "    ORDER BY nama_kelas ASC, nama_lengkap ASC; " +
                "END"
            );
            System.out.println("   ✓ Created");
            
            // 2. SP Laporan Rekap Bulanan
            System.out.println("2. Creating sp_laporan_rekap_bulanan...");
            stmt.execute("DROP PROCEDURE IF EXISTS sp_laporan_rekap_bulanan");
            stmt.execute(
                "CREATE PROCEDURE sp_laporan_rekap_bulanan(" +
                "    IN p_dari_tanggal DATE, " +
                "    IN p_sampai_tanggal DATE, " +
                "    IN p_id_kelas VARCHAR(36) " +
                ") " +
                "BEGIN " +
                "    SELECT nis, nama_lengkap, nama_kelas, " +
                "        SUM(CASE WHEN status = 'Hadir' THEN 1 ELSE 0 END) AS total_hadir, " +
                "        SUM(CASE WHEN status = 'Terlambat' THEN 1 ELSE 0 END) AS total_terlambat, " +
                "        SUM(CASE WHEN status = 'Sakit' THEN 1 ELSE 0 END) AS total_sakit, " +
                "        SUM(CASE WHEN status = 'Izin' THEN 1 ELSE 0 END) AS total_izin, " +
                "        SUM(CASE WHEN status = 'Alpa' THEN 1 ELSE 0 END) AS total_alpa " +
                "    FROM view_data_absensi " +
                "    WHERE tanggal BETWEEN p_dari_tanggal AND p_sampai_tanggal " +
                "        AND (p_id_kelas IS NULL OR id_kelas = p_id_kelas) " +
                "    GROUP BY nis, nama_lengkap, nama_kelas " +
                "    ORDER BY nama_kelas ASC, nama_lengkap ASC; " +
                "END"
            );
            System.out.println("   ✓ Created");
            
            // 3. SP Laporan Per Siswa
            System.out.println("3. Creating sp_laporan_per_siswa...");
            stmt.execute("DROP PROCEDURE IF EXISTS sp_laporan_per_siswa");
            stmt.execute(
                "CREATE PROCEDURE sp_laporan_per_siswa(" +
                "    IN p_id_siswa VARCHAR(36), " +
                "    IN p_dari_tanggal DATE, " +
                "    IN p_sampai_tanggal DATE " +
                ") " +
                "BEGIN " +
                "    SELECT tanggal, " +
                "        TIME(berangkat_pada) AS waktu_berangkat, " +
                "        TIME(pulang_pada) AS waktu_pulang, " +
                "        status " +
                "    FROM view_data_absensi " +
                "    WHERE id_siswa = p_id_siswa " +
                "        AND tanggal BETWEEN p_dari_tanggal AND p_sampai_tanggal " +
                "    ORDER BY tanggal ASC; " +
                "END"
            );
            System.out.println("   ✓ Created");
            
            // 4. SP Laporan Per Kelas
            System.out.println("4. Creating sp_laporan_per_kelas...");
            stmt.execute("DROP PROCEDURE IF EXISTS sp_laporan_per_kelas");
            stmt.execute(
                "CREATE PROCEDURE sp_laporan_per_kelas(" +
                "    IN p_dari_tanggal DATE, " +
                "    IN p_sampai_tanggal DATE " +
                ") " +
                "BEGIN " +
                "    SELECT  " +
                "        v.nama_kelas, " +
                "        COUNT(DISTINCT v.id_siswa) AS total_siswa, " +
                "        SUM(CASE WHEN v.status = 'Hadir' THEN 1 ELSE 0 END) AS total_hadir, " +
                "        SUM(CASE WHEN v.status = 'Terlambat' THEN 1 ELSE 0 END) AS total_terlambat, " +
                "        SUM(CASE WHEN v.status = 'Sakit' THEN 1 ELSE 0 END) AS total_sakit, " +
                "        SUM(CASE WHEN v.status = 'Izin' THEN 1 ELSE 0 END) AS total_izin, " +
                "        SUM(CASE WHEN v.status = 'Alpa' THEN 1 ELSE 0 END) AS total_alpa, " +
                "        ROUND((SUM(CASE WHEN v.status IN ('Hadir', 'Terlambat') THEN 1 ELSE 0 END) * 100.0) / " +
                "            NULLIF(COUNT(*), 0), 1) AS persentase_kehadiran " +
                "    FROM view_data_absensi v " +
                "    WHERE v.tanggal BETWEEN p_dari_tanggal AND p_sampai_tanggal " +
                "    GROUP BY v.nama_kelas, v.id_kelas " +
                "    ORDER BY v.nama_kelas ASC; " +
                "END"
            );
            System.out.println("   ✓ Created");
            
            System.out.println("\n✓ All stored procedures created successfully!");
            
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
