import { Injectable } from '@nestjs/common';
import * as forge from 'node-forge';
import { promises as fs } from 'node:fs';
import { join } from 'node:path';

@Injectable()
export class CrlValidatorService {
  async validateCertificateAgainstCrl(
    certificate: forge.pki.Certificate,
    crlDirectory: string
  ): Promise<void> {
    const revokedSerials = await this.collectRevokedSerials(crlDirectory);
    if (revokedSerials.has(certificate.serialNumber)) {
      throw new Error('Certificate has been revoked according to CRL.');
    }
  }

  private async collectRevokedSerials(directory: string): Promise<Set<string>> {
    const entries = await fs.readdir(directory);
    const revoked = new Set<string>();

    for (const entry of entries) {
      const fullPath = join(directory, entry);
      const buffer = await fs.readFile(fullPath);
      let crl: any; // Use 'any' since TypeScript definitions are incomplete

      try {
        const pem = buffer.toString('utf8');
        if (pem.includes('BEGIN X509 CRL')) {
          // Type assertion for missing function
          crl = (forge.pki as any).certificateRevocationListFromPem(pem);
        }
      } catch (error) {
        // fall back to DER parsing
      }

      if (!crl) {
        try {
          const asn1 = forge.asn1.fromDer(buffer.toString('binary'));
          // Type assertion for missing function
          crl = (forge.pki as any).certificateRevocationListFromAsn1(asn1);
        } catch (error) {
          continue;
        }
      }

      if (crl?.revokedCertificates) {
        for (const revokedCert of crl.revokedCertificates) {
          revoked.add(revokedCert.serialNumber);
        }
      }
    }

    return revoked;
  }
}