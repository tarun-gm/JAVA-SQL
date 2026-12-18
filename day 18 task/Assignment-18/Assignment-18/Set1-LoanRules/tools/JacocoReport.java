import org.jacoco.core.analysis.*;
import org.jacoco.core.tools.ExecFileLoader;
import org.jacoco.report.*;
import org.jacoco.report.csv.CSVFormatter;
import org.jacoco.report.html.HTMLFormatter;
import java.io.File;
import java.io.FileOutputStream;

/** Minimal JaCoCo report generator (stand-in for `mvn jacoco:report` when Maven Central is unreachable). */
public class JacocoReport {
    public static void main(String[] a) throws Exception {
        File exec = new File(a[0]), classes = new File(a[1]), src = new File(a[2]), out = new File(a[3]);
        ExecFileLoader loader = new ExecFileLoader();
        loader.load(exec);
        CoverageBuilder cb = new CoverageBuilder();
        Analyzer an = new Analyzer(loader.getExecutionDataStore(), cb);
        an.analyzeAll(classes);
        IBundleCoverage bundle = cb.getBundle("Loan Rules");
        out.mkdirs();
        IReportVisitor html = new HTMLFormatter().createVisitor(new FileMultiReportOutput(new File(out, "html")));
        html.visitInfo(loader.getSessionInfoStore().getInfos(), loader.getExecutionDataStore().getContents());
        html.visitBundle(bundle, new DirectorySourceFileLocator(src, "UTF-8", 4));
        html.visitEnd();
        IReportVisitor csv = new CSVFormatter().createVisitor(new FileOutputStream(new File(out, "jacoco.csv")));
        csv.visitInfo(loader.getSessionInfoStore().getInfos(), loader.getExecutionDataStore().getContents());
        csv.visitBundle(bundle, null);
        csv.visitEnd();

        System.out.println("PACKAGE / CLASS                                   LINES            BRANCHES");
        for (IPackageCoverage p : bundle.getPackages()) {
            row(p.getName(), p.getLineCounter(), p.getBranchCounter());
            for (IClassCoverage c : p.getClasses()) row("   " + c.getName().substring(c.getName().lastIndexOf('/') + 1), c.getLineCounter(), c.getBranchCounter());
        }
        row("TOTAL", bundle.getLineCounter(), bundle.getBranchCounter());
    }
    static void row(String n, ICounter l, ICounter b) {
        System.out.printf("%-45s %3d/%-3d %6.1f%%   %3d/%-3d %6.1f%%%n", n,
            l.getCoveredCount(), l.getTotalCount(), l.getCoveredRatio() * 100,
            b.getCoveredCount(), b.getTotalCount(), b.getTotalCount() == 0 ? 100.0 : b.getCoveredRatio() * 100);
    }
}
