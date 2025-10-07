package rw.dsDemo.OcspCertValidation.constant;

public interface HistoryContants {

	String ACT100 = "VID check";
    String ACT200 = "Cert Validation"; //Cert Validation
    String ACT300 = "Digital sign"; //digital sign
    String ACT400 = "Digital sign(pkcs#7)"; //digital sign(pkcs#7)
    String ACT500 = "Digital sign(pkcs#7 detached)"; //digital sign(pkcs#7)
    
    
    String VID = "ACT100";
    String CRL = "ACT200";
    String DSS = "ACT300";
    String DSPKCS7 = "ACT400";
    String DSPKCS7DETACHED = "ACT500";
}
