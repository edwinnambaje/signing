package rw.dsDemo.OcspCertValidation.constant;


import jakarta.servlet.http.HttpServletRequest;

public class AccessToken {

	public static String getToken(HttpServletRequest request) {
	    String  tokenData = null;
	    String authHeader = request.getHeader("Authorization");
	    String tokenValue = authHeader.toLowerCase().replace("bearer", "").trim();
	    return tokenValue;
	}
}
