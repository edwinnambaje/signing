package rw.dsDemo.OcspCertValidation.constant;

public interface ErrorConstants {

	int NotMatchPassword = 1100;
	int NetworkError = 1200;
	int VerifyDNError = 1201;
	int VerifyAPICodesError = 1202;
	int VerifyPasswordError = 1203;
	int FailedVAConnection = 1300;
	int NotFoundCertificate = 1400;
	int NotRegisteredCertificate = 1401;
	int Success = 2000;
	
	
	
	String MsgNotMatchPassword = "msg.error.1100";
	String MsgNetworkError = "msg.error.1200";
	String MsgFailedVAConnection = "msg.error.1300";
	String MsgNotFoundCertificate = "msg.error.1400";
	String MsgNotRegisteredCertificate = "msg.error.1401";
	String MsgSuccess = "msg.error.2000";
	
}
