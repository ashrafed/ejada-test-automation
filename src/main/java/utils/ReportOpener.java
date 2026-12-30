package utils;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

/** Opens the Allure report in the default browser when the run ends. */
public class ReportOpener {
    private static final File REPORT_FOLDER = new File("allure-report");
    private static final long RUN_START_TIME = System.currentTimeMillis();
    private static boolean isRegistered = false;

    /** SHAFT creates the report at the very end, so the report is opened when Java is about to close. */
    public static synchronized void openReportWhenRunEnds() {
        // The API and web tests both call this method, but the report must open only once
        if (!isRegistered && Boolean.parseBoolean(System.getProperty("openReportAfterRun"))) {
            isRegistered = true;
            Runtime.getRuntime().addShutdownHook(new Thread(ReportOpener::openReport));
        }
    }

    private static void openReport() {
        Optional<File> report = findReportOfThisRun();
        if (report.isEmpty()) {
            System.err.println("The Allure report was not created. Install Node.js (https://nodejs.org) and run again.");
            return;
        }
        String reportUrl = report.get().toPath().toUri().toString();
        System.out.println("Opening the Allure report: " + reportUrl);
        try {
            openInBrowser(reportUrl);
        } catch (IOException e) {
            System.err.println("Could not open the report. Open it manually: " + reportUrl);
        }
    }

    private static Optional<File> findReportOfThisRun() {
        File[] reports = REPORT_FOLDER.listFiles((folder, name) -> name.endsWith("AllureReport.html"));
        if (reports == null) {
            return Optional.empty();
        }
        return Arrays.stream(reports)
                .filter(report -> report.lastModified() >= RUN_START_TIME)
                .max(Comparator.comparingLong(File::lastModified));
    }

    private static void openInBrowser(String url) throws IOException {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
        } else if (os.contains("mac")) {
            new ProcessBuilder("open", url).start();
        } else {
            new ProcessBuilder("xdg-open", url).start();
        }
    }
}