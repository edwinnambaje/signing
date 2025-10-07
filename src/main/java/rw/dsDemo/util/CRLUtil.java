/* By Gilbert Bizimana */
package rw.dsDemo.util;
import org.bouncycastle.asn1.ASN1InputStream;
import org.bouncycastle.asn1.ASN1Sequence;
import org.bouncycastle.asn1.DEROctetString;
import org.bouncycastle.asn1.x509.DistributionPoint;
import org.bouncycastle.asn1.x509.DistributionPointName;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.KeyStore;
import java.security.Security;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

public class CRLUtil {

    static {

        Security.addProvider(new BouncyCastleProvider());
    }

    public static List<String> extractCRLUrls(X509Certificate cert) throws Exception {
        List<String> crlUrls = new ArrayList<>();

        byte[] crlExtensionValue = cert.getExtensionValue("2.5.29.31");

        if (crlExtensionValue != null) {
            ASN1InputStream asn1InputStream = new ASN1InputStream(crlExtensionValue);
            DEROctetString octetString = (DEROctetString) asn1InputStream.readObject();
            ASN1Sequence crlSequence = (ASN1Sequence) new ASN1InputStream(octetString.getOctets()).readObject();
            for (int i = 0; i < crlSequence.size(); i++) {
                DistributionPoint crlDistPoint = DistributionPoint.getInstance(crlSequence.getObjectAt(i));
                DistributionPointName dpn = crlDistPoint.getDistributionPoint();
                if (dpn != null && dpn.getType() == DistributionPointName.FULL_NAME) {
                    GeneralNames fullName = (GeneralNames) dpn.getName();
                    for (GeneralName generalName : fullName.getNames()) {
                        if (generalName.getTagNo() == GeneralName.uniformResourceIdentifier) {
                            String url = generalName.getName().toString();
                            crlUrls.add(url);
                        }
                    }
                }
            }
        }

        return crlUrls;
    }

    public static boolean checkCRLValidity(String crlUrl) throws IOException, NamingException {
        boolean isValid = false;

        if (crlUrl.startsWith("http://") || crlUrl.startsWith("https://")) {
            isValid = checkHttpCRL(crlUrl);
        } else if (crlUrl.startsWith("ldap://")) {
            isValid = checkLdapCRL(crlUrl);
        }

        return isValid;
    }

    private static boolean checkHttpCRL(String crlUrl) throws IOException {
        try {
            URL url = new URL(crlUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();
            return responseCode == HttpURLConnection.HTTP_OK;
        } catch (MalformedURLException e) {
            System.out.println("Invalid URL: " + crlUrl);
            return false;
        }
    }

    private static boolean checkLdapCRL(String crlUrl) throws NamingException {
        try {
            DirContext ctx = new InitialDirContext();
            ctx.getAttributes(crlUrl);
            return true;
        } catch (NamingException e) {
            System.out.println("Failed to connect to LDAP server: " + crlUrl);
            return false;
        }
    }

    public static X509Certificate loadCertificateFromPfx(String pfxFilePath, String password) throws Exception {
        KeyStore keystore = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(pfxFilePath)) {
            keystore.load(fis, password.toCharArray());
        }
        X509Certificate cert = (X509Certificate) keystore.getCertificate(keystore.aliases().nextElement());
        return cert;
    }
}


