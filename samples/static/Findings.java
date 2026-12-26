import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

/** 3 つの道具の結果(XML)を読み、同じ形で行の順に並べる */
public class Findings {
    record Finding(int line, String tool, String rule) {}

    static List<Element> read(String file, String tag) throws Exception {
        var out = new ArrayList<Element>();
        if (!new File(file).exists()) return out;
        var f = DocumentBuilderFactory.newInstance();
        f.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        var nodes = f.newDocumentBuilder().parse(new File(file)).getElementsByTagName(tag);
        for (int i = 0; i < nodes.getLength(); i++) out.add((Element) nodes.item(i));
        return out;
    }

    public static void main(String[] args) throws Exception {
        String t = args[0] + "/";
        var all = new ArrayList<Finding>();
        for (var e : read(t + "checkstyle-result.xml", "error")) {
            String s = e.getAttribute("source");
            all.add(new Finding(Integer.parseInt(e.getAttribute("line")), "Checkstyle", s.substring(s.lastIndexOf('.') + 1).replace("Check", "")));
        }
        for (var e : read(t + "pmd.xml", "violation")) {
            all.add(new Finding(Integer.parseInt(e.getAttribute("beginline")), "PMD", e.getAttribute("rule")));
        }
        for (var e : read(t + "spotbugsXml.xml", "BugInstance")) {
            var lines = e.getElementsByTagName("SourceLine");
            var last = (Element) lines.item(lines.getLength() - 1);
            all.add(new Finding(Integer.parseInt(last.getAttribute("start")), "SpotBugs", e.getAttribute("type")));
        }
        all.sort(java.util.Comparator.comparingInt(Finding::line).thenComparing(Finding::tool));
        for (var f : all) System.out.printf("%3d 行目  %-10s  %s%n", f.line(), f.tool(), f.rule());
        System.out.println("合わせて " + all.size() + " 件");
    }
}
