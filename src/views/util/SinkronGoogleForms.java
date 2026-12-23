/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.util;

import config.GoogleFormsServices;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 *
 * @author Al
 */
public class SinkronGoogleForms {

    private static SwingWorker<Hasil, Void> proses;
    private static Hasil terakhir;
    private static final List<Consumer<Hasil>> penerima = new ArrayList<>();

    public static class Hasil {

        public List<String[]> data;
        public boolean berhasil;
        public int jumlahImpor;
        public int jumlahTidakValid;
        public int jumlahDuplikat;
    }

    // jalankan satu sinkronisasi untuk semua pemanggil
    public static void mulai(Consumer<Hasil> selesai) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> mulai(selesai));
            return;
        }
        penerima.add(selesai);
        if (proses != null) {
            return;
        }
        terakhir = null;
        proses = new SwingWorker<Hasil, Void>() {
            @Override
            protected Hasil doInBackground() {
                GoogleFormsServices layanan = new GoogleFormsServices();
                Hasil hasil = new Hasil();
                try {
                    hasil.data = layanan.ambilDataPendaftar();
                    hasil.berhasil = hasil.data != null;
                    hasil.jumlahImpor = layanan.getJumlahImpor();
                    hasil.jumlahTidakValid = layanan.getJumlahTidakValid();
                    hasil.jumlahDuplikat = layanan.getJumlahDuplikat();
                } catch (RuntimeException error) {
                    hasil.berhasil = false;
                }
                if (!hasil.berhasil) {
                    try {
                        hasil.data = layanan.ambilDataTersimpan();
                    } catch (RuntimeException error) {
                        hasil.data = null;
                    }
                }
                return hasil;
            }

            @Override
            protected void done() {
                Hasil hasil = new Hasil();
                try {
                    hasil = get();
                } catch (Exception error) {
                    hasil.berhasil = false;
                }
                terakhir = hasil;
                proses = null;
                List<Consumer<Hasil>> daftar = new ArrayList<>(penerima);
                penerima.clear();
                for (Consumer<Hasil> pemanggil : daftar) {
                    pemanggil.accept(hasil);
                }
            }
        };
        PanelStartupTracker.lacak(proses);
        proses.execute();
    }

    // muat daftar tanpa memulai sinkronisasi baru
    public static void ikutiAtauMuat(Consumer<Hasil> selesai) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> ikutiAtauMuat(selesai));
            return;
        }
        if (proses != null) {
            penerima.add(selesai);
            return;
        }
        if (terakhir != null) {
            selesai.accept(terakhir);
            return;
        }
        SwingWorker<Hasil, Void> pemuatTersimpan = new SwingWorker<Hasil, Void>() {
            @Override
            protected Hasil doInBackground() {
                Hasil hasil = new Hasil();
                try {
                    hasil.data = new GoogleFormsServices().ambilDataTersimpan();
                } catch (RuntimeException error) {
                    hasil.data = null;
                }
                return hasil;
            }

            @Override
            protected void done() {
                try {
                    selesai.accept(get());
                } catch (Exception error) {
                    selesai.accept(new Hasil());
                }
            }
        };
        PanelStartupTracker.lacak(pemuatTersimpan);
        pemuatTersimpan.execute();
    }
}
