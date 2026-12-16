package util;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import model.pengguna;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JasperReportsContext;
import net.sf.jasperreports.engine.SimpleJasperReportsContext;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.design.JRAbstractMultiClassCompiler;
import net.sf.jasperreports.engine.design.JRCompiler;
import net.sf.jasperreports.swing.JRViewer;

public final class reportHelper {

    private static final String REPORT_RESOURCE_DIR = "/report/";
    private static final String REPORT_FILE_DIR = "src" + File.separator + "main"
            + File.separator + "resources" + File.separator + "report" + File.separator;

    private static final Map<String, JasperReport> TEMPLATE_CACHE = new ConcurrentHashMap<>();
    private static volatile SimpleJasperReportsContext reportContext;

    private reportHelper() {
    }

    /**
     * Compiler Java berbasis {@link ToolProvider#getSystemJavaCompiler()} agar
     * template JRXML dapat dikompilasi di JDK modern (termasuk JDK 25) tanpa
     * terhambat keterbatasan versi ECJ bawaan JasperReports 6.21.
     */
    public static class JdkJavaCompiler extends JRAbstractMultiClassCompiler {

        public JdkJavaCompiler(JasperReportsContext context) {
            super(context);
        }

        @Override
        public String compileClasses(File[] sourceFiles, String classpath) throws JRException {
            if (sourceFiles == null || sourceFiles.length == 0) {
                return null;
            }
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                throw new JRException("JDK JavaCompiler tidak tersedia pada runtime saat ini.");
            }

            DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
            StandardJavaFileManager fileManager = compiler.getStandardFileManager(
                    diagnostics, null, StandardCharsets.UTF_8);

