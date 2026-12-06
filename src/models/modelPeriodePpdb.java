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
public class modelPeriodePpdb {
    private String idPeriode, kuota, status, linkForm, linkSpreadsheet, sinkronTerakhir, idTahun ;

    public modelPeriodePpdb() {
    }
    
    

    public modelPeriodePpdb(String idPeriode, String kuota, String status, String linkForm, String linkSpreadsheet, String sinkronTerakhir, String idTahun) {
        this.idPeriode = idPeriode;
        this.kuota = kuota;
        this.status = status;
        this.linkForm = linkForm;
        this.linkSpreadsheet = linkSpreadsheet;
        this.sinkronTerakhir = sinkronTerakhir;
        this.idTahun = idTahun;
    }
    
    

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode() {
        this.idPeriode =  UUID.randomUUID().toString();
    }

    public String getKuota() {
        return kuota;
    }

    public void setKuota(String kuota) {
        this.kuota = kuota;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLinkForm() {
        return linkForm;
    }

    public void setLinkForm(String linkForm) {
        this.linkForm = linkForm;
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
