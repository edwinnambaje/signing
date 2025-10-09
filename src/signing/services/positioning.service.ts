import { Injectable } from '@nestjs/common';
import { promises as fs } from 'node:fs';
import { PDFDocument } from 'pdf-lib';

import { PositionOptionsDto } from '../dto/sign-request.dto';
import { PdfKeywordSearchResult, searchKeywordInPdf } from '../utils/pdf-keyword-search';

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

    const targetPageIndex = options?.page ? options.page - 1 : pdfDoc.getPageCount() - 1;
    const page = pdfDoc.getPage(targetPageIndex >= 0 ? targetPageIndex : 0);
    const { height } = page.getSize();

    let x = options?.offsetX ?? 50;
    let y = options?.offsetY ?? height - this.defaultHeight - 50;

    if (options?.keyword) {
      const keywordResult = await searchKeywordInPdf(pdfBytes, options.keyword);
      if (keywordResult) {
        const pageIndex = Math.min(keywordResult.page - 1, pdfDoc.getPageCount() - 1);
        const keywordPage = pdfDoc.getPage(pageIndex);
        const pageHeight = keywordPage.getSize().height;
        x = keywordResult.x;
        y = pageHeight - keywordResult.y - (options?.height ?? this.defaultHeight) - 10;
        return {
          page: pageIndex + 1,
          x,
          y,
          width: options?.width ?? this.defaultWidth,
          height: options?.height ?? this.defaultHeight
        };
      }
    }

    return {
      page: targetPageIndex + 1,
      x,
      y,
      width: options?.width ?? this.defaultWidth,
      height: options?.height ?? this.defaultHeight
    };
  }
}
