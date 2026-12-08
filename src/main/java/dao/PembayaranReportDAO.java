package dao;

import config.Database;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class PembayaranReportDAO {

    public void cetakKuitansi(int idPembayaran) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_PEMBAYARAN", idPembayaran);

        // Membaca file .jasper dari package report di dalam classpath project
        InputStream reportStream = getClass().getResourceAsStream("/report/kuitansi_pembayaran.jasper");

        try (Connection conn = Database.getConnection()) {
            JasperPrint jasperPrint;

            if (reportStream != null) {
                jasperPrint = JasperFillManager.fillReport(reportStream, params, conn);
            } else {
                // Cadangan jika file .jasper dibaca langsung dari folder report di luar project
                File fileJasper = new File("../SIKURSUS_REPORT/kuitansi_pembayaran.jasper");
                if (!fileJasper.exists()) {
                    throw new IllegalStateException("File kuitansi_pembayaran.jasper tidak ditemukan.");
                }
                jasperPrint = JasperFillManager.fillReport(fileJasper.getPath(), params, conn);
            }

            // false agar jendela aplikasi utama tidak tertutup saat viewer ditutup
            JasperViewer.viewReport(jasperPrint, false);
        }
    }
}