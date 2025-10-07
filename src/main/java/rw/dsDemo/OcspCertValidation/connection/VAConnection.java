package rw.dsDemo.OcspCertValidation.connection;

import org.json.JSONException;
import org.json.JSONObject;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;

public class VAConnection 
{

	private String apiUrl;
	private String apiKey;
	
	public VAConnection(String apiUrl, String apiKey) {
		// TODO Auto-generated constructor stub
		this.apiKey = apiKey;
		this.apiUrl = apiUrl;
	}
	
	public String getUrl() 
	{
		return String.format("%s/kicaApi.sg", apiUrl);
	}
	
    private String httpsSend(JSONObject param, String apiCmd) throws Exception 
    {
        URL obj = new URL(getUrl());
        HttpsURLConnection con = (HttpsURLConnection) obj.openConnection();
        con.setRequestProperty("Content-Type","application/json; charset=utf-8");
        con.setRequestProperty("Accept","application/json; charset=utf-8");
        con.setRequestProperty("Cache-Control","no-cache");
        con.setRequestProperty("apiCmd", apiCmd);
        con.setRequestMethod("POST");
        con.setConnectTimeout(10000);
        con.setReadTimeout(10000);
        con.setDoOutput(true);
        con.setDoInput(true);
        
        DataOutputStream wr = new DataOutputStream(con.getOutputStream());
        wr.write(param.toString().getBytes());
        wr.flush();
        wr.close();

        int responseCode = con.getResponseCode();
        System.out.println("https status code =>" +  responseCode);
        
        Charset charset = Charset.forName("UTF-8");
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(),charset));
        String inputLine;
        StringBuffer response = new StringBuffer();

        while ((inputLine = in.readLine()) != null) {
        	System.out.println(inputLine);
            response.append(inputLine);
        }
        in.close();

        return response.toString();
    }


    /**
     * Post 방식
     * Https
     * @throws Exception
     */
    private String httpSend(JSONObject param, String apiCmd) throws Exception 
    {

        URL obj = new URL(getUrl());
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestProperty("Content-Type","application/json; charset=utf-8");
        con.setRequestProperty("Accept","application/json; charset=utf-8");
        con.setRequestProperty("Cache-Control","no-cache");
        con.setRequestProperty("apiCmd", apiCmd);
        con.setRequestMethod("POST");
        con.setConnectTimeout(10000);
        con.setReadTimeout(10000);
        con.setDoOutput(true);
        con.setDoInput(true);
       
        DataOutputStream wr = new DataOutputStream(con.getOutputStream());
        wr.write(param.toString().getBytes("UTF-8"));
        wr.flush();
        wr.close();

        int responseCode = con.getResponseCode();
    	
        System.out.println("http status code =>" + responseCode);
        
        Charset charset = Charset.forName("UTF-8");
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(),charset));
        String inputLine;
        StringBuffer response = new StringBuffer();

        while ((inputLine = in.readLine()) != null) 
        {
            response.append(inputLine);
        }
        in.close();
        
        return response.toString();
    }


	public String sendPost(JSONObject data, String apiCmd) 
	{
		String result = "";
		
		try 
		{
			System.out.println("api Cmd  >>  " + apiCmd);
			System.out.println("parameter >> " + data.toString());
			System.out.println("apiKey :: "+ apiKey);
			data.put("apiKey", apiKey.trim());
			if(getUrl().toUpperCase().startsWith("HTTPS:")) 
			{
				result = httpsSend(data , apiCmd);
			}
			else 
			{
				result = httpSend(data, apiCmd);
			}

			//sun.misc.BASE64Decoder base64decoder = new sun.misc.BASE64Decoder();
			//result = new String (Base64.decodeBase64(result), Charset.forName("UTF-8"));
			
			System.out.println("api Result  >>  " + result);
		}
		catch (Exception ex) 
		{
			
			ex.printStackTrace();
			
			JSONObject jsonParam = new JSONObject();
			try 
			{
				jsonParam.put("code", "9000");
				jsonParam.put("message", "network error");
			} 
			catch (JSONException e) 
			{
				e.printStackTrace();
			}
			return jsonParam.toString();
		}
		return result;
	}
}
