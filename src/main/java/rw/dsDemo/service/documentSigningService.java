/* By Gilbert Bizimana */
package rw.dsDemo.service;



import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.Thread;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

import com.sg.openews.api.SGAPI;
import com.sg.openews.api.crypto.SGFile;
import com.sg.openews.api.exception.SGCryptoException;
import com.sg.openews.api.key.SGCertificate;
import com.sg.openews.api.key.SGCertificateFactory;
import org.freepascal.rtl.TObject;
import rw.dsDemo.CrlCertValidation.CRLAndCertificateValidator;
import rw.dsDemo.Authentication.passwordCheck.CertificateOwnershipVerifier;
import rw.dsDemo.dto.signatureInfo;
import rw.dsDemo.dto.signingData;
import rw.dsDemo.dto.signingResult;
import rw.dsDemo.util.TSAUtil;
import secureblackbox.Base.*;

import secureblackbox.HTTPClient.TElHTTPRequestParams;
import secureblackbox.HTTPClient.TElHTTPSClient;
import secureblackbox.HTTPClient.TElHTTPTSPClient;
import secureblackbox.PDF.TElPDFDocument;
import secureblackbox.PDF.TElPDFImage;
import secureblackbox.PDF.TElPDFSignature;
import secureblackbox.PDF.TElPDFSignatureInfo;
import secureblackbox.PDF.TElPDFSignatureWidgetProps;
import secureblackbox.PDF.TElPDFSignatureWidgetTextList;
import secureblackbox.PDF.TSBPDFColorSpaceType;
import secureblackbox.PDF.TSBPDFImageType;
import secureblackbox.PDF.TSBPDFWidgetBackgroundStyle;
import secureblackbox.PKIPDF.EElPDFAdvancedPublicKeySecurityHandlerError;
import secureblackbox.PKIPDF.TElPDFAdvancedPublicKeySecurityHandler;
import secureblackbox.PKIPDF.TSBPAdESSignatureType;
import secureblackbox.PKIPDF.TSBPDFCertValidatorFinishedEvent;
import secureblackbox.PKIPDF.TSBPDFCertValidatorPreparedEvent;

import static rw.dsDemo.util.TSAUtil.*;

public class documentSigningService {


   TElPDFDocument pdfDoc;
   private signatureInfo signatureInfo = new signatureInfo();

   private signingResult result = null;
   private signingData signdata;
   private TElMemoryStream mstream = null;
   private boolean isEmptyFieldSign = true;
   private TElCustomCertStorage trustedCert = null;
   private static final String TSA_URL = "http://197.243.3.35:5299";

   // File move method
   public static void fileMove(String inFileName, String outFileName) throws Exception {
      try {
         Files.move(Paths.get(inFileName), Paths.get(outFileName), StandardCopyOption.REPLACE_EXISTING);
         new File(inFileName).delete();
         new File(inFileName + "_xml").delete();
         System.out.println("Successfully signed!!!!!");
      } catch (IOException e) {
         System.err.println("Error during file move: " + e.getMessage());
         throw new Exception("Error occurred while moving the file: " + e.getMessage());
      }
   }

   public static SGCertificate loadCertificate(String certPath) throws IOException, SGCryptoException {
      System.out.println("Loading certificate from: " + certPath);
      byte[] certBytes = SGFile.readBytes(certPath);
      return SGCertificateFactory.getInstance().generateCertificate(certBytes);
   }



