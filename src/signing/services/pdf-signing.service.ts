import { Injectable } from '@nestjs/common';
import { SignPdf } from '@signpdf/signpdf';
import { plainAddPlaceholder } from '@signpdf/placeholder-plain';
import { PDFDocument, StandardFonts, rgb } from 'pdf-lib';
import { promises as fs } from 'node:fs';
import { dirname } from 'node:path';
import { P12Signer } from '@signpdf/signer-p12';

import { SignerTextOptionsDto } from '../dto/sign-request.dto';
import { SignaturePosition } from './positioning.service';

export interface PdfSigningOptions {
  docPath: string;
  outputPath?: string;
  position: SignaturePosition;
  imgPath?: string;
  signerCommonName: string;
  appearance?: SignerTextOptionsDto;
  password: string;
  p12Buffer: Buffer;
}

@Injectable()
export class PdfSigningService {
  async signPdf(options: PdfSigningOptions): Promise<{ signedPath: string; signedPdf: Buffer }> {
    const {
      docPath,
      outputPath,
      position,
      imgPath,
      signerCommonName,
      appearance,
      password,
      p12Buffer
    } = options;

    const pdfBytes = await fs.readFile(docPath);
    const pdfDoc = await PDFDocument.load(pdfBytes);
    const targetPage = pdfDoc.getPage(position.page - 1);

    if (imgPath) {
      const imageBytes = await fs.readFile(imgPath);
      const extension = imgPath.toLowerCase().endsWith('.png') ? 'png' : 'jpg';
      const embeddedImage =
        extension === 'png'
          ? await pdfDoc.embedPng(imageBytes)
          : await pdfDoc.embedJpg(imageBytes);
      targetPage.drawImage(embeddedImage, {
        x: position.x,
        y: position.y,
        width: position.width,
        height: position.height
      });
    }

    // Add signature text exactly like Java does
    if (appearance?.showSignerText ?? true) {
      const font = await pdfDoc.embedFont(StandardFonts.Helvetica);
      const fontSize = 10;
      
      // Calculate text position relative to image (like Java code)
      // Java uses: signerX and signerY with offsets +21, +14, +7, 0
      const textX = position.x + position.width + 10; // Position to the right of image
      const baseY = position.y + position.height; // Start from top of signature box
      
      // Get current date and time in the format Java uses
      const now = new Date();
      const signDate = this.formatDate(now); // DD/MM/YYYY
      const signTime = this.formatTime(now); // HH:MM:SS

      // Draw text exactly like Java (4 lines with specific offsets)
      // Line 1: "Digitally Signed by" at baseY - 21
      targetPage.drawText('Digitally Signed by', {
        x: textX,
        y: baseY - 21,
        size: fontSize,
        font,
        color: rgb(0, 0, 0)
      });

      // Line 2: Signer name at baseY - 28 (14 from base + 14 spacing)
      targetPage.drawText(signerCommonName, {
        x: textX,
        y: baseY - 35,
        size: fontSize,
        font,
        color: rgb(0, 0, 0)
      });
      targetPage.drawText(signDate, {
        x: textX,
        y: baseY - 49,
        size: fontSize,
        font,
        color: rgb(0, 0, 0)
      });

      // Line 4: Time at baseY - 56 (14 + 14 + 14 + 14)
      targetPage.drawText(signTime, {
        x: textX,
        y: baseY - 63,
        size: fontSize,
        font,
        color: rgb(0, 0, 0)
      });

      // Add optional reason and location if provided
      let extraY = baseY - 77; // Start below the timestamp
      if (appearance?.reason) {
        targetPage.drawText(`Reason: ${appearance.reason}`, {
          x: textX,
          y: extraY,
          size: fontSize,
          font,
          color: rgb(0, 0, 0)
        });
        extraY -= 14;
      }

      if (appearance?.location) {
        targetPage.drawText(`Location: ${appearance.location}`, {
          x: textX,
          y: extraY,
          size: fontSize,
          font,
          color: rgb(0, 0, 0)
        });
      }
    }

    // Save with options to preserve PDF structure for signing
    const modifiedPdfBytes = await pdfDoc.save({
      useObjectStreams: false,
      addDefaultPage: false,
      objectsPerTick: Infinity
    });
    
    const pdfBuffer = Buffer.from(modifiedPdfBytes);

    const pdfWithPlaceholder = plainAddPlaceholder({
      pdfBuffer,
      reason: appearance?.reason ?? 'Document signed digitally',
      location: appearance?.location ?? '',
      name: signerCommonName,
      contactInfo: appearance?.location ?? ''
    });

    // Create P12 signer and sign the PDF
    const signer = new P12Signer(p12Buffer, { passphrase: password });
    const signPdf = new SignPdf();
    const signedPdf = await signPdf.sign(pdfWithPlaceholder, signer);

    const targetPath = outputPath ?? this.buildOutputPath(docPath);
    await fs.mkdir(dirname(targetPath), { recursive: true });
    await fs.writeFile(targetPath, signedPdf);

    return { signedPath: targetPath, signedPdf };
  }

  private formatDate(date: Date): string {
    // Format: DD/MM/YYYY (like Java SimpleDateFormat "dd-MM-yyyy")
    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();
    return `${day}/${month}/${year}`;
  }

  private formatTime(date: Date): string {
    // Format: HH:MM:SS (like Java SimpleDateFormat "HH:mm:ss")
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    return `${hours}:${minutes}:${seconds}`;
  }

  private buildOutputPath(docPath: string): string {
    const extensionIndex = docPath.lastIndexOf('.');
    if (extensionIndex === -1) {
      return `${docPath}-signed.pdf`;
    }
    return `${docPath.slice(0, extensionIndex)}-signed${docPath.slice(extensionIndex)}`;
  }
}