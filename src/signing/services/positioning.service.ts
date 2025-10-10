import { Injectable } from '@nestjs/common';
import { promises as fs } from 'node:fs';
import { PDFDocument } from 'pdf-lib';

import { PositionOptionsDto } from '../dto/sign-request.dto';
import { searchKeywordInPdf } from '../utils/pdf-keyword-search';

export interface SignaturePosition {
  page: number;
  x: number;
  y: number;
  width: number;
  height: number;
}

@Injectable()
export class PositioningService {
  private readonly defaultWidth = 160;
  private readonly defaultHeight = 80;

  async resolvePosition(docPath: string, options?: PositionOptionsDto): Promise<SignaturePosition> {
    const pdfBytes = await fs.readFile(docPath);
    const pdfDoc = await PDFDocument.load(pdfBytes);


    // Default positioning if no keyword is found (like Java's else block)
    let x = options?.offsetX ?? 419;
    let y = options?.offsetY ?? 22;
    let targetPage = options?.page ?? pdfDoc.getPageCount();

    // Set width and height (match Java: with text = 110x100, without text = 159x50)
    const signatureWidth = options?.width ?? 110;  // Java uses 110 with text
    const signatureHeight = options?.height ?? 100; // Java uses 100 with text

if (options?.keyword) {
  const keywordResult = await searchKeywordInPdf(pdfBytes, options.keyword);
  if (keywordResult) {
    const pageIndex = Math.min(keywordResult.page - 1, pdfDoc.getPageCount() - 1);
    const keywordPage = pdfDoc.getPage(pageIndex);
    const keywordPageHeight = keywordPage.getSize().height;
    targetPage = keywordResult.page;
    x = keywordResult.x;
    y = keywordPageHeight - (keywordResult.y + 70 + signatureHeight);
    return {
      page: targetPage,
      x,
      y,
      width: signatureWidth,
      height: signatureHeight
    };
  }
}

    return {
      page: targetPage,
      x,
      y,
      width: signatureWidth,
      height: signatureHeight
    };
  }
}