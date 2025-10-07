package rw.dsDemo.service;

import com.sg.openews.api.SGKeyCode;
import com.sg.openews.api.crypto.SGBase64;
import com.sg.openews.api.crypto.SGFile;
import com.sg.openews.api.exception.SGCertificateException;
import com.sg.openews.api.key.SGCertificate;
import com.sg.openews.api.key.SGPrivateKey;
import com.sg.openews.api.pkcs12.SGPKCS12;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import rw.dsDemo.Exception.FileStorageException;
import rw.dsDemo.VID.VIDvalidate;


import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.KeyStore;
import java.security.cert.X509Certificate;

@Service
public class FileStorageService {
    @Autowired
    VIDvalidate viDvalidate;
    public void createFolder(String basePath, String folderName) {
        if (basePath.isEmpty()) {
            System.out.println("Base path cannot be empty!");
            return;
        }

        if (folderName.isEmpty()) {
            System.out.println("Folder name cannot be empty!");
            return;
        }

        // Combine base path and folder name
        File folder = new File(basePath);

        if (!folder.exists()) {
            if (folder.mkdirs()) { // Use mkdirs() to create the directory
                System.out.println("Folder \"" + folder.getAbsolutePath() + "\" created successfully!");
            } else {
                System.out.println("Failed to create the folder. Please check the path and permissions.");
            }
        } else {
            System.out.println("Folder \"" + folder.getAbsolutePath() + "\" already exists.");
        }
    }

    public void deleteFolder(String basePath, String folderName) {
        if (basePath.isEmpty()) {
            System.out.println("Base path cannot be empty!");
            return;
        }

        if (folderName.isEmpty()) {
            System.out.println("Folder name cannot be empty!");
            return;
        }

        // Combine base path and folder name to form the full folder path
        File folder = new File(basePath + File.separator + folderName);

        if (!folder.exists()) {
            System.out.println("Folder \"" + folder.getAbsolutePath() + "\" does not exist.");
            return;
        }

        if (deleteFolderRecursively(folder)) {
            System.out.println("Folder \"" + folder.getAbsolutePath() + "\" deleted successfully!");
        } else {
            System.out.println("Failed to delete the folder \"" + folder.getAbsolutePath() + "\". Please check permissions.");
        }
    }

