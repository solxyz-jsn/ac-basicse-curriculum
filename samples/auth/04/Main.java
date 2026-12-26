import java.io.StringReader;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/** SAML の証明書(アサーション)を作り、確かめる。形は実物より短くしてある(本番ではライブラリーを使う) */
public class Main {
    static final String SAML = "urn:oasis:names:tc:SAML:2.0:assertion";
    static final Instant NOW = Instant.parse("2026-12-08T09:00:00Z");
    static final Set<String> used = new HashSet<>();

    // #region assertion
    static String assertion(String id, String user, String audience, String until) {
        return """
                <Assertion xmlns="%s" ID="%s">
                  <Issuer>https://idp.customer.example</Issuer>
                  <Subject><NameID>%s</NameID></Subject>
                  <Conditions NotOnOrAfter="%s">
                    <AudienceRestriction><Audience>%s</Audience></AudienceRestriction>
                  </Conditions>
                </Assertion>""".formatted(SAML, id, user, until, audience);
    }
    // #endregion assertion

    static Document parse(String xml) throws Exception {
        var f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);    // 外部のファイルを読ませない
        return f.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    /** 顧客の認証サーバー(IdP)が署名する */
    static Document sign(String xml, KeyPair keys) throws Exception {
        Document doc = parse(xml);
        Element root = doc.getDocumentElement();
        root.setIdAttribute("ID", true);
        var f = XMLSignatureFactory.getInstance("DOM");
        var ref = f.newReference("#" + root.getAttribute("ID"), f.newDigestMethod(DigestMethod.SHA256, null),
                List.of(f.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null)), null, null);
        var info = f.newSignedInfo(
                f.newCanonicalizationMethod(CanonicalizationMethod.EXCLUSIVE, (C14NMethodParameterSpec) null),
                f.newSignatureMethod("http://www.w3.org/2001/04/xmldsig-more#rsa-sha256", null), List.of(ref));
        f.newXMLSignature(info, null).sign(new DOMSignContext(keys.getPrivate(), root));
        return doc;
    }

    // #region verify
    /** こちらのシステム(SP)が確かめる */
    static String verify(Document doc, PublicKey idpKey) throws Exception {
        Element root = doc.getDocumentElement();
        root.setIdAttribute("ID", true);
        var signature = doc.getElementsByTagNameNS("http://www.w3.org/2000/09/xmldsig#", "Signature").item(0);
        if (signature == null) return "断る: 署名がない";
        var context = new DOMValidateContext(idpKey, signature);    // 先に受け取ってある、顧客の公開鍵
        if (!XMLSignatureFactory.getInstance("DOM").unmarshalXMLSignature(context).validate(context)) {
            return "断る: 署名が合わない";
        }
        if (!"https://orders.example.com".equals(value(root, "Audience"))) return "断る: ほかのシステム宛て";
        Element conditions = (Element) root.getElementsByTagNameNS(SAML, "Conditions").item(0);
        if (!NOW.isBefore(Instant.parse(conditions.getAttribute("NotOnOrAfter")))) return "断る: 期限切れ";
        if (!used.add(root.getAttribute("ID"))) return "断る: 一度使ったもの";
        return "受け付ける: " + value(root, "NameID");
    }
    // #endregion verify

    static String value(Element root, String name) {
        return root.getElementsByTagNameNS(SAML, name).item(0).getTextContent();
    }

    public static void main(String[] args) throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair idp = generator.generateKeyPair();
        String me = "https://orders.example.com";
        String later = "2026-12-08T09:05:00Z";

        System.out.println(assertion("_a1", "sato@customer.example", me, later));
        System.out.println();

        Document ok = sign(assertion("_a1", "sato@customer.example", me, later), idp);
        System.out.println("正しいもの        " + verify(ok, idp.getPublic()));
        System.out.println("もう一度送った    " + verify(ok, idp.getPublic()));

        Document changed = sign(assertion("_a2", "sato@customer.example", me, later), idp);
        changed.getElementsByTagNameNS(SAML, "NameID").item(0).setTextContent("shacho@customer.example");
        System.out.println("名前を書き換えた  " + verify(changed, idp.getPublic()));

        System.out.println("別のシステム宛て  "
                + verify(sign(assertion("_a3", "sato@customer.example", "https://mail.example.com", later), idp), idp.getPublic()));
        System.out.println("6 分前に作られた  "
                + verify(sign(assertion("_a4", "sato@customer.example", me, "2026-12-08T08:59:00Z"), idp), idp.getPublic()));
        System.out.println("署名を外した      "
                + verify(parse(assertion("_a5", "shacho@customer.example", me, later)), idp.getPublic()));
    }
}
