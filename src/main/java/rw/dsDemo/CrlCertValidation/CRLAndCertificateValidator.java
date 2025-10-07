package rw.dsDemo.CrlCertValidation;

import com.sg.openews.api.crypto.CRLValidateParameter;
import com.sg.openews.api.crypto.SGCertValidator;
import com.sg.openews.api.crypto.SGFile;
import com.sg.openews.api.exception.CertValidatorException;
import com.sg.openews.api.exception.SGCryptoException;
import com.sg.openews.api.key.SGCertificate;
import com.sg.openews.api.key.SGCertificateFactory;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.*;

import org.bouncycastle.asn1.ASN1InputStream;
import org.bouncycastle.asn1.ASN1Primitive;
import org.bouncycastle.asn1.x509.CRLDistPoint;
import org.bouncycastle.asn1.x509.DistributionPoint;
import org.bouncycastle.asn1.x509.DistributionPointName;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import rw.dsDemo.Exception.FileStorageException;
import rw.dsDemo.connection.Api;
import rw.dsDemo.connection.VAConnection;



public class CRLAndCertificateValidator {

  /*  @Value("${va.api.url}")
    private static String OcspApiUrl;

    @Value("${va.api.key}")
    private static String OcspApiKey;*/


    private static final String OcspApiUrl = "https://va.govca.rw/va-service";
    private static final String OcspApiKey = "DF8636ACF8CB4C28";