    private static boolean deleteFolderRecursively(File folder) {
        if (folder.isDirectory()) {
            // Get all files and subfolders in the directory
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    // Recursively delete each file/subfolder
                    if (!deleteFolderRecursively(file)) {
                        return false;
                    }
                }
            }
        }

        // Delete the folder or file
        return folder.delete();
    }

  /*  public void storeFile(MultipartFile file, String path) {
        // Normalize the storage path and create directories if they don't exist
        Path fileStorageLocation = Paths.get(path).toAbsolutePath().normalize();

        try {
            Files.createDirectories(fileStorageLocation); // Ensure the directory exists
        } catch (IOException ex) {
            throw new FileStorageException("Could not create the directory: " + path, ex);
        }

        // Normalize file name
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());

        try {
            // Check if the file's name contains invalid characters
            if (fileName.contains("..")) {
                throw new FileStorageException("Sorry! Filename contains invalid path sequence " + fileName);
            }

            // Copy the file to the target location
            Path targetLocation = fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException ex) {
            throw new FileStorageException("Could not store file " + fileName + " at location " + path + ". Please try again!", ex);
        }
    }*/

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

    public void storeFile(MultipartFile file, String path, String newFileName) {
        // Normalize the storage path
        Path fileStorageLocation = Paths.get(path).toAbsolutePath().normalize();

        // Check if the directory exists before creating it
        if (!Files.exists(fileStorageLocation)) {
            try {
                Files.createDirectories(fileStorageLocation); // Ensure the directory exists
            } catch (IOException ex) {
                throw new FileStorageException("Could not create the directory: " + path, ex);
            }
        }

        // Ensure file name does not contain invalid characters
        String fileName = StringUtils.cleanPath(newFileName);
        if (fileName.contains("..")) {
            throw new FileStorageException("Sorry! Filename contains invalid path sequence " + fileName);
        }

        // Path for the new file with the serial number name
        Path targetLocation = fileStorageLocation.resolve(fileName);

        try {
            // If the file already exists, delete it before copying the new one (optional)
            if (Files.exists(targetLocation)) {
                Files.delete(targetLocation);
            }

            // Copy the file to the target location with the new file name
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException ex) {
            throw new FileStorageException("Could not store file " + fileName + " at location " + path + ". Please try again!", ex);
        }
    }





    public VIDvalidate.KeyPairCert storeFileWithNewName(MultipartFile file, String path, String newFileName, String pwd) {
        // Normalize the storage path
        Path fileStorageLocation = Paths.get(path).toAbsolutePath().normalize();

        // Ensure the directory exists
        try {
            if (!Files.exists(fileStorageLocation)) {
                Files.createDirectories(fileStorageLocation);
            }
        } catch (IOException ex) {
            throw new FileStorageException("Could not create the directory: " + path, ex);
        }

        // Clean and validate the file name
        String fileName = StringUtils.cleanPath(newFileName);
        if (fileName.contains("..")) {
            throw new FileStorageException("Invalid file name containing path traversal characters: " + fileName);
        }

        // Define the full target location
        Path targetLocation = fileStorageLocation.resolve(fileName);

        try {
            // Read the .pfx file bytes directly from the MultipartFile input stream
            byte[] p12Bytes;
            try (InputStream inputStream = file.getInputStream()) {
                p12Bytes = inputStream.readAllBytes();
            }

            // Load the PKCS12 file
            SGPKCS12 pkcs12 = new SGPKCS12();
            pkcs12.load(p12Bytes, pwd);

            // Extract the signing certificate
            SGCertificate sgCertificate = pkcs12.getCertificate(SGKeyCode.SIGN);
            if (sgCertificate == null) {
                throw new Exception("Failed to extract signing certificate from .pfx.");
            }

            // Extract the private key
            SGPrivateKey sgPrivateKey = pkcs12.getPrivateKey(SGKeyCode.SIGN, pwd);
            if (sgPrivateKey == null) {
                throw new Exception("Failed to extract private key from .pfx.");
            }

            // Successfully loaded the private key and certificate
            System.out.println("Successfully loaded private key and certificate from .pfx.");

            // Generate random data for VID check
            String random = SGBase64.encode(sgPrivateKey.getRandom());
            System.out.println("### Random size: " + sgPrivateKey.getRandom().length);
            System.out.println("### Base64 Random data: " + random);

            String idn = "1198380005574206";

            // Perform the VID Check
            try {
                sgCertificate.validateUser(idn, random);
                System.out.println("Check identification successful.");
            } catch (SGCertificateException e) {
                throw new FileStorageException("Validation failed: Incorrect ID or random data.");
            }

            // If validation succeeds, save the file to the target location
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }

            // Return the loaded key and certificate
            return new VIDvalidate.KeyPairCert(sgPrivateKey, sgCertificate);
        } catch (Exception e) {
            // Log the error and rethrow an appropriate exception
            System.err.println("Failed to load private key and certificate: " + e.getMessage());
            e.printStackTrace();
            throw new FileStorageException("Could not process the .pfx file: " + e.getMessage(), e);
        }
    }




/*
        try {
            // Read the .pfx file bytes
            byte[] p12Bytes = SGFile.readBytes(String.valueOf(targetLocation));

            // Load the PKCS12 file
            SGPKCS12 pkcs12 = new SGPKCS12();
            pkcs12.load(p12Bytes, pwd);

            // Extract the signing certificate
            SGCertificate sgCertificate = pkcs12.getCertificate(SGKeyCode.SIGN);
            if (sgCertificate == null) {
                throw new Exception("Failed to extract signing certificate from .pfx.");
            }

            // Extract the private key
            SGPrivateKey sgPrivateKey = pkcs12.getPrivateKey(SGKeyCode.SIGN, pwd);
            if (sgPrivateKey == null) {
                throw new Exception("Failed to extract private key from .pfx.");
            }

            // Return the key and certificate as a single object
            System.out.println("Successfully loaded private key and certificate from .pfx.");
            return new VIDvalidate.KeyPairCert(sgPrivateKey, sgCertificate);
        } catch (Exception e) {
            System.out.println("Failed to load private key and certificate: " + e.getMessage());
            e.printStackTrace();
            return null;
        }




        /// ///////////////////////////////


            // Copy the file to the target location with the new name
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }
         catch (IOException ex) {
            throw new FileStorageException("Could not store file " + fileName + " at location " + path + ". Please try again!", ex);
        }
    }
*/


    }


