/* By Gilbert Bizimana */
package rw.dsDemo.dto;

import secureblackbox.PDF.TElPDFSignature;
import secureblackbox.PDF.TElPDFSignatureInfo;
import secureblackbox.PDF.TElPDFSignatureWidgetProps;

public class signatureInfo {
   private int signEntryIdx;
   private int emptyFieldIdx;
   private int Page;
   private int width;
   private int height;
   private int offsetX;
   private int offsetY;

   public void setAppearance(TElPDFSignatureInfo info) {
      this.setWidth(info.getWidth());
      this.setHeight(info.getHeight());
      this.setOffsetX(info.getOffsetX());
      this.setOffsetY(info.getOffsetY());
   }

   public void setInfos(TElPDFSignature sign) {
      TElPDFSignatureWidgetProps pro = sign.getWidgetProps();
      this.setWidth(pro.getWidth());
      this.setHeight(pro.getHeight());
      this.setOffsetX(pro.getOffsetX());
      this.setOffsetY(pro.getOffsetY());
   }

   public void clear() {
      this.signEntryIdx = 0;
      this.width = 0;
      this.height = 0;
      this.offsetX = 0;
      this.offsetY = 0;
   }

   public int getSignEntryIdx() {
      return this.signEntryIdx;
   }

   public void setSignEntryIdx(int selectIdx) {
      this.signEntryIdx = selectIdx;
   }

   public int getWidth() {
      return this.width;
   }

   public void setWidth(int width) {
      this.width = width;
   }

   public int getHeight() {
      return this.height;
   }

   public void setHeight(int height) {
      this.height = height;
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

   public void setPage(int page) {
      this.Page = page;
   }

   public int getEmptyFieldIdx() {
      return this.emptyFieldIdx;
   }

   public void setEmptyFieldIdx(int emptyFieldIdx) {
      this.emptyFieldIdx = emptyFieldIdx;
   }
}