    private static final String CApath="C:\\Users\\Administrator\\Desktop\\Demo20032025\\Resources\\rootcaCert\\CA_Certificate.der";
    public static boolean areCRLsAvailable(String caCertificatePath, String crlFolderPath, String pfxCertPath, String pfxPassword) {
        try {
            X509Certificate caCertificate = loadCertificate(caCertificatePath);
            List<String> caCrlUrls = getCrlDistributionPoints(caCertificate);

            if (caCrlUrls.isEmpty()) {
                System.out.println("CRL distribution points missing in CA certificate.");
                return false;
            }

            // Check CRLs for the certificate from PFX file as well
            X509Certificate pfxCertificate = loadCertificateFromPFX(pfxCertPath, pfxPassword);
            List<String> pfxCrlUrls = getCrlDistributionPoints(pfxCertificate);

            if (pfxCrlUrls.isEmpty()) {
                System.out.println("CRL distribution points missing in PFX certificate.");
                return false;
            }

            // Combine CRL URLs from CA certificate and PFX certificate
            List<String> allCrlUrls = new ArrayList<>(caCrlUrls);
            allCrlUrls.addAll(pfxCrlUrls);

            return checkCrlFilesExist(allCrlUrls, crlFolderPath);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }



    public static boolean areCRLsAvailable(String caCertificatePath, String crlFolderPath, MultipartFile pfxCertFile, String pfxPassword) {
        try {
            // Load the CA certificate from the provided path
            X509Certificate caCertificate = loadCertificate(caCertificatePath);
            List<String> caCrlUrls = getCrlDistributionPoints(caCertificate);

            if (caCrlUrls.isEmpty()) {
                System.out.println("CRL distribution points missing in CA certificate.");
                return false;
            }

            // Load the PFX certificate from MultipartFile instead of a path
            X509Certificate pfxCertificate = loadCertificateFromPFX(pfxCertFile, pfxPassword);
            List<String> pfxCrlUrls = getCrlDistributionPoints(pfxCertificate);

            if (pfxCrlUrls.isEmpty()) {
                System.out.println("CRL distribution points missing in PFX certificate.");
                return false;
            }

            // Combine CRL URLs from CA certificate and PFX certificate
            List<String> allCrlUrls = new ArrayList<>(caCrlUrls);
            allCrlUrls.addAll(pfxCrlUrls);

            // Check if the CRL files exist for the combined URLs
            return checkCrlFilesExist(allCrlUrls, crlFolderPath);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    /// /////////////////////


    private static X509Certificate loadCertificateFromPFX(MultipartFile pfxCertFile, String pfxPassword) throws Exception {
        if (pfxCertFile == null || pfxCertFile.isEmpty()) {
            throw new IllegalArgumentException("PFX certificate file is empty or not provided.");
        }

        try (InputStream inputStream = pfxCertFile.getInputStream()) {
            // Initialize KeyStore with PKCS12 format
            KeyStore keyStore = KeyStore.getInstance("PKCS12");

            // Load the PFX file directly from MultipartFile input stream
            keyStore.load(inputStream, pfxPassword.toCharArray());

            // Retrieve certificate alias and fetch the certificate
            Enumeration<String> aliases = keyStore.aliases();
            if (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                Certificate cert = keyStore.getCertificate(alias);
                if (cert instanceof X509Certificate) {
                    return (X509Certificate) cert;
                } else {
                    throw new Exception("Certificate in the PFX file is not an X509 certificate.");
                }
            } else {
                throw new Exception("No certificates found in the PFX file.");
            }
        } catch (Exception e) {
            // Handle errors related to loading the PFX file
            throw new Exception("Error loading certificate from PFX file.", e);
        }
    }


    /// /////////////////






    private static X509Certificate loadCertificateFromPFXByteArray(byte[] pfxCertBytes, String pfxPassword) throws Exception {
        if (pfxCertBytes == null || pfxCertBytes.length == 0) {
            throw new IllegalArgumentException("PFX byte array cannot be null or empty.");
        }

        try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(pfxCertBytes)) {
            // Initialize KeyStore with PKCS12 format
            KeyStore keyStore = KeyStore.getInstance("PKCS12");

            // Attempt to load the PFX file into the KeyStore
            try {
                keyStore.load(byteArrayInputStream, pfxPassword.toCharArray());
            } catch (IOException e) {
                throw new IOException("Failed to load PFX byte array. Possibly due to an incorrect password or malformed PFX data.", e);
            }

            // Retrieve certificate alias and fetch the certificate
            Enumeration<String> aliases = keyStore.aliases();
            if (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                Certificate cert = keyStore.getCertificate(alias);
                if (cert instanceof X509Certificate) {
                    return (X509Certificate) cert;
                } else {
                    throw new Exception("Certificate in the PFX file is not an X509 certificate.");
                }
            } else {
                throw new Exception("No certificates found in the PFX byte array.");
            }
        } catch (IOException e) {
            // Handle IOException during reading or loading PFX byte array
            throw new IOException("Error reading PFX byte array.", e);
        } catch (GeneralSecurityException e) {
            // Handle security exceptions (KeyStore or certificate issues)
            throw new GeneralSecurityException("Error loading certificate from PFX byte array.", e);
        }
    }



    public static boolean ValidateCertificate(MultipartFile pfxCertFile, String pfxPassword, String crlFolderPath, String rootCaPath) throws Exception {
        try (InputStream pfxInputStream = pfxCertFile.getInputStream()) {
            // Load the PFX file into a KeyStore
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(pfxInputStream, pfxPassword.toCharArray());

            Enumeration<String> aliases = keyStore.aliases();
            if (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                Certificate cert = keyStore.getCertificate(alias);
                if (cert instanceof X509Certificate) {
                    X509Certificate x509Cert = (X509Certificate) cert;

                    // Extract the certificate bytes for SGCertificate creation
                    byte[] certBytes = x509Cert.getEncoded();

                    // Create SGCertificate from the extracted certificate bytes
                    SGCertificate sgCertificate = SGCertificateFactory.getInstance().generateCertificate(certBytes);

                    // Perform OCSP validation
                    //String certString = encodeCertificateToPEM(sgCertificate);
                    JSONObject jsonParam = new JSONObject();
                   // jsonParam.put("certString", certString);

                    VAConnection va = new VAConnection(OcspApiUrl, OcspApiKey);
                    String connectionResult = va.sendPost(jsonParam, Api.certValidOcsp);

                    JSONObject resJson = new JSONObject(connectionResult);
                    int code = resJson.getInt("code");
                    System.out.println("Are CRLs Available?:"+areCRLsAvailable(CApath, crlFolderPath,pfxCertFile, pfxPassword));
                    if (code == 2000) {
                        return true; // Certificate is valid
                    } else if (code == 1301) {
                        return false; // Certificate is revoked
                    } else {
                        // Fallback to CRL validation if OCSP validation is not conclusive
                        SGCertValidator certValidator = new SGCertValidator(SGCertValidator.TYPE_CRL);
                        CRLValidateParameter validateParam = new CRLValidateParameter(crlFolderPath);
                        validateParam.addTrustAnchor(loadSGCertificate(rootCaPath));
                        validateParam.setCacheUse(true);
                        certValidator.init(validateParam);


                         try {
                             certValidator.validate(sgCertificate);
                             return true;
                         } catch (CertValidatorException e) {
                             if(areCRLsAvailable(CApath, crlFolderPath,pfxCertFile, pfxPassword))
                             {
                             return false;
                             }else{
                                 return true;
                             }

                         }


                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error during OCSP validation: " + e.getMessage());
            throw new FileStorageException("Validation failed: Incorrect ID or random data.");

            // return false;
        }
        return true;
    }



    private static String encodeCertificateToPEM(X509Certificate certificate) throws Exception {
        String encodedCert = Base64.getEncoder().encodeToString(certificate.getEncoded());
        return "-----BEGIN CERTIFICATE-----\n" + encodedCert + "\n-----END CERTIFICATE-----";
    }


/*
    public static boolean OcspValidateCertificate(MultipartFile PFX_CERT_PATH, String PFX_PASSWORD, String CRL_FOLDER_PATH, String ROOT_CA_PATH) throws Exception {
        byte[] certBytes = extractCertificateBytesFromPFX(PFX_CERT_PATH, PFX_PASSWORD);
        SGCertificate certificate = SGCertificateFactory.getInstance().generateCertificate(certBytes);

        CRLValidateParameter validateParam = new CRLValidateParameter(CRL_FOLDER_PATH);
        validateParam.addTrustAnchor(loadSGCertificate(ROOT_CA_PATH));
        validateParam.setCacheUse(true);

        SGCertValidator certValidator = new SGCertValidator(SGCertValidator.TYPE_CRL);
        certValidator.init(validateParam);

        X509Certificate certificateForOcsp = loadCertificateFromPFX(PFX_CERT_PATH, PFX_PASSWORD);
        try {
            String certString = encodeCertificateToPEM(certificateForOcsp);

            JSONObject jsonParam = new JSONObject();
            jsonParam.put("certString", certString);

            VAConnection va = new VAConnection(OcspApiUrl, OcspApiKey);
            String connectionResult = va.sendPost(jsonParam, Api.certValidOcsp);

            JSONObject resJson = new JSONObject(connectionResult);
            if (resJson.getInt("code") == 2000) {
                return true;
            } else if (resJson.getInt("code") == 1301) {
                return false;
            } else {

                try {
                    certValidator.validate(certificate);
                    return true; // Certificate is valid
                } catch (CertValidatorException e) {
                    System.out.println("Certificate validation failed: " + e.getMessage());
                    return false; // Certificate is revoked or invalid
                }
            }


        } catch (Exception e) {
            return true;

        }




    }*/


    public static boolean validateCertificate(String PFX_CERT_PATH,String PFX_PASSWORD,String CRL_FOLDER_PATH,String ROOT_CA_PATH) throws SGCryptoException, IOException, CertValidatorException {
        byte[] certBytes = extractCertificateBytesFromPFX(PFX_CERT_PATH, PFX_PASSWORD);
        SGCertificate certificate = SGCertificateFactory.getInstance().generateCertificate(certBytes);

        CRLValidateParameter validateParam = new CRLValidateParameter(CRL_FOLDER_PATH);
        validateParam.addTrustAnchor(loadSGCertificate(ROOT_CA_PATH));
        validateParam.setCacheUse(true);

        SGCertValidator certValidator = new SGCertValidator(SGCertValidator.TYPE_CRL);
        certValidator.init(validateParam);

        try {
            certValidator.validate(certificate);
            return true; // Certificate is valid
        } catch (CertValidatorException e) {
            System.out.println("Certificate validation failed: " + e.getMessage());
            return false; // Certificate is revoked or invalid
        }
    }

    public static SGCertificate loadSGCertificate(String certPath) throws IOException, SGCryptoException {
        System.out.println("Loading SGCertificate from: " + certPath);
        byte[] certBytes = SGFile.readBytes(certPath);
        return SGCertificateFactory.getInstance().generateCertificate(certBytes);
    }

    private static byte[] extractCertificateBytesFromPFX(String pfxPath, String pfxPassword) throws IOException {
        try {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(Files.newInputStream(Paths.get(pfxPath)), pfxPassword.toCharArray());
            String alias = keyStore.aliases().nextElement();
            Certificate cert = keyStore.getCertificate(alias);
            return cert.getEncoded();
        } catch (Exception e) {
            throw new IOException("Failed to extract certificate from PFX file: " + e.getMessage(), e);
        }
    }

    public static X509Certificate loadCertificate(String certPath) throws IOException, CertificateException {
        return (X509Certificate) java.security.cert.CertificateFactory.getInstance("X.509")
                .generateCertificate(Files.newInputStream(Paths.get(certPath)));
    }

    public static X509Certificate loadCertificateFromPFX(String pfxPath, String pfxPassword) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(Files.newInputStream(Paths.get(pfxPath)), pfxPassword.toCharArray());
        String alias = keyStore.aliases().nextElement();
        return (X509Certificate) keyStore.getCertificate(alias);
    }

    private static List<String> getCrlDistributionPoints(X509Certificate certificate) {
        List<String> crlUrls = new ArrayList<>();
        try {
            byte[] crldpExtension = certificate.getExtensionValue(Extension.cRLDistributionPoints.getId());
            if (crldpExtension != null) {
                try (ASN1InputStream asn1InputStream = new ASN1InputStream(crldpExtension)) {
                    ASN1Primitive derObject = asn1InputStream.readObject();
                    if (derObject instanceof org.bouncycastle.asn1.DEROctetString) {
                        byte[] octets = ((org.bouncycastle.asn1.DEROctetString) derObject).getOctets();
                        try (ASN1InputStream innerStream = new ASN1InputStream(octets)) {
                            ASN1Primitive innerObject = innerStream.readObject();
                            CRLDistPoint distPoint = CRLDistPoint.getInstance(innerObject);

                            for (DistributionPoint dp : distPoint.getDistributionPoints()) {
                                DistributionPointName dpName = dp.getDistributionPoint();
                                if (dpName != null && dpName.getType() == DistributionPointName.FULL_NAME) {
                                    GeneralNames generalNames = GeneralNames.getInstance(dpName.getName());
                                    for (GeneralName genName : generalNames.getNames()) {
                                        if (genName.getTagNo() == GeneralName.uniformResourceIdentifier) {
                                            String url = genName.getName().toString();
                                            System.out.println("Extracted CRL Distribution Point: " + url);
                                            crlUrls.add(url);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error extracting CRL distribution points: " + e.getMessage());
        }
        return crlUrls;
    }

    private static boolean checkCrlFilesExist(List<String> crlUrls, String crlFolderPath) {
        for (String crlUrl : crlUrls) {
            String crlFileNamePrefix = extractFileNameFromUrl(crlUrl).split(",c=RW")[0] + ",c=RW";
            File crlFolder = new File(crlFolderPath);
            File[] matchingFiles = crlFolder.listFiles((dir, name) -> name.startsWith(crlFileNamePrefix));
            System.out.println("CRL file not found for prefix: " + crlFileNamePrefix);
            if (matchingFiles == null || matchingFiles.length == 0) {
                System.out.println("CRL file not found for prefix: " + crlFileNamePrefix);
                return false;
            }
        }
        return true;
    }

    private static String extractFileNameFromUrl(String url) {
        if (url.contains("/")) {
            String fileName = url.substring(url.lastIndexOf('/') + 1);
            int queryIndex = fileName.indexOf('?');
            if (queryIndex != -1) {
                fileName = fileName.substring(0, queryIndex);
            }
            return fileName;
        }
        return url;
    }
}
