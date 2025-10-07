/* By Gilbert Bizimana */
package rw.dsDemo.util;
import rw.dsDemo.Authentication.passwordCheck.CertificateOwnershipVerifier;

import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Enumeration;

public class certificateCNutils {

    public static String getCommonNameFromPfx(String pfxFilePath, String password) throws Exception {
        if (CertificateOwnershipVerifier.verifyCertificateOwnership(pfxFilePath, password)) {
            System.out.println("Certificate ownership successfully verified.");
        } else {
            throw new RuntimeException("Wrong password!!!!!!.");
        }

        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        try (FileInputStream fis = new FileInputStream(pfxFilePath)) {
            keyStore.load(fis, password.toCharArray());
        }
        Enumeration<String> aliases = keyStore.aliases();
        while (aliases.hasMoreElements()) {
            String alias = aliases.nextElement();

            if (keyStore.isKeyEntry(alias)) {
                Certificate[] chain = keyStore.getCertificateChain(alias);
                if (chain != null && chain.length > 0 && chain[0] instanceof X509Certificate) {
                    X509Certificate cert = (X509Certificate) chain[0];
                    return extractCommonName(cert);
                }
            } else if (keyStore.isCertificateEntry(alias)) {
                Certificate cert = keyStore.getCertificate(alias);
                if (cert instanceof X509Certificate) {
                    return extractCommonName((X509Certificate) cert);
                }
            }
        }

        throw new Exception("No certificate found in the PFX file.");
    }
    private static String extractCommonName(X509Certificate certificate) throws Exception {
        String subjectDN = certificate.getSubjectX500Principal().getName();
        LdapName ldapName = new LdapName(subjectDN);
        for (Rdn rdn : ldapName.getRdns()) {
            if ("CN".equalsIgnoreCase(rdn.getType())) {
                return rdn.getValue().toString();
            }
        }

        throw new Exception("Common Name (CN) not found in the certificate.");
    }
}
