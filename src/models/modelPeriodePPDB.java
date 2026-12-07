/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.UUID;

/**
 *
 * @author Al
 */
public class modelPeriodePPDB {
    private String idPeriode;
    private int kuota;
    private String status;
    private String linkSpreadsheet;
    private String sinkronTerakhir;
    private String idTahun;

    public modelPeriodePPDB() {
    }

    public modelPeriodePPDB(String idPeriode, int kuota, String status, 
                            String linkSpreadsheet, String sinkronTerakhir, String idTahun) {
        this.idPeriode = idPeriode;
        this.kuota = kuota;
        this.status = status;
        this.linkSpreadsheet = linkSpreadsheet;
        this.sinkronTerakhir = sinkronTerakhir;
        this.idTahun = idTahun;
    }

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode() {
        this.idPeriode = UUID.randomUUID().toString();
    }

    public int getKuota() {
        return kuota;
    }

    public void setKuota(int kuota) {
        this.kuota = kuota;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLinkSpreadsheet() {
        return linkSpreadsheet;
    }

    public void setLinkSpreadsheet(String linkSpreadsheet) {
        this.linkSpreadsheet = linkSpreadsheet;
    }

    public String getSinkronTerakhir() {
        return sinkronTerakhir;
    }

    public void setSinkronTerakhir(String sinkronTerakhir) {
        this.sinkronTerakhir = sinkronTerakhir;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }
    
    
}
