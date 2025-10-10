export interface SigningResult {
  result: 'Signed' | 'Rejected';
  signedDocumentPath?: string;
  timestampTokenPath?: string;
  reason?: string;
}
