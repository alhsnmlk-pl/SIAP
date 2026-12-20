/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Al
 */
public class koneksi {

    private static final String URL = "jdbc:mysql://localhost:3306/db_siap";
    private static final String USER = "root";
    private static final String PASSWORD = "ala251105";

    // buka koneksi tanpa dialog untuk proses latar belakang
    public static Connection getConnectionSenyap() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static Connection getConnection() {
        Connection conn = null;

        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal Terhubung", "Koneksi database gagal: " + e.getMessage());
        }
        return conn;
    }
}
