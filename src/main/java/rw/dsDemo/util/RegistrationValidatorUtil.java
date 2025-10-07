package rw.dsDemo.util;


import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;


public class RegistrationValidatorUtil {

    public static X509Certificate loadCertificate(String filePath) throws Exception {
        CertificateFactory factory = CertificateFactory.getInstance("X.509");
        try (java.io.InputStream inputStream = Files.newInputStream(Paths.get(filePath))) {
            return (X509Certificate) factory.generateCertificate(inputStream);
        }
    }

    public static void logCertificateDetails(X509Certificate certificate) {
        System.out.println("Certificate Subject: " + certificate.getSubjectDN());
        System.out.println("Certificate Issuer: " + certificate.getIssuerDN());
    }



    public static String encodeCertificateToPEM(X509Certificate certificate) throws Exception {
        StringBuilder pem = new StringBuilder();
        pem.append("-----BEGIN CERTIFICATE-----\n");
        pem.append(java.util.Base64.getMimeEncoder(64, "\n".getBytes())
                .encodeToString(certificate.getEncoded()));
        pem.append("\n-----END CERTIFICATE-----");
        return pem.toString();
    }
}
