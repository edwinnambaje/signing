package rw.dsDemo.OcspCertValidation.constant;

import com.sg.openews.api.stream.standard.Hex;
import org.apache.tomcat.util.codec.binary.Base64;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;


public class AccessDecrypt {

	@SuppressWarnings("unused")
    private Logger logger = LoggerFactory.getLogger(AccessDecrypt.class);
	
	public SecretKeySpec setKey(String token) 
    {
        MessageDigest sha = null;
        try {
            byte[] key = token.getBytes("UTF-8");
            sha = MessageDigest.getInstance("SHA-1");
            key = sha.digest(key);
            key = Arrays.copyOf(key, 16); 
            return new SecretKeySpec(key, "AES");
        } 
        catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } 
        catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
		return null;
    }
	
	public String seqEncrypt(String strToEncrypt, String token) 
    {
        try
        {
        	return strToEncrypt;
			/*
			 * SecretKeySpec secretKey = setKey(token); Cipher cipher =
			 * Cipher.getInstance("AES/ECB/PKCS5Padding"); cipher.init(Cipher.ENCRYPT_MODE,
			 * secretKey); return
			 * rawurlencode(SGBase64.encode(cipher.doFinal(strToEncrypt.getBytes("UTF-8"))))
			 * ;
			 */
        } 
        catch (Exception e) 
        {
            System.out.println("Error while encrypting: " + e.toString());
        }
        return null;
    }
	
	public String seqDecrypt(String strToDecrypt, String token) 
    {
        try
        {
        	return strToDecrypt;
			/*
			 * SecretKeySpec secretKey = setKey(token); Cipher cipher =
			 * Cipher.getInstance("AES/ECB/PKCS5PADDING"); cipher.init(Cipher.DECRYPT_MODE,
			 * secretKey); return new
			 * String(cipher.doFinal(SGBase64.decode(rawurldecode(strToDecrypt))));
			 */
        } 
        catch (Exception e) 
        {
            System.out.println("Error while decrypting: " + e.toString());
        }
        return null;
    }
	
	public JSONObject doDecrypt(String access, String token) throws Exception{
		String ciphertext = "";
		JSONObject jsonObj = null;
		
		//JSONObject jsonObj = (JSONObject) obj;

		
		ciphertext = access;

		logger.info("access : " +access);
		logger.info("token : " +token);
		
        final int keySize = 256;
        final int ivSize = 128;
 
            logger.info("ciphertext : " + ciphertext);
        // 텍스트를 BASE64 형식으로 디코드 한다.
        byte[] ctBytes = Base64.decodeBase64(Arrays.toString(ciphertext.getBytes("UTF-8")));
 
        // 솔트를 구한다. (생략된 8비트는 Salted__ 시작되는 문자열이다.) 
        byte[] saltBytes = Arrays.copyOfRange(ctBytes, 8, 16);
        logger.info( Hex.encodeHexString(saltBytes) );
        
        // 암호화된 테스트를 구한다.( 솔트값 이후가 암호화된 텍스트 값이다.)
        byte[] ciphertextBytes = Arrays.copyOfRange(ctBytes, 16, ctBytes.length);
                   
        // 비밀번호와 솔트에서 키와 IV값을 가져온다.
        byte[] key = new byte[keySize / 8];
        byte[] iv = new byte[ivSize / 8];
        EvpKDF(token.getBytes("UTF-8"), keySize, ivSize, saltBytes, key, iv);
        
        // 복호화 
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
        byte[] recoveredPlaintextBytes = cipher.doFinal(ciphertextBytes);
        logger.info(recoveredPlaintextBytes.toString());
        //return new String(recoveredPlaintextBytes);
        logger.info(new String(recoveredPlaintextBytes));
        jsonObj = new JSONObject(new String(recoveredPlaintextBytes));
        //System.out.println ( decrypt(ciphertext, password) );
		return jsonObj;
	}
	
	private static byte[] EvpKDF(byte[] password, int keySize, int ivSize, byte[] salt, byte[] resultKey, byte[] resultIv) throws NoSuchAlgorithmException {
        return EvpKDF(password, keySize, ivSize, salt, 1, "MD5", resultKey, resultIv);
    }
	private static byte[] EvpKDF(byte[] password, int keySize, int ivSize, byte[] salt, int iterations, String hashAlgorithm, byte[] resultKey, byte[] resultIv) throws NoSuchAlgorithmException {
        keySize = keySize / 32;
        ivSize = ivSize / 32;
        int targetKeySize = keySize + ivSize;
        byte[] derivedBytes = new byte[targetKeySize * 4];
        int numberOfDerivedWords = 0;
        byte[] block = null;
        MessageDigest hasher = MessageDigest.getInstance(hashAlgorithm);
        while (numberOfDerivedWords < targetKeySize) {
            if (block != null) {
                hasher.update(block);
            }
            hasher.update(password);            
            // Salting 
            block = hasher.digest(salt);
            hasher.reset();
            // Iterations : 키 스트레칭(key stretching)  
            for (int i = 1; i < iterations; i++) {
                block = hasher.digest(block);
                hasher.reset();
            }
            System.arraycopy(block, 0, derivedBytes, numberOfDerivedWords * 4, Math.min(block.length, (targetKeySize - numberOfDerivedWords) * 4));
            numberOfDerivedWords += block.length / 4;
        }
        System.arraycopy(derivedBytes, 0, resultKey, 0, keySize * 4);
        System.arraycopy(derivedBytes, keySize * 4, resultIv, 0, ivSize * 4);
        return derivedBytes; // key + iv
    }
	
	private String rawurlencode(String input) {
		try {
			return URLEncoder.encode(input, "UTF-8").replace("*", "%2A").replace("+", "%20").replace("%7E", "~");
		} catch (UnsupportedEncodingException e) {
			return null;
		}
	}
	private String rawurldecode(String input) {
		try {
			return URLDecoder.decode(input.replace("~","%7E").replace("+","%2B"), "UTF-8");
		} catch (UnsupportedEncodingException e) {
			return null;
		}
	}
}
