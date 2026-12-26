package report;

import java.io.File;
import javax.imageio.ImageIO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.rendering.PDFRenderer;

/** PDF の 1 ページ目を画像にする:Preview 入力.pdf 出力.png */
public class Preview {
    public static void main(String[] args) throws Exception {
        try (var doc = Loader.loadPDF(new File(args[0]))) {
            ImageIO.write(new PDFRenderer(doc).renderImageWithDPI(0, 80), "png", new File(args[1]));
        }
    }
}
