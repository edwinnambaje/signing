package rw.dsDemo.VID;

import com.sg.openews.api.SGAPI;
import com.sg.openews.api.SGKeyCode;
import com.sg.openews.api.crypto.SGBase64;
import com.sg.openews.api.crypto.SGFile;
import com.sg.openews.api.exception.SGCertificateException;
import com.sg.openews.api.key.SGCertificate;
import com.sg.openews.api.key.SGPrivateKey;
import com.sg.openews.api.pkcs12.SGPKCS12;

/**
 * VID Check Sample with support for .pfx file
 * Refined for better readability and error handling.
 *
 * @author redfox
 */
public class VIDvalidateMain {

    public static void main(String[] args) {
        SGAPI.init();
        // Path to the .pfx file and its password
        String pfxPath = "C:\\Users\\Administrator\\Desktop\\NewDemo\\Resources\\Certificates\\valid\\Gilbert_Bizimana.pfx";
        String pfxPassword = "uzamukundabigi12!@"; // Password for the .pfx file
        String idn = "1198380005574206"; // National ID or unique identifier

        // Load the private key and certificate from the .pfx file
        KeyPairCert result = loadPrivateKeyAndCertificateFromPfx(pfxPath, pfxPassword);
        if (result == null) {
            System.out.println("Failed to load the private key and certificate. Exiting.");
            return;
        }

        SGPrivateKey privateKey = result.privateKey;
        SGCertificate cert = result.certificate;

        // Generate and print random data for VID check
        String random = SGBase64.encode(privateKey.getRandom());
        System.out.println("### Random size: " + privateKey.getRandom().length);
        System.out.println("### Base64 Random data: " + random);


        // Perform the VID Check
        try {
            cert.validateUser(idn, random);
            System.out.println("Check identification successful.");
        } catch (SGCertificateException e) {
            System.out.println("Failed to validate identification.");
            e.printStackTrace();
        }
    }


    private static KeyPairCert loadPrivateKeyAndCertificateFromPfx(String pfxPath, String password) {
        try {
            // Read the .pfx file bytes
            byte[] p12Bytes = SGFile.readBytes(pfxPath);

            // Load the PKCS12 file
            SGPKCS12 pkcs12 = new SGPKCS12();
            pkcs12.load(p12Bytes, password);

            // Extract the signing certificate
            SGCertificate sgCertificate = pkcs12.getCertificate(SGKeyCode.SIGN);
            if (sgCertificate == null) {
                throw new Exception("Failed to extract signing certificate from .pfx.");
            }

            // Extract the private key
            SGPrivateKey sgPrivateKey = pkcs12.getPrivateKey(SGKeyCode.SIGN, password);
            if (sgPrivateKey == null) {
                throw new Exception("Failed to extract private key from .pfx.");
            }

            // Return the key and certificate as a single object
            System.out.println("Successfully loaded private key and certificate from .pfx.");
            return new KeyPairCert(sgPrivateKey, sgCertificate);
        } catch (Exception e) {
            System.out.println("Failed to load private key and certificate: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }



    /**
     * Converts a byte array to a hex string.
     *
     * @param byteArray The byte array to convert
     * @return The hex string representation of the byte array
     */
    public static String byteArrayToHex(byte[] byteArray) {
        if (byteArray == null || byteArray.length == 0) {
            return null;
        }

        StringBuilder sb = new StringBuilder(byteArray.length * 2);
        for (byte b : byteArray) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Helper class to store the private key and certificate.
     */
    private static class KeyPairCert {
        public SGPrivateKey privateKey;
        public SGCertificate certificate;

        public KeyPairCert(SGPrivateKey privateKey, SGCertificate certificate) {
            this.privateKey = privateKey;
            this.certificate = certificate;
        }
    }
}