   TSBPDFCertValidatorPreparedEvent.Callback preparedEv = new TSBPDFCertValidatorPreparedEvent.Callback() {
      public TElX509CertificateValidator tsbpdfCertValidatorPreparedEventCallback(TObject sender, TElX509CertificateValidator certValidator, TElX509Certificate cert) {
         try {
           /// ///////////////////
            SGAPI.init();
            //String CA_CERT_PATH = "D:\\PKI_Dev\\EDS\\Resources\\rootcaCert\\CA_Certificate.der";
            //String CRL_FOLDER_PATH = "D:\\PKI_Dev\\EDS\\Resources\\CRLFiles";
           // String PFX_CERT_PATH = "D:\\PKI_Dev\\EDS\\Resources\\Certificates\\valid\\Gilbert_Bizimana.pfx";
            //String ROOT_CA_PATH = "D:\\PKI_Dev\\EDS\\Resources\\rootcaCert\\ROOTCA.der";
           // String PFX_PASSWORD = "uzamukundabigi12!@"; // Replace with your PFX password

            System.out.println("Starting Certificate Ownership Verification...");
            if (CertificateOwnershipVerifier.verifyCertificateOwnership(signdata.getPfxFilePath(), signdata.getPassword())) {
               System.out.println("Certificate ownership successfully verified.");
            } else {
               throw new RuntimeException("Wrong password!!!!!!.");
            }

            // Execute CRLAndCertificateValidator
            System.out.println("\nStarting CRL and Certificate Validation...");
            try {
               boolean isValid = CRLAndCertificateValidator.validateCertificate(signdata.getPfxFilePath(), signdata.getPassword(),signdata.getCRLsPaths(),signdata.getRootCAPath());
               if (isValid) {
                  System.out.println("Certificate is valid.");
                  certValidator.setMandatoryCRLCheck(true);
                  certValidator.setCheckCRL(true);
               } else if (!CRLAndCertificateValidator.areCRLsAvailable(
                       signdata.getCaPath(),
                       signdata.getCRLsPaths(),
                       signdata.getPfxFilePath(),
                       signdata.getPassword()
               )) {
                  System.out.println("No CRLs are available!!!!!!!!!!!!!!");
                  certValidator.setMandatoryCRLCheck(false);
                  certValidator.setCheckCRL(false);
               } else {
                  System.out.println("Certificate is revoked.");
               }
            } catch (Exception e) {
               certValidator.setMandatoryCRLCheck(false);
               certValidator.setCheckCRL(false);
            }
            /// ///////////
            if (documentSigningService.this.trustedCert != null) {
               System.out.println("Add Certificate for : " + cert.getSubjectName().CommonName + "...");
               System.out.println("add trusted chain certificates...");
               certValidator.addTrustedCertificates(documentSigningService.this.trustedCert);
            }

            certValidator.setMandatoryOCSPCheck(false);
            certValidator.setCheckOCSP(false);
            certValidator.setValidateInvalidCertificates(true);
            certValidator.setUseSystemStorages(false);
            certValidator.setIgnoreSystemTrust(false);
            certValidator.setForceCompleteChainValidationForTrusted(true);
         } catch (Exception var7) {
            Exception e = var7;

            try {
               throw new Exception("Error while preparing certificate validation. Please check the certificate or CRL URL", e);
            } catch (Exception var6) {
               return null;
            }
         }

         return certValidator;
      }
   };

   TSBPDFCertValidatorFinishedEvent.Callback finishedEv = new TSBPDFCertValidatorFinishedEvent.Callback() {
      public void tsbpdfCertValidatorFinishedEventCallback(TObject sender, TElX509CertificateValidator certValidator, TElX509Certificate cert, TSBCertificateValidity validity, int reason) {

         try {
            if (validity.equals(TSBCertificateValidity.cvInvalid)) {
               throw new Exception("The certificate is invalid. Please check the certificate status");
            }

            if (validity.equals(TSBCertificateValidity.cvStorageError)) {
               throw new Exception("There was an error with the certificate storage. Please check storage availability");
            }

            if (validity.equals(TSBCertificateValidity.cvChainUnvalidated)) {
               throw new Exception("Invalid Certificate!!!!!");
            }
         } catch (Exception var8) {
            System.out.println("Certificate validation failed ");
         }

      }
   };

   public documentSigningService() {
   }

   public void clear() {
      if (this.pdfDoc != null) {
         this.pdfDoc.close(false);
      }
      if (this.signatureInfo != null) {
         this.signatureInfo.clear();
      }
      if (this.mstream != null) {
         this.mstream.clear();
      }
      this.isEmptyFieldSign = true;
   }






