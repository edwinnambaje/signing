package rw.dsDemo.service;

import java.io.FileInputStream;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import org.json.JSONObject;
import org.springframework.web.multipart.MultipartFile;
import rw.dsDemo.OcspCertValidation.MainClass;
import rw.dsDemo.connection.Api;
import rw.dsDemo.connection.VAConnection;

public class RegistrationService {

    private static final String API_URL = "https://va.govca.rw/va-service";
    private static final String API_KEY = "DF8636ACF8CB4C28";

    private X509Certificate loadCertificateFromPFX(String filePath, String password) throws Exception {
        KeyStore keystore = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(filePath)) {
            keystore.load(fis, password.toCharArray());
        }
        String alias = keystore.aliases().nextElement();
        return (X509Certificate) keystore.getCertificate(alias);
    }

    private Map<String, Object> doDnConvert(String dn) throws InvalidNameException {
        List<Rdn> rdns = new LdapName(dn).getRdns();
        String nm = getRdnValue(rdns, "SURNAME");
        String cn = getRdnValue(rdns, "CN");
        String o = getRdnValue(rdns, "O");

        Map<String, Object> result = new HashMap<>();
        result.put("name", nm);
        result.put("position", cn);
        result.put("authority", o);
        return result;
    }

    private String getRdnValue(List<Rdn> rdns, String type) {
        Optional<Rdn> rdnOptional = rdns.stream()
                .filter(rdn -> rdn.getType().equalsIgnoreCase(type))
                .findFirst();
        return rdnOptional.map(rdn -> (String) rdn.getValue()).orElse("Unknown");
    }

    private void validateCertificate(X509Certificate certificate) {
        try {
            String certString = encodeCertificateToPEM(certificate);

            JSONObject jsonParam = new JSONObject();
            jsonParam.put("certString", certString);

            VAConnection va = new VAConnection(API_URL, API_KEY);
            String connectionResult = va.sendPost(jsonParam, Api.certValidOcsp);

            JSONObject resJson = new JSONObject(connectionResult);
            if (resJson.getInt("code") != 2000) {
                System.out.println("Validation failed: " + resJson.getString("message"));
            } else {
                System.out.println("Validation successful.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String encodeCertificateToPEM(X509Certificate certificate) throws Exception {
        StringBuilder pem = new StringBuilder();
        pem.append("-----BEGIN CERTIFICATE-----\n");
        pem.append(java.util.Base64.getMimeEncoder(64, "\n".getBytes())
                .encodeToString(certificate.getEncoded()));
        pem.append("\n-----END CERTIFICATE-----");
        return pem.toString();
    }




}
