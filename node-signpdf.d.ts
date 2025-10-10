declare module 'node-signpdf' {
  export default class SignPdf {
    sign(
      pdfBuffer: Buffer,
      p12Buffer: Buffer,
      options?: { passphrase?: string }
    ): Buffer;
  }
}

declare module 'node-signpdf/dist/helpers/plainAddPlaceholder' {
  export interface PlaceholderOptions {
    pdfBuffer: Buffer;
    reason?: string;
    location?: string;
    name?: string;
    contactInfo?: string;
  }

  export function plainAddPlaceholder(options: PlaceholderOptions): Buffer;
}