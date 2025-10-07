package rw.dsDemo.service;

import com.sg.openews.api.SGKeyCode;
import com.sg.openews.api.crypto.SGBase64;
import com.sg.openews.api.exception.SGCertificateException;
import com.sg.openews.api.key.SGCertificate;
import com.sg.openews.api.key.SGPrivateKey;
import com.sg.openews.api.pkcs12.SGPKCS12;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import rw.dsDemo.Exception.FileStorageException;
import rw.dsDemo.VID.VIDvalidate;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.KeyStore;
import java.security.cert.X509Certificate;


@Service
public class PfxUploadingService {

    public VIDvalidate.KeyPairCert storeFileWithNewName(MultipartFile file, String path, String newFileName, String pwd,String id) {
        Path fileStorageLocation = Paths.get(path).toAbsolutePath().normalize();
        try {
            if (!Files.exists(fileStorageLocation)) {
                Files.createDirectories(fileStorageLocation);
            }
        } catch (IOException ex) {
            throw new FileStorageException("Could not create the directory: " + path, ex);
        }
        String fileName = StringUtils.cleanPath(newFileName);
        if (fileName.contains("..")) {
            throw new FileStorageException("Invalid file name containing path traversal characters: " + fileName);
        }
        Path targetLocation = fileStorageLocation.resolve(fileName);
        try {
            byte[] p12Bytes;
            try (InputStream inputStream = file.getInputStream()) {
                p12Bytes = inputStream.readAllBytes();
            }
            SGPKCS12 pkcs12 = new SGPKCS12();
            pkcs12.load(p12Bytes, pwd);
            SGCertificate sgCertificate = pkcs12.getCertificate(SGKeyCode.SIGN);
            if (sgCertificate == null) {
                throw new Exception("Failed to extract signing certificate from .pfx.");
            }
            SGPrivateKey sgPrivateKey = pkcs12.getPrivateKey(SGKeyCode.SIGN, pwd);
            if (sgPrivateKey == null) {
                throw new Exception("Failed to extract private key from .pfx.");
            }
            String random = SGBase64.encode(sgPrivateKey.getRandom());
            System.out.println("### Base64 Random data: " + random);
            try {
                sgCertificate.validateUser(id, random);
                System.out.println("Check identification successful.");
            } catch (SGCertificateException e) {
                throw new FileStorageException("Incorrect ID: The ID is not matching with the ID in the certificate. Please Enter");
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }
            return new VIDvalidate.KeyPairCert(sgPrivateKey, sgCertificate);
        } catch (Exception e) {
            System.err.println("Failed to load private key and certificate: " + e.getMessage());
            e.printStackTrace();
            throw new FileStorageException("Could not process the .pfx file: " + e.getMessage(), e);
        }
    }


    public String getSerialNumberFromPfx(MultipartFile file, String password) throws Exception {
        try (InputStream inputStream = file.getInputStream()) {
            // Load the keystore from the .pfx file
            KeyStore keystore = KeyStore.getInstance("PKCS12");
            keystore.load(inputStream, password.toCharArray());

            // Get the first alias in the keystore (assuming there is one certificate)
            String alias = keystore.aliases().nextElement();

            // Get the certificate from the keystore
            X509Certificate certificate = (X509Certificate) keystore.getCertificate(alias);

            // Get the serial number from the certificate
            return certificate.getSerialNumber().toString(16).toLowerCase();
        }
    }


    }


