package rw.dsDemo.OcspCertValidation;

import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rw.dsDemo.OcspCertValidation.constant.ErrorConstants;
import rw.dsDemo.OcspCertValidation.constant.JsonTomap;
import rw.dsDemo.connection.Api;
import rw.dsDemo.connection.VAConnection;
//import rw.dsDemo.constant.*;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootApplication
@RestController
@RequestMapping("/api")
public class OcspValidationApp {


    MessageSourceAccessor msa;

    @Value("${va.api.url}")
    private String apiUrl;

    @Value("${va.api.key}")
    private String apiKey;


    @RequestMapping(value="/ocsp", method = RequestMethod.POST)
    public ResponseEntity<?> certificateOcsp(HttpServletRequest request, @RequestParam Map<String, String> param, Principal principal) {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("code", ErrorConstants.Success);
        result.put("msg",msa.getMessage(ErrorConstants.MsgSuccess));
        result.put("success",true);
        /*String password=param.get("cert_pw")==null ? "" : (String)param.get("cert_pw");
        String seq = param.get("cert_seq")==null ? "" : (String)param.get("cert_seq");
        AccessDecrypt aes = new AccessDecrypt();
        seq = aes.seqDecrypt(seq, AccessToken.getToken(request));*/
      //  Map<String, Object> certResult = confirmPassword.validKeyCert(password, principal, seq);
      //  if((boolean) certResult.get("success")) {
            try {
                JSONObject jsonParam = new JSONObject();
                String signString = "Certificate in string format";
                jsonParam.put("certString", signString);
                VAConnection va = new VAConnection(apiUrl, apiKey);
                String connectionResult = va.sendPost(jsonParam, Api.certValidOcsp);
                JSONObject resJson = new JSONObject(connectionResult);
                //result.put("OCSP", resJson.get("OCSP"));
                result.put("success", true);
                if(resJson.getInt("code") != 2000) {
                    result.put("code", ErrorConstants.NetworkError);
                    result.put("msg",resJson.get("message"));
                }else {
                    JsonTomap.removeKeyByVA(result, resJson);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result.put("success", false);
                result.put("code", ErrorConstants.NetworkError);
                result.put("msg", msa.getMessage(ErrorConstants.MsgNetworkError));
                return new ResponseEntity<>(result, HttpStatus.OK);
            }
        /*}else {
            result.put("success",false);
            result.put("code",ErrorConstants.NotMatchPassword);
            result.put("msg",msa.getMessage(ErrorConstants.MsgNotMatchPassword));
        }*/


        return new ResponseEntity<>(result, HttpStatus.OK);
    }


    private Map<String,Object> doDnConvert(String dn) throws InvalidNameException {
        List<Rdn> stream = new LdapName(dn).getRdns();
        String cn = (String)stream.stream().filter(rdn -> rdn.getType().equalsIgnoreCase("CN")).findFirst().get().getValue(); // name
        String o = (String)stream.stream().filter(rdn -> rdn.getType().equalsIgnoreCase("O")).findFirst().get().getValue(); // 諛쒓툒湲곌�
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("name",cn);
        result.put("authority",o);
        return result ;
    }

}
