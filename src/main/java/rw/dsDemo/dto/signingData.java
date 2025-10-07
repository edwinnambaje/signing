/* By Gilbert Bizimana */
package rw.dsDemo.dto;
public class signingData {
   private String docFilePath = null;
   private String pfxFilePath = null;
   private String tempFilePath = null;
   private String signImgPath = null;
   private String password = null;
   private String signatureFieldName = null;
   private String signReason = null;
   private String signerName = null;
   private String docID = null;
   private String signerID = null;
   private String RootCAPath = null;
   private String caPath = null;
   private String UserCertPath = null;
   private String CRLsPaths = null;

   private int fontSize = 5;
   private boolean isSignerVisible = true;
   private int signerX = 1;
   private int signerY = 11;
   private boolean isSignatureVisible = true;
   boolean isChainVaild = true;
   boolean isAllPageShow = false;
   private byte[] pfxData = null;
   private int Page = 0;
   private int sWidth = 0;
   private int sHeight = 0;
   private int offsetX = -1;
   private int offsetY = -1;

   public String getCaPath() {
      return caPath;
   }

   public void setCaPath(String caPath) {
      this.caPath = caPath;
   }

   public String getRootCAPath() {
      return RootCAPath;
   }

   public void setRootCAPath(String rootCAPath) {
      RootCAPath = rootCAPath;
   }

   public String getUserCertPath() {
      return UserCertPath;
   }

   public void setUserCertPath(String userCertPath) {
      UserCertPath = userCertPath;
   }

   public String getCRLsPaths() {
      return CRLsPaths;
   }

   public void setCRLsPaths(String CRLsPaths) {
      this.CRLsPaths = CRLsPaths;
   }

   public String getTempFilePath() {
      return this.tempFilePath;
   }

   public String getPfxFilePath() {
      return pfxFilePath;
   }

   public void setPfxFilePath(String pfxFilePath) {
      this.pfxFilePath = pfxFilePath;
   }

   public void setTempFilePath(String tempFilePath) {
      this.tempFilePath = tempFilePath;
   }

   public String getDocFilePath() {
      return this.docFilePath;
   }

   public void setDocFilePath(String docFilePath) {
      this.docFilePath = docFilePath;
   }

   public String getSignImgPath() {
      return this.signImgPath;
   }

   public void setSignImgPath(String signImgPath) {
      this.signImgPath = signImgPath;
   }

   public byte[] getPfxData() {
      return this.pfxData;
   }

   public void setPfxData(byte[] pfxData) {
      this.pfxData = pfxData;
   }

   public String getPassword() {
      return this.password;
   }

   public void setPassword(String password) {
      this.password = password;
   }

   public String getSignatureFieldName() {
      return this.signatureFieldName;
   }

   public String getSignReason() {
      return this.signReason;
   }

   public String getSignerName() {
      return this.signerName;
   }

   public void setSignerName(String signerName) {
      this.signerName = signerName;
   }

   public String getDocID() {
      return this.docID;
   }

   public void setDocID(String docID) {
      this.docID = docID;
   }

   public boolean isSignerVisible() {
      return this.isSignerVisible;
   }

   public void setSignerVisible(boolean isSignerVisible) {
      this.isSignerVisible = isSignerVisible;
   }

   public boolean getSignatureVisible() {
      return this.isSignatureVisible;
   }

   public void setSignatureVisible(boolean isSignatureVisible) {
      this.isSignatureVisible = isSignatureVisible;
   }

   public String getSignerID() {
      return this.signerID;
   }

   public void setSignerID(String signerID) {
      this.signerID = signerID;
   }

   public String toString() {
      return "{signId=" + this.signatureFieldName + ", signReason=" + this.signReason + ", signerName=" + this.signerName + ", docId=" + this.docID + "}";
   }

   public int getWidth() {
      return this.sWidth;
   }

   public void setWidth(int sWidth) {
      this.sWidth = sWidth;
   }

   public int getHeight() {
      return this.sHeight;
   }

   public void setHeight(int sHeight) {
      this.sHeight = sHeight;
   }

   public int getOffsetX() {
      return this.offsetX;
   }

   public void setOffsetX(int offsetX) {
      this.offsetX = offsetX;
   }

   public int getOffsetY() {
      return this.offsetY;
   }

   public void setOffsetY(int offsetY) {
      this.offsetY = offsetY;
   }

   public int getPage() {
      return this.Page;
   }

   public void setPage(int page) {
      this.Page = page;
   }
   public boolean isChainVaild() {
      return this.isChainVaild;
   }

   public boolean isAllPageShow() {
      return this.isAllPageShow;
   }

   public int getSignerX() {
      return this.signerX;
   }

   public int getSignerY() {
      return this.signerY;
   }

   public int getFontSize() {
      return this.fontSize;
   }

}