   public void setSignInfo(signingData signdata) throws IOException {

      String rootPath = "";

      try {
         rootPath = Thread.currentThread().getContextClassLoader().getResource("/").getPath();
      } catch (Exception var3) {
         ClassLoader loader = TSAUtil.class.getClassLoader();
         rootPath = loader.getResource("").toString().replace("file:", "");
      }


      String appConfigPath = URLDecoder.decode(rootPath + "eds.properties", "UTF-8");
      System.out.println(appConfigPath);
      Properties prop = new Properties();
      prop.load(new FileInputStream(appConfigPath));
      this.signdata = signdata;
      this.signdata.setTempFilePath(prop.getProperty("DOC_DIR")+"/"+ signdata.getDocID() + "_" + signdata.getSignerID() + ".pdf");
   }


   public static TElMemoryStream getFileStream(String fileName) throws Exception {
      TElMemoryStream readstream = null;
      InputStream is = null;
      try {
         is = new FileInputStream(fileName);
      } catch (FileNotFoundException var6) {
         throw new Exception("The specified file could not be found. Please verify the file path");
      }
      byte[] docBin = SBUtils.streamToBuffer(is, 0);
      readstream = new TElMemoryStream(docBin, 0, docBin.length);
      try {
         is.close();
      } catch (IOException var5) {
         throw new Exception("An error occurred while closing the file stream. Please check the file or permissions");
      }
      return readstream;
   }

   private TElHTTPTSPClient getSignTSAClientInfo() {
      TElHTTPSClient m_HttpClient = new TElHTTPSClient();
      TElHTTPTSPClient m_TspClient = new TElHTTPTSPClient();
      TElHTTPRequestParams tequestParams = m_HttpClient.getRequestParameters();
      tequestParams.setUsername(SIGNING_TIMESTAMP_USERNAME);
      tequestParams.setPassword(SIGNING_TIMESTAMP_PASSWORD);
      m_TspClient.setHTTPClient(m_HttpClient);
      m_TspClient.setURL(SIGNING_TIMESTAMP_URL);
      m_TspClient.setHashAlgorithm(28932);
      return m_TspClient;
   }

   private boolean isTSAServiceAvailable(String url) {
      try {
         URL tsaUrl = new URL(url);
         HttpURLConnection connection = (HttpURLConnection) tsaUrl.openConnection();
         connection.setRequestMethod("HEAD");
         connection.setConnectTimeout(5000);
         connection.setReadTimeout(5000);
         int responseCode = connection.getResponseCode();
         return responseCode == HttpURLConnection.HTTP_OK;
      } catch (Exception e) {
         return false;
      }
   }


