package rw.dsDemo.service;


import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import rw.dsDemo.Exception.FileStorageException;
import rw.dsDemo.dto.CertificateDetails;

import javax.security.auth.x500.X500Principal;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Enumeration;
import java.util.List;

@Component
public class PFXCertificateDetailsExtractor {

    private FileStorageService fileStorageService = new FileStorageService();
   // String uploadDirPath="D:\\PKI_Dev\\EDS\\Resources\\UploadedCerts";
  //  String UserId = "U0102";
    public CertificateDetails extractCertificateDetails(MultipartFile file, String password) {
        CertificateDetails details = new CertificateDetails();

        try (InputStream inputStream = file.getInputStream()) {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(inputStream, password.toCharArray());

            Enumeration<String> aliases = keyStore.aliases();
            if (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                Certificate cert = keyStore.getCertificate(alias);
                if (cert instanceof X509Certificate) {
                    X509Certificate x509Cert = (X509Certificate) cert;
                     details.setEmail(getEmailFromCertificate(x509Cert));
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                    details.setIssueDate(dateFormat.format(x509Cert.getNotBefore()));
                    details.setExpirationDate(dateFormat.format(x509Cert.getNotAfter()));
                }
            }
        } catch (IOException e) {
            if (e.getMessage().contains("keystore password was incorrect")) {
            //    fileStorageService.deleteFolder(uploadDirPath, UserId);
                throw new FileStorageException("The provided keystore password is incorrect. Please try again.");
            } else {
                throw new FileStorageException("An error occurred while reading the keystore file.", e);
            }
        } catch (Exception e) {
            throw new FileStorageException("An unexpected error occurred while processing the certificate.", e);
        }

        return details;
    }

    private String getEmailFromCertificate(X509Certificate certificate) {
        try {
            Collection<List<?>> altNames = certificate.getSubjectAlternativeNames();
            if (altNames != null) {
                for (List<?> altName : altNames) {
                    if (altName.get(0).equals(1)) {
                        return (String) altName.get(1);
                    }
                }
            }

            X500Principal principal = certificate.getSubjectX500Principal();
            String[] dnComponents = principal.getName().split(",");
            for (String component : dnComponents) {
                if (component.trim().startsWith("EMAILADDRESS=")) {
                    return component.trim().substring("EMAILADDRESS=".length());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
