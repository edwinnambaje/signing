/* By Gilbert Bizimana */
package rw.dsDemo.service;
import java.io.*;
import rw.dsDemo.dto.signatureInfo;
import rw.dsDemo.dto.signingData;
import rw.dsDemo.dto.signingResult;
import rw.dsDemo.util.TSAUtil;
import secureblackbox.Base.TElMemoryCertStorage;
import secureblackbox.HTTPClient.SBHTTPCRL;
import secureblackbox.HTTPClient.SBHTTPCertRetriever;
import secureblackbox.HTTPClient.SBHTTPOCSPClient;
import secureblackbox.LDAP.SBLDAPCRL;
import secureblackbox.LDAP.SBLDAPCertRetriever;
import secureblackbox.PDF.SBPDF;
import secureblackbox.PDF.SBPDFSecurity;
import secureblackbox.PKIPDF.SBPAdES;

import static rw.dsDemo.service.documentSigningService.fileMove;

public class signingManager {
   private documentSigningService weSign = new documentSigningService();
   private String propertyPath = "";
   public signingManager() {
      this.weSign.setEmptyFieldSign(true);
   }
   public void setEmptyFieldSign(boolean isEmptyFieldSign) {
      if (this.weSign != null) {
         this.weSign.setEmptyFieldSign(isEmptyFieldSign);
      }
   }
   public void lib_init() throws Exception {
      SBPDF.initialize();
      SBPAdES.initialize();
      SBPDFSecurity.initialize();
      SBHTTPCRL.registerHTTPCRLRetrieverFactory();
      SBLDAPCRL.registerLDAPCRLRetrieverFactory();
      SBHTTPOCSPClient.registerHTTPOCSPClientFactory();
      SBHTTPCertRetriever.registerHTTPCertificateRetrieverFactory();
      SBLDAPCertRetriever.registerLDAPCertificateRetrieverFactory();
      if (this.propertyPath.equals("")) {
         TSAUtil.loadProperty();
      } else {
         TSAUtil.loadProperty(this.propertyPath);
      }

      TElMemoryCertStorage trustedCert = new TElMemoryCertStorage();
      if (this.propertyPath.equals("")) {
         try {
            String rootPath = "";
            try {
               rootPath = Thread.currentThread().getContextClassLoader().getResource("/").getPath();
            } catch (Exception var7) {
               ClassLoader loader = signingManager.class.getClassLoader();
               rootPath = loader.getResource("").toString().replace("file:/", "");
            }
            System.out.println("read trustedcertificate.pem file at class root path." + rootPath + "trustedcertificate.pem");
            trustedCert.loadFromStreamPEM(new FileInputStream(rootPath + "trustedcertificate.pem"), "", 0);
         } catch (FileNotFoundException var8) {
            System.out.println("trustedcertificate.pem file is not found.");
         }
      } else {
         try {
            System.out.println("read trustedcertificate.pem file at property path." + this.propertyPath + "trustedcertificate.pem");
            trustedCert.loadFromStreamPEM(new FileInputStream(this.propertyPath + "trustedcertificate.pem"), "", 0);
         } catch (FileNotFoundException var6) {
            System.out.println("trustedcertificate.pem file is not found.");
         }
      }
      this.weSign.setTrustedCert(trustedCert);
   }

   public signingResult Sign(signingData signdata) throws Exception {
      signingResult result = null;
      this.checkSigningData(signdata);
      signatureInfo signatureInfo = new signatureInfo();
      this.weSign.setSignatureInfo(signatureInfo);
      this.weSign.setSignInfo(signdata);

      try {
         result = this.weSign.SigningProcess();
         fileMove(signdata.getTempFilePath(), signdata.getDocFilePath());
         this.weSign.clear();
         return result;
      } catch (Exception var5) {
         (new File(signdata.getTempFilePath())).delete();
         throw var5;
      }
   }

   private void checkSigningData(signingData signinfo) throws Exception {
      if (signinfo.getDocFilePath() == null || signinfo.getDocFilePath().equals("")) {
         throw new Exception("Document file path is missing or empty. Please provide a valid document file path");
      }
      if (signinfo.getSignImgPath() == null || signinfo.getSignImgPath().equals("")) {
         throw new Exception("Signature image path is missing or empty. Please provide a valid signature image path");
      }
   }
   public void setPropertyPath(String propertyPath) {
      this.propertyPath = propertyPath;
   }

   public String getPropertyPath() {
      return propertyPath;
   }
}
