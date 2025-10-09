import { getDocument } from 'pdfjs-dist/legacy/build/pdf.js';

export interface PdfKeywordSearchResult {
  page: number;
  x: number;
  y: number;
}

export async function searchKeywordInPdf(pdfBytes: Buffer, keyword: string): Promise<PdfKeywordSearchResult | null> {
  const loadingTask = getDocument({ data: new Uint8Array(pdfBytes) });
  const pdf = await loadingTask.promise;
  const lowerKeyword = keyword.toLowerCase();

  try {
    for (let pageNumber = 1; pageNumber <= pdf.numPages; pageNumber += 1) {
      const page = await pdf.getPage(pageNumber);
      const textContent = await page.getTextContent();
      for (const item of textContent.items) {
        if ('str' in item) {
          const content = item.str.toLowerCase();
          if (content.includes(lowerKeyword)) {
            const [a, b, c, d, e, f] = item.transform;
            const fontHeight = Math.sqrt(b * b + d * d) || 0;
            const y = f + fontHeight;
            return {
              page: pageNumber,
              x: e,
              y
            };
          }
        }
      }
    }
  } finally {
    await loadingTask.destroy();
  }

  return null;
}