   public signingResult SigningProcess() throws Exception {
      TElPDFSignature addSign = null;
      this.result = new signingResult();
      this.mstream = getFileStream(this.signdata.getDocFilePath());
      this.pdfDoc = new TElPDFDocument();
      this.pdfDoc.open(this.mstream);
      if (!this.checkisSigning()) {
         throw new Exception("Signing process failed. The signing prerequisites are not met. Please ensure the document and signature data are valid.");

      }

      int idx;
      if (this.isEmptyFieldSign) {
         if (!this.findEmptyField(this.signdata.getSignatureFieldName())) {
            throw new Exception("No empty signature field found for the given field name. Ensure the signature field exists in the document.");
         }

         idx = this.pdfDoc.addSignature(this.signatureInfo.getEmptyFieldIdx());
         this.signatureInfo.setSignEntryIdx(idx);
         addSign = this.pdfDoc.getSignatureEntry(this.signatureInfo.getSignEntryIdx());
         this.setSignatureParams(addSign);
         addSign.setSignatureType((short)1);
         TElPDFSignatureInfo info = this.pdfDoc.getEmptySignatureField(this.signatureInfo.getEmptyFieldIdx());
         this.signatureInfo.setAppearance(info);
         this.signatureInfo.setPage(info.getPage() + 1);
      } else {
         if (this.signdata.getSignatureFieldName() != null && (this.findEmptyField(this.signdata.getSignatureFieldName()) || this.findSignatureField(this.signdata.getSignatureFieldName()))) {
            throw new Exception("The signature field name is invalid or conflicting with existing fields. Please verify the field name.");
         }

         idx = this.pdfDoc.addSignature();
         this.signatureInfo.setSignEntryIdx(idx);
         addSign = this.pdfDoc.getSignatureEntry(idx);
         this.setSignatureParams(addSign);
         addSign.setSignatureType((short)1);
         if (this.signdata.getWidth() != 0) {
            this.signatureInfo.setWidth(this.signdata.getWidth());
         } else {
            this.signatureInfo.setWidth(100);
         }

         if (this.signdata.getHeight() != 0) {
            this.signatureInfo.setHeight(this.signdata.getHeight());
         } else {
            this.signatureInfo.setHeight(50);
         }

         if (this.signdata.getOffsetX() != -1) {
            this.signatureInfo.setOffsetX(this.signdata.getOffsetX());
         } else {
            this.signatureInfo.setOffsetX(5);
         }

         if (this.signdata.getOffsetY() != -1) {
            this.signatureInfo.setOffsetY(this.signdata.getOffsetY());
         } else {
            this.signatureInfo.setOffsetY(this.pdfDoc.getPageInfo(0).getHeight() - 55);
         }

         if (this.signdata.getPage() > 0) {
            if (this.signdata.getPage() > this.pdfDoc.getPageInfoCount()) {
               throw new Exception("The specified page number exceeds the document's total page count. Please provide a valid page number");
            } else {
               addSign.setPage(this.signdata.getPage() - 1);
            }
         } else {
            addSign.setPage(0);
            this.signdata.setPage(1);
         }

         this.signatureInfo.setPage(this.signdata.getPage());
         if (this.signdata.getSignatureFieldName() != null) {
            addSign.setSignatureName(this.signdata.getSignatureFieldName());
         }
      }

      TElPDFSignatureWidgetProps pro = addSign.getWidgetProps();
      this.setWidgetParams(pro, false);
      TElPDFAdvancedPublicKeySecurityHandler handler = new TElPDFAdvancedPublicKeySecurityHandler();
      handler.setPAdESSignatureType(TSBPAdESSignatureType.pastEnhanced);
      handler.setHashAlgorithm(28932);
      handler.setCustomName("RwandanGovCA");

      if (isTSAServiceAvailable(TSA_URL)) {
         handler.setTSPClient(this.getSignTSAClientInfo());
      }

      TElX509Certificate cert = new TElX509Certificate();
      int loadCheck = cert.loadFromBufferAuto(this.signdata.getPfxData(), 0, this.signdata.getPfxData().length, this.signdata.getPassword());
      if (loadCheck == 7955) {
         throw new Exception("Certificate password is incorrect. Please provide the correct password for the PFX certificate");
      } else if (loadCheck != 0) {
         throw new Exception("Failed to load the certificate. Please ensure the certificate is from RISA-GovCA");
      } else {
         TElMemoryCertStorage certStorage = new TElMemoryCertStorage();
         certStorage.clear();
         certStorage.add(cert, true);
         handler.setCertStorage(certStorage);
         handler.setAutoCollectRevocationInfo(false);
         handler.setIgnoreChainValidationErrors(!this.signdata.isChainVaild());
         handler.setOnCertValidatorPrepared(new TSBPDFCertValidatorPreparedEvent(this.preparedEv));
         handler.setOnCertValidatorFinished(new TSBPDFCertValidatorFinishedEvent(this.finishedEv));
         addSign.setHandler(handler);

         try {
            this.pdfDoc.close(true);
         } catch (EElPDFAdvancedPublicKeySecurityHandlerError var8) {
            var8.printStackTrace();
            if (var8.getErrorCode() == 721417) {
               throw new Exception("The certificate chain is unvalidated. Please verify the certificates in the chain");
            } else {
               throw new Exception("An unknown error occurred while closing the PDF document");
            }
         }

         this.SignatureUpdate(0);
         return this.result;
      }
   }

