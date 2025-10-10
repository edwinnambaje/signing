import { getDocument } from 'pdfjs-dist/legacy/build/pdf.js';

export interface PdfKeywordSearchResult {
  page: number;
  x: number;
  y: number;
  height: number;
}

export async function searchKeywordInPdf(pdfBytes: Buffer, keyword: string): Promise<PdfKeywordSearchResult | null> {
  const loadingTask = getDocument({ data: new Uint8Array(pdfBytes) });
  const pdf = await loadingTask.promise;
  const lowerKeyword = keyword.toLowerCase();
  try {
    for (let pageNumber = 1; pageNumber <= pdf.numPages; pageNumber += 1) {
      const page = await pdf.getPage(pageNumber);
      const viewport = page.getViewport({ scale: 1.0 });
      const textContent = await page.getTextContent();
      console.log(`Page ${pageNumber}: Found ${textContent.items.length} text items`);
      let fullText = '';
      const textItems: any[] = [];
      
      for (const item of textContent.items) {
        if ('str' in item) {
          fullText += item.str;
          textItems.push(item);
        }
      }
      console.log(`  Full text on page: "${fullText}"`);
      if (fullText.toLowerCase().includes(lowerKeyword)) {
        console.log('✓ FOUND KEYWORD!');
        const firstItem = textItems[0];
        const [a, b, c, d, e, f] = firstItem.transform;
        const fontHeight = Math.sqrt(b * b + d * d) || 12;
        const yFromTop = viewport.height - f;
        
        console.log('  Page height:', viewport.height);
        console.log('  Y from bottom (pdfjs):', f);
        console.log('  Y from top (converted):', yFromTop);
        console.log('  X position:', e);
        
        return {
          page: pageNumber,
          x: e,
          y: yFromTop,
          height: fontHeight
        };
      }
    }
    
    console.log('Keyword not found in any page');
  } catch (error) {
    console.error('Error during keyword search:', error);
  } finally {
    await loadingTask.destroy();
  }
  return null;
}