/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.util;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;

/**
 *
 * @author Al
 */
public class PanelStartupTracker {

    private static final List<SwingWorker<?, ?>> pemuatanAwal = new ArrayList<>();
    private static boolean mengumpulkan;
    private static long waktuPemuatanTerakhir;

    public static synchronized void mulaiPengumpulan() {
        pemuatanAwal.clear();
        mengumpulkan = true;
        waktuPemuatanTerakhir = System.currentTimeMillis();
    }

    public static synchronized void lacak(SwingWorker<?, ?> worker) {
        if (mengumpulkan && worker != null) {
            pemuatanAwal.add(worker);
            waktuPemuatanTerakhir = System.currentTimeMillis();
        }
    }

    public static synchronized boolean semuaSelesai() {
        if (!mengumpulkan) {
            return true;
        }
        for (SwingWorker<?, ?> worker : pemuatanAwal) {
            if (worker.getState() != SwingWorker.StateValue.DONE) {
                return false;
            }
        }
        return System.currentTimeMillis() - waktuPemuatanTerakhir >= 450;
    }

    public static synchronized void akhiriPengumpulan() {
        mengumpulkan = false;
        pemuatanAwal.clear();
    }
}
