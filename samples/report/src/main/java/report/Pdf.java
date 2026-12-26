package report;

import java.io.File;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

/** 位置を、紙の左上からのミリで書けるようにする */
public class Pdf implements AutoCloseable {
    // #region mm
    /** PDF の長さの単位は、1/72 インチ。1 インチは 25.4 mm */
    static float pt(double mm) { return (float) (mm * 72 / 25.4); }
    // #endregion mm

    final PDDocument doc = new PDDocument();
    final PDFont font;
    PDPageContentStream out;
    float height;

    public Pdf() throws IOException { font = PDType0Font.load(doc, new File("fonts/BIZUDGothic-Regular.ttf")); }

    void page() throws IOException {
        if (out != null) out.close();
        var page = new PDPage(PDRectangle.A4);
        doc.addPage(page);
        height = page.getMediaBox().getHeight();
        out = new PDPageContentStream(doc, page);
    }

    // #region text
    /** x、y は、紙の左上から文字の左下までのミリ。PDF は左下が 0 で、上へ行くほど大きいので、ひっくり返す */
    void text(double x, double y, float size, String s) throws IOException {
        out.beginText();
        out.setFont(font, size);
        out.newLineAtOffset(pt(x), height - pt(y));
        out.showText(s);
        out.endText();
    }

    /** その大きさの文字で書いたときの幅(ミリ)。1000 で割るのは、文字の幅が 1/1000 の単位で書いてあるため */
    double width(float size, String s) throws IOException { return font.getStringWidth(s) / 1000 * size * 25.4 / 72; }

    void right(double x, double y, float size, String s) throws IOException { text(x - width(size, s), y, size, s); }
    // #endregion text

    void line(double x1, double y1, double x2, double y2) throws IOException {
        out.moveTo(pt(x1), height - pt(y1));
        out.lineTo(pt(x2), height - pt(y2));
        out.stroke();
    }

    void save(String file) throws IOException {
        if (out != null) out.close();
        out = null;
        doc.save(file);
    }

    @Override public void close() throws IOException { doc.close(); }
}
