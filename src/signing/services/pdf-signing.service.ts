import { Injectable } from '@nestjs/common';
import SignPdf from 'node-signpdf';
import { plainAddPlaceholder } from 'node-signpdf/dist/helpers/plainAddPlaceholder';
import { PDFDocument, StandardFonts, rgb } from 'pdf-lib';
import { promises as fs } from 'node:fs';
import { dirname } from 'node:path';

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

    if (appearance?.showSignerText ?? true) {
      const font = await pdfDoc.embedFont(StandardFonts.Helvetica);
      const fontSize = 10;
      const margin = 6;
      const textX = position.x + position.width + 10;
      let textY = position.y + position.height - fontSize;

      const lines = [
        'Digitally Signed by',
        signerCommonName,
        ...(appearance?.reason ? [`Reason: ${appearance.reason}`] : []),
        ...(appearance?.location ? [`Location: ${appearance.location}`] : [])
      ];

      for (const line of lines) {
        targetPage.drawText(line, {
          x: textX,
          y: textY,
          size: fontSize,
          font,
          color: rgb(0, 0, 0)
        });
        textY -= fontSize + margin;
      }
    }

    const modifiedPdfBytes = await pdfDoc.save();
    const pdfBuffer = Buffer.from(modifiedPdfBytes);

    const pdfWithPlaceholder = plainAddPlaceholder({
      pdfBuffer,
      reason: appearance?.reason ?? 'Document signed digitally',
      location: appearance?.location,
      name: signerCommonName,
      contactInfo: appearance?.location
    });

    const signer = new SignPdf();
    const signedPdf = signer.sign(pdfWithPlaceholder, p12Buffer, { passphrase: password });

    const targetPath = outputPath ?? this.buildOutputPath(docPath);
    await fs.mkdir(dirname(targetPath), { recursive: true });
    await fs.writeFile(targetPath, signedPdf);

    return { signedPath: targetPath, signedPdf };
  }

  private buildOutputPath(docPath: string): string {
    const extensionIndex = docPath.lastIndexOf('.');
    if (extensionIndex === -1) {
      return `${docPath}-signed.pdf`;
    }
    return `${docPath.slice(0, extensionIndex)}-signed${docPath.slice(extensionIndex)}`;
  }
}