            try {
                Iterable<? extends JavaFileObject> compilationUnits = fileManager
                        .getJavaFileObjectsFromFiles(Arrays.asList(sourceFiles));

                StringBuilder cp = new StringBuilder();
                if (classpath != null && !classpath.isBlank()) {
                    cp.append(classpath);
                }
                String appClasspath = System.getProperty("java.class.path");
                if (appClasspath != null && !appClasspath.isBlank()) {
                    if (cp.length() > 0) {
                        cp.append(File.pathSeparator);
                    }
                    cp.append(appClasspath);
                }

                List<String> options = new ArrayList<>();
                if (cp.length() > 0) {
                    options.add("-classpath");
                    options.add(cp.toString());
                }
                File outDir = sourceFiles[0].getParentFile();
                if (outDir != null) {
                    options.add("-d");
                    options.add(outDir.getAbsolutePath());
                }

                Boolean success = compiler.getTask(
                        null, fileManager, diagnostics, options, null, compilationUnits).call();
                if (Boolean.TRUE.equals(success)) {
                    return null;
                }

                StringBuilder errors = new StringBuilder();
                for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
                    errors.append(d.getKind()).append(": ")
                            .append(d.getMessage(null)).append('\n');
                }
                return errors.toString();
            } finally {
                try {
                    fileManager.close();
                } catch (IOException ignored) {
                    // Abaikan kegagalan menutup file manager setelah kompilasi selesai
                }
            }
        }
    }

    private static JasperReportsContext getReportContext() {
        SimpleJasperReportsContext ctx = reportContext;
        if (ctx == null) {
            synchronized (reportHelper.class) {
                ctx = reportContext;
                if (ctx == null) {
                    ctx = new SimpleJasperReportsContext();
                    if (ToolProvider.getSystemJavaCompiler() != null) {
                        ctx.setProperty(JRCompiler.COMPILER_PREFIX + "java",
                                JdkJavaCompiler.class.getName());
                    }
                    reportContext = ctx;
                }
            }
        }
        return ctx;
    }

    public static JasperReport compileTemplate(String namaFile) throws JRException {
        if (namaFile == null || namaFile.isBlank()) {
            throw new JRException("Nama file template laporan tidak boleh kosong.");
        }
        JasperReport cached = TEMPLATE_CACHE.get(namaFile);
        if (cached != null) {
            return cached;
        }

        try (InputStream in = bukaTemplateStream(namaFile)) {
            JasperReport compiled = JasperCompileManager.getInstance(getReportContext()).compile(in);
            TEMPLATE_CACHE.putIfAbsent(namaFile, compiled);
            return compiled;
        } catch (IOException e) {
            throw new JRException("Gagal membaca template laporan " + namaFile + ": " + e.getMessage(), e);
        }
    }

    private static InputStream bukaTemplateStream(String namaFile) throws JRException {
        InputStream cpStream = reportHelper.class.getResourceAsStream(REPORT_RESOURCE_DIR + namaFile);
        if (cpStream != null) {
            return cpStream;
        }

        File file = new File(REPORT_FILE_DIR + namaFile);
        if (file.isFile()) {
            try {
                return new FileInputStream(file);
            } catch (IOException e) {
                throw new JRException("Gagal membuka file template " + file.getAbsolutePath(), e);
            }
        }

        throw new JRException("Template laporan '" + namaFile + "' tidak ditemukan di classpath /report/ maupun di "
                + file.getPath() + ".");
    }

    public static JasperPrint isiLaporan(String namaFile, Map<String, Object> params, List<Map<String, ?>> rows)
            throws JRException {
        JasperReport report = compileTemplate(namaFile);
        Map<String, Object> paramCopy = params == null ? new HashMap<>() : new HashMap<>(params);
        JRDataSource dataSource = (rows == null || rows.isEmpty())
                ? new JREmptyDataSource(0)
                : new JRMapCollectionDataSource(rows);
        return JasperFillManager.getInstance(getReportContext()).fill(report, paramCopy, dataSource);
    }

    public static void tampilkanPreview(Window owner, String namaFile, Map<String, Object> params,
            List<Map<String, ?>> rows, String judulWindow) throws JRException {
        JasperPrint jp = isiLaporan(namaFile, params, rows);
        String judul = (judulWindow != null && !judulWindow.isBlank()) ? judulWindow : "Preview Laporan - SITRANS";
        JDialog previewDialog = new JDialog(owner, judul, Dialog.ModalityType.APPLICATION_MODAL);
        previewDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        previewDialog.getContentPane().setLayout(new BorderLayout());
        previewDialog.getContentPane().add(new JRViewer(jp), BorderLayout.CENTER);
        previewDialog.getRootPane().registerKeyboardAction(
                ev -> previewDialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        previewDialog.setSize(960, 720);
        previewDialog.setResizable(true);
        previewDialog.setLocationRelativeTo(owner);
        previewDialog.setVisible(true);
    }

    public static File eksporPdfKeFile(String namaFile, Map<String, Object> params, List<Map<String, ?>> rows,
            File targetFile) throws JRException {
        if (targetFile == null) {
            throw new JRException("File tujuan PDF tidak valid.");
        }
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        JasperPrint jp = isiLaporan(namaFile, params, rows);
        JasperExportManager.getInstance(getReportContext()).exportReportToPdfFile(jp, targetFile.getAbsolutePath());
        return targetFile;
    }

    public static void eksporPdfDenganDialog(Window owner, String namaFile, Map<String, Object> params,
            List<Map<String, ?>> rows, String defaultFileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        String namaAwal = (defaultFileName == null || defaultFileName.isBlank()) ? "Laporan_SITRANS.pdf"
                : defaultFileName;
        if (!namaAwal.toLowerCase().endsWith(".pdf")) {
            namaAwal += ".pdf";
        }
        chooser.setSelectedFile(new File(namaAwal));

        if (chooser.showSaveDialog(owner) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }

        if (file.exists()) {
            int timpa = JOptionPane.showConfirmDialog(owner,
                    "File \"" + file.getName() + "\" sudah ada. Timpa file?",
                    "Konfirmasi Simpan", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (timpa != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            eksporPdfKeFile(namaFile, params, rows, file);
            JOptionPane.showMessageDialog(owner,
                    "PDF berhasil disimpan di:\n" + file.getAbsolutePath(),
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (JRException ex) {
            JOptionPane.showMessageDialog(owner,
                    "Gagal mengekspor laporan ke PDF: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void tampilkanPilihanLaporan(Window owner, String namaFile, Map<String, Object> params,
            List<Map<String, ?>> rows, String judulWindow, String defaultFileName) {
        Object[] opsi = { "Preview (JasperViewer)", "Simpan ke PDF", "Batal" };
        int pilihan = JOptionPane.showOptionDialog(owner,
                "Pilih tindakan untuk dokumen JasperReports:",
                judulWindow == null || judulWindow.isBlank() ? "Laporan JasperReports" : judulWindow,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opsi,
                opsi[0]);

        if (pilihan == 0) {
            try {
                tampilkanPreview(owner, namaFile, params, rows, judulWindow);
            } catch (JRException ex) {
                JOptionPane.showMessageDialog(owner,
                        "Gagal membuka preview JasperReports: " + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        } else if (pilihan == 1) {
            eksporPdfDenganDialog(owner, namaFile, params, rows, defaultFileName);
        }
    }

    public static String namaPenggunaAktif() {
        pengguna p = session.getPengguna();
        if (p != null && p.getNamaLengkap() != null && !p.getNamaLengkap().isBlank()) {
            return p.getNamaLengkap().trim();
        }
        return "Administrator";
    }
}