   public static String[] parseCertificate(byte[] certByte) {
      String[] result = new String[5];

      if (certByte != null) {
         try {
            CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) certFactory.generateCertificate(new ByteArrayInputStream(certByte));
            result[0] = cert.getSubjectDN().getName();
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
            result[2] = dateFormat.format(cert.getNotBefore());
            result[3] = dateFormat.format(cert.getNotAfter());
            result[4] = cert.getSigAlgName();
            Collection<List<?>> san = cert.getSubjectAlternativeNames();
            if (san != null) {
               for (List<?> entry : san) {
                  Integer type = (Integer) entry.get(0);
                  if (type == 1) {
                     result[1] = (String) entry.get(1);
                     break;
                  }
               }
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      return result;
   }



   public void SignatureUpdate(int signType) throws Exception {
      if (this.mstream == null) {
         throw new Exception(String.format("The document stream is null. Unable to proceed with signature update"));
      } else {
         this.pdfDoc = new TElPDFDocument();
         this.pdfDoc.open(this.mstream);
         if (signType == 1 && !this.findSignatureField(this.signdata.getSignatureFieldName())) {
            throw new Exception(String.format("Signature field '%s' not found in the document. Error Code: 4002", this.signdata.getSignatureFieldName()));
         }

         TElPDFSignature sig = this.pdfDoc.getSignatureEntry(this.signatureInfo.getSignEntryIdx());
         TElPDFAdvancedPublicKeySecurityHandler handler = (TElPDFAdvancedPublicKeySecurityHandler)sig.getHandler();
         handler.setAutoCollectRevocationInfo(false);
         handler.setIgnoreChainValidationErrors(!this.signdata.isChainVaild());
         handler.setOnCertValidatorPrepared(new TSBPDFCertValidatorPreparedEvent(this.preparedEv));
         handler.setOnCertValidatorFinished(new TSBPDFCertValidatorFinishedEvent(this.finishedEv));
         if (!sig.validate()) {
            sig.update();
         } else {
            try {
               sig.update();
            } catch (EElPDFAdvancedPublicKeySecurityHandlerError var5) {
               if (var5.getErrorCode() == 721417) {
                  throw new Exception("Error during signature update: Chain validation failed due to an issue with the certificate.");
               } else {
                  throw new Exception("Unexpected error during signature update. Please check certificate validity and chain");
               }
            }

            this.result.setDocID(this.signdata.getDocID());
            this.result.setPage(sig.getPage() + 1);
            this.result.setPadesLvl("B-LT");
            String[] certinfo = parseCertificate(handler.getSignerCertificate().getCertificateBinary());
            if (certinfo != null) {
               this.result.setUserDN(certinfo[0]);
               this.result.setSubjectAltName(certinfo[1]);
               this.result.setStartDate(certinfo[2]);
               this.result.setEndDate(certinfo[3]);
            }

            this.result.setSignerID(this.signdata.getSignerID());
            this.result.setSignatureFieldName(sig.getSignatureName());
            this.result.setSigningTime(sig.getSigningTime());
            this.SaveNClose(this.signdata.getTempFilePath(), this.mstream);
         }
      }
   }

   private void SaveNClose(String filepath, TElMemoryStream filestream) throws Exception {
      try {
         if (this.pdfDoc != null) {
            this.pdfDoc.close(true);
         }

         BufferedOutputStream bs = null;
         FileOutputStream fs = new FileOutputStream(new File(filepath));
         bs = new BufferedOutputStream(fs);
         bs.write(filestream.toByteArray());
         bs.close();
         bs = null;
      } catch (IOException var8) {
         throw new Exception("An error occurred while saving the document. Please check the file path or permissions", var8);
      } finally {
         this.pdfDoc = null;
         filestream.clear();
      }
   }


   private boolean findEmptyField(String fieldName) {
      String inputFieldName = fieldName;
      int emptyIndex = this.pdfDoc.getEmptySignatureFieldCount();

      for(int i = 0; i < emptyIndex; ++i) {
         if (this.pdfDoc.getEmptySignatureField(i).getFieldName().equals(inputFieldName)) {
            this.signatureInfo.setEmptyFieldIdx(i);
            return true;
         }
      }

      return false;
   }

   private boolean findSignatureField(String fieldName) {
      String inputName = fieldName;
      int signIdx = this.pdfDoc.getSignatureCount();

      for(int i = 0; i < signIdx; ++i) {
         TElPDFSignature signFieldInfo = this.pdfDoc.getSignatureEntry(i);
         if (signFieldInfo.getSignatureName().equals(inputName)) {
            this.signatureInfo.setSignEntryIdx(i);
            return true;
         }
      }

      return false;
   }

   private boolean checkisSigning() {
      boolean isSigning = true;
      int signCnt = this.pdfDoc.getSignatureCount();

      for(int i = 0; i < signCnt; ++i) {
         TElPDFSignature Sig = this.pdfDoc.getSignatureEntry(i);
         if (Sig.getSignatureType() == 2) {
            if ((1 & Sig.getAllowedChanges()) == 0) {
               isSigning = false;
               break;
            }
         } else if (Sig.getSignatureType() == 1 && Sig.getLockAction() == 1) {
            isSigning = false;
            break;
         }
      }
      return isSigning;
   }

   private void setSignatureParams(TElPDFSignature sig) {
      String cusdata = this.signdata.getDocID() + "/" + this.signdata.getSignerID();
      sig.setInvisible(!this.signdata.getSignatureVisible());
      sig.setSigningTime(SBUtils.utcNow());
      sig.setAuthorName(this.signdata.getSignerName());
      sig.setReason(this.signdata.getSignReason());
      sig.setCustomData(cusdata.getBytes());


      this.result.setSigningTime(sig.getSigningTime());
   }

   private void setWidgetParams(TElPDFSignatureWidgetProps wid, boolean isTimeStamp) throws Exception {
      /// ////////////////////////////////////////////



      int width = this.signatureInfo.getWidth();
      int height = this.signatureInfo.getHeight();
      wid.setIgnoreExistingAppearance(true);
      wid.setAutoPos(false);
      wid.setAutoSize(false);
      wid.setAutoText(false);
      wid.setHideDefaultText(true);
      wid.setBackgroundStyle(TSBPDFWidgetBackgroundStyle.pbsNoBackground);
      wid.setOffsetX(this.signatureInfo.getOffsetX());
      wid.setOffsetY(this.signatureInfo.getOffsetY());
      wid.setWidth(width);
      wid.setHeight(height);
      wid.setShowOnAllPages(this.signdata.isAllPageShow());

      ByteArrayOutputStream imgbuff = new ByteArrayOutputStream();
      BufferedImage bfImg = null;

      try {
         File certImg = new File(this.signdata.getSignImgPath());
         FileInputStream imgStream = new FileInputStream(certImg);
         bfImg = ImageIO.read(imgStream);

         String fileName = certImg.getName();
         String fileExtension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();

         if ("png".equals(fileExtension)) {
            // Convert PNG to JPEG
            BufferedImage newImg = new BufferedImage(bfImg.getWidth(), bfImg.getHeight(), BufferedImage.TYPE_INT_RGB);
            newImg.createGraphics().drawImage(bfImg, 0, 0, Color.WHITE, null);
            ImageIO.write(newImg, "jpg", imgbuff);
         } else if ("jpg".equals(fileExtension) || "jpeg".equals(fileExtension)) {
            ImageIO.write(bfImg, "jpg", imgbuff);
         } else {
            throw new Exception("Unsupported image format: " + fileExtension);
         }
      } catch (Exception e) {
         e.printStackTrace();
         throw new Exception("Error: Unable to add signer name");
      }

      TElPDFImage img = new TElPDFImage();
      img.setData(imgbuff.toByteArray());
      img.setWidth(bfImg.getWidth());
      img.setHeight(bfImg.getHeight());

// Use pitJPEG as a general type for both JPEG and PNG if no specific pitPNG exists
      img.setImageType(TSBPDFImageType.pitJPEG);  // If pitPNG isn't available, use pitJPEG as a default for both

      img.setColorSpaceType(TSBPDFColorSpaceType.pcstRGB);
      img.addMaskColorComponent(210, 255);
      img.addMaskColorComponent(210, 255);
      img.addMaskColorComponent(210, 255);

// Rest of your logic continues here...




      float iOffsetX = 1.0F;
      float iOffsetY = 1.0F;
      int imgW = img.getWidth();
      int imgH = img.getHeight();
      int fw = width;
      int fh = height;
      float initSize = 65.0F;
      float iwRate = initSize;
      float ihRate = initSize;
      float wigAspect = (float) fh / (float) fw;
      float imgAspect = (float) imgH / (float) imgW;
      if (imgAspect <= wigAspect) {
         ihRate = initSize * (float) imgH / (float) imgW * (float) fw / (float) fh;
         if ((double) ihRate < 66.0) {
            iOffsetY = (float) ((100 - (double) ihRate) / 2.0);
         }
      } else {
         iwRate = initSize * (float) imgW / (float) imgH * (float) fh / (float) fw;
         if ((double) iwRate < 66.0) {
            iOffsetX = (float) ((66.0 - (double) iwRate) / 2.0);
         }
      }

      wid.addImage(img, (double) iOffsetX, (double) iOffsetY, (double) iwRate, (double) ihRate);
      TElPDFSignatureWidgetTextList customText = wid.getCustomText();
      int fontsize = this.signdata.getFontSize();
      String strTxt;

      if (this.signdata.isSignerVisible() && this.signdata.getSignerName() != null) {
         strTxt = "Digitally Signed by";
         if (customText.add(strTxt, (double) this.signdata.getSignerX(), (double) this.signdata.getSignerY() + 21, (double) fontsize) == -1) {
            throw new Exception("Error: Unable to add signer name");
         }
      }
      if (this.signdata.isSignerVisible() && this.signdata.getSignerName() != null) {
         strTxt = this.signdata.getSignerName();
         if (customText.add(strTxt, (double) this.signdata.getSignerX(), (double) this.signdata.getSignerY() + 14, (double) fontsize) == -1) {
            throw new Exception("Error: Unable to add signer name");
         }
      }
      if (this.signdata.isSignerVisible() && this.signdata.getSignerName() != null) {
         strTxt = this.result.getSignDate();
         if (customText.add(strTxt, (double) this.signdata.getSignerX(), (double) this.signdata.getSignerY() + 7, (double) fontsize) == -1) {
            throw new Exception("Error: Unable to add signer name");
         }
      }
      if (this.signdata.isSignerVisible() && this.signdata.getSignerName() != null) {
         strTxt = this.result.getSignTime();
         if (customText.add(strTxt, (double) this.signdata.getSignerX(), (double) this.signdata.getSignerY(), (double) fontsize) == -1) {
            throw new Exception("Error: Unable to add signer name");
         }
      }



      /// /////////////////////////////////////////////
     /* int width = this.signatureInfo.getWidth();
      int height = this.signatureInfo.getHeight();
      wid.setIgnoreExistingAppearance(true);
      wid.setAutoPos(false);
      wid.setAutoSize(false);
      wid.setAutoText(false);
      wid.setHideDefaultText(true);
      wid.setBackgroundStyle(TSBPDFWidgetBackgroundStyle.pbsNoBackground);
      wid.setOffsetX(this.signatureInfo.getOffsetX());
      wid.setOffsetY(this.signatureInfo.getOffsetY());
      wid.setWidth(width);
      wid.setHeight(height);
      wid.setShowOnAllPages(this.signdata.isAllPageShow());
      ByteArrayOutputStream imgbuff = new ByteArrayOutputStream();
      BufferedImage bfImg = null;

      Exception imgStream;
      try {

         File certImg = new File(this.signdata.getSignImgPath());
         FileInputStream imgStream1 = new FileInputStream(certImg);
         bfImg = ImageIO.read(imgStream1);
         ImageIO.write(bfImg, "jpg", imgbuff);

      } catch (Exception var22) {
         imgStream = var22;
         imgStream.printStackTrace();
         throw new Exception("Error: Unable to add signer name");
      }

      TElPDFImage img = new TElPDFImage();
      img.setData(imgbuff.toByteArray());
      img.setWidth(bfImg.getWidth());
      img.setHeight(bfImg.getHeight());
      img.setImageType(TSBPDFImageType.pitJPEG);
      img.setColorSpaceType(TSBPDFColorSpaceType.pcstRGB);
      img.addMaskColorComponent(210, 255);
      img.addMaskColorComponent(210, 255);
      img.addMaskColorComponent(210, 255);
      float iOffsetX = 1.0F;
      float iOffsetY = 1.0F;
      int imgW = img.getWidth();
      int imgH = img.getHeight();
      int fw = width;
      int fh = height;
      float initSize = 65.0F;
      float iwRate = initSize;
      float ihRate = initSize;
      float wigAspect = (float)fh / (float)fw;
      float imgAspect = (float)imgH / (float)imgW;
      if (imgAspect <= wigAspect) {
         ihRate = initSize * (float)imgH / (float)imgW * (float)fw / (float)fh;
         if ((double)ihRate < 66.0) {
            iOffsetY = (float)((100 - (double)ihRate) / 2.0);
         }
      } else {
         iwRate = initSize * (float)imgW / (float)imgH * (float)fh / (float)fw;
         if ((double)iwRate < 66.0) {
            iOffsetX = (float)((66.0 - (double)iwRate) / 2.0);
         }
      }

      wid.addImage(img, (double)iOffsetX, (double)iOffsetY, (double)iwRate, (double)ihRate);
      TElPDFSignatureWidgetTextList customText = wid.getCustomText();
      int fontsize = this.signdata.getFontSize();
      String strTxt;

      if (this.signdata.isSignerVisible() && this.signdata.getSignerName() != null) {
         strTxt = "Digitally Signed by";
         if (customText.add(strTxt, (double)this.signdata.getSignerX(), (double)this.signdata.getSignerY()+21, (double)fontsize) == -1) {
            throw new Exception("Error: Unable to add signature label");
         }
      }
      if (this.signdata.isSignerVisible() && this.signdata.getSignerName() != null) {
         strTxt = this.signdata.getSignerName();
         if (customText.add(strTxt, (double)this.signdata.getSignerX(), (double)this.signdata.getSignerY()+14, (double)fontsize) == -1) {
            throw new Exception("Error: Unable to add signer name");
         }
      }
      if (this.signdata.isSignerVisible() && this.signdata.getSignerName() != null) {
         strTxt =this.result.getSignDate();
         if (customText.add(strTxt, (double)this.signdata.getSignerX(), (double)this.signdata.getSignerY()+7, (double)fontsize) == -1) {
            throw new Exception("Error: Unable to add date");
         }
      }
      if (this.signdata.isSignerVisible() && this.signdata.getSignerName() != null) {
         strTxt = this.result.getSignTime();
         if (customText.add(strTxt, (double)this.signdata.getSignerX(), (double)this.signdata.getSignerY(), (double)fontsize) == -1) {
            throw new Exception("Error: Unable to add time");
         }
      }*/
   }

   public void setSignatureInfo(rw.dsDemo.dto.signatureInfo signatureInfo) {
      this.signatureInfo = signatureInfo;
   }
   public void setEmptyFieldSign(boolean isEmptyFieldSign) {
      this.isEmptyFieldSign = isEmptyFieldSign;
   }
   public void setTrustedCert(TElCustomCertStorage trustedCert) {
      System.out.println("Set tresutedcertificate.pem: " + trustedCert.getCount());
      this.trustedCert = trustedCert;
   }
}
