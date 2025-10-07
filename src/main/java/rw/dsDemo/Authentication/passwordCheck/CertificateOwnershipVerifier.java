package rw.dsDemo.Authentication.passwordCheck;

import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;

public class CertificateOwnershipVerifier {

    public static boolean verifyCertificateOwnership(String pfxPath, String pfxPassword) {
        try {

            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(new FileInputStream(pfxPath), pfxPassword.toCharArray());

            String alias = keyStore.aliases().nextElement();

            Certificate certificate = keyStore.getCertificate(alias);
            PrivateKey privateKey = (PrivateKey) keyStore.getKey(alias, pfxPassword.toCharArray());

            // Proceed only if the certificate is an X.509 certificate
            if (certificate instanceof X509Certificate) {
                X509Certificate x509Certificate = (X509Certificate) certificate;

                // Generate a challenge message (e.g., timestamp-based)
                String challengeMessage = generateChallengeMessage();

                // Sign the challenge message using the private key
                byte[] signedChallenge = signChallenge(challengeMessage, privateKey);

                // Verify the signature using the certificate's public key
                if (verifySignature(challengeMessage, signedChallenge, x509Certificate.getPublicKey())) {
                    return true; // Ownership verified: signature is valid
                } else {
                    System.err.println("Signature verification failed. Certificate ownership could not be confirmed.");
                }
            } else {
                System.err.println("The certificate is not of type X.509.");
            }
        } catch (Exception e) {
            System.err.println("Error during certificate ownership verification: " + e.getMessage());
            e.printStackTrace();
        }
        return false; // Ownership verification failed
    }

    /**
     * Generates a challenge message to be signed. For simplicity, this example uses a timestamp-based message.
     *
     * @return The challenge message
     */
    private static String generateChallengeMessage() {
        // You can extend this method to include additional information or complexity for the challenge
        return "Ownership verification challenge: " + System.currentTimeMillis();
    }

    /**
     * Signs a challenge message using the specified private key.
     *
     * @param challenge The challenge message to be signed
     * @param privateKey The private key used to sign the message
     * @return The signed challenge message
     * @throws Exception If an error occurs during signing
     */
    private static byte[] signChallenge(String challenge, PrivateKey privateKey) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(challenge.getBytes());
        return signature.sign();
    }

    /**
     * Verifies the signature of a challenge message using the specified public key.
     *
     * @param challenge The challenge message
     * @param signedData The signed challenge message
     * @param publicKey The public key used to verify the signature
     * @return true if the signature is valid, false otherwise
     * @throws Exception If an error occurs during signature verification
     */
    private static boolean verifySignature(String challenge, byte[] signedData, PublicKey publicKey) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(challenge.getBytes());
        return signature.verify(signedData);
    }
}
