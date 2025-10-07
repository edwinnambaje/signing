/* By Gilbert Bizimana */
package rw.dsDemo.dto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class signingResult {
   private String docID = null;
   private String signingTime = null;
   private String Source = null;
   private String padesLvl = null;
   private String userDN = null;
   private String signerID = null;
   private String signatureFieldName = null;
   private String subjectAltName = null;
   private String startDate = null;
   private String endDate = null;
   private String signDate = null;
   private String signTime = null;
   private int page = 0;

   public void clear() {
      this.docID = null;
      this.signingTime = null;
      this.Source = null;
      this.padesLvl = null;
      this.userDN = null;
      this.signerID = null;
      this.signatureFieldName = null;
      this.page = 0;
   }

   public String getDocID() {
      return this.docID;
   }

   public void setDocID(String docID) {
      this.docID = docID;
   }

   public String getSigningTime() {
      return this.signingTime;
   }

   public void setSigningTime(Date signingTime) {
      long longUtcTime = signingTime.getTime();
      TimeZone zone = TimeZone.getDefault();
      int offset = zone.getOffset(longUtcTime);
      long longLocalTime = longUtcTime + (long)offset;
      Date dateLocalTime = new Date();
      dateLocalTime.setTime(longLocalTime);
      SimpleDateFormat sDate = new SimpleDateFormat("MM/dd/yyyy");
      SimpleDateFormat sTime = new SimpleDateFormat("HH:mm:ss");
      this.signDate = sDate.format(dateLocalTime);
      this.signTime = sTime.format(dateLocalTime);
      this.signingTime = this.signDate + " " + this.signTime;
   }

   public String getSource() {
      return this.Source;
   }

   public void setSource(String source) {
      this.Source = source;
   }

   public int getPage() {
      return this.page;
   }

   public void setPage(int page) {
      this.page = page;
   }

   public String getPadesLvl() {
      return this.padesLvl;
   }

   public void setPadesLvl(String padesLvl) {
      this.padesLvl = padesLvl;
   }

   public String getUserDN() {
      return this.userDN;
   }

   public void setUserDN(String userDN) {
      this.userDN = userDN;
   }

   public String getSignerID() {
      return this.signerID;
   }

   public void setSignerID(String signerID) {
      this.signerID = signerID;
   }

   public String getSignatureFieldName() {
      return this.signatureFieldName;
   }

   public void setSignatureFieldName(String signatureFieldName) {
      this.signatureFieldName = signatureFieldName;
   }

   public String getSubjectAltName() {
      return this.subjectAltName;
   }

   public void setSubjectAltName(String subjectAltName) {
      this.subjectAltName = subjectAltName;
   }

   public String getStartDate() {
      return this.startDate;
   }

   public void setStartDate(String startDate) {
      this.startDate = startDate;
   }

   public String getEndDate() {
      return this.endDate;
   }

   public void setEndDate(String endDate) {
      this.endDate = endDate;
   }

   public String getSignDate() {
      return this.signDate;
   }

   public void setSignDate(String signDate) {
      this.signDate = signDate;
   }

   public String getSignTime() {
      return this.signTime;
   }

}
