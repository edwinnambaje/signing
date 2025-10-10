import { Injectable } from '@nestjs/common';
import * as forge from 'node-forge';
import { promises as fs } from 'node:fs';

export interface CertificateBundle {
  certificate: forge.pki.Certificate;
  caCertificate: forge.pki.Certificate;
  rootCertificate: forge.pki.Certificate;
  p12: forge.pkcs12.Pkcs12Pfx;
  rawPfx: Buffer;
}

@Injectable()
export class CertificateService {
  async verifyOwnership(
    pfxPath: string,
    password: string
  ): Promise<{ p12: forge.pkcs12.Pkcs12Pfx; buffer: Buffer }> {
    const pfxBuffer = await fs.readFile(pfxPath);
    try {
      const asn1 = forge.asn1.fromDer(pfxBuffer.toString('binary'));
      const p12 = forge.pkcs12.pkcs12FromAsn1(asn1, password);
      return { p12, buffer: pfxBuffer };
    } catch (error) {
      console.log('Error parsing PFX file:', error);
      throw new Error('Invalid certificate password or corrupt PFX file.');
    }
  }

  async loadCertificateBundle(
    pfxPath: string,
    caCertPath: string,
    rootCertPath: string,
    password: string
  ): Promise<CertificateBundle> {
    const { p12, buffer } = await this.verifyOwnership(pfxPath, password);
    const certificate = this.extractCertificate(p12);
    const caCertificate = await this.readCertificate(caCertPath);
    const rootCertificate = await this.readCertificate(rootCertPath);

    return {
      certificate,
      caCertificate,
      rootCertificate,
      p12,
      rawPfx: buffer
    };
  }

  async validateCertificateChain(bundle: CertificateBundle): Promise<void> {
    const { certificate, caCertificate, rootCertificate } = bundle;
    const caStore = forge.pki.createCaStore([rootCertificate, caCertificate]);

    try {
      forge.pki.verifyCertificateChain(caStore, [certificate]);
    } catch (error) {
      throw new Error('Certificate chain validation failed.');
    }
  }

  private extractCertificate(p12: forge.pkcs12.Pkcs12Pfx): forge.pki.Certificate {
    for (const safeContent of p12.safeContents) {
      for (const safeBag of safeContent.safeBags) {
        if (safeBag.cert) {
          return safeBag.cert as forge.pki.Certificate;
        }
      }
    }
    throw new Error('Unable to extract certificate from PFX.');
  }

  private async readCertificate(path: string): Promise<forge.pki.Certificate> {
    console.log(`Reading certificate from path: ${path}`);
    const buffer = await fs.readFile(path);

    try {
      const pem = buffer.toString('utf8');
      if (pem.includes('BEGIN CERTIFICATE')) {
        return forge.pki.certificateFromPem(pem);
      }
    } catch (error) {
      // continue with DER parsing
    }

    const asn1 = forge.asn1.fromDer(buffer.toString('binary'));
    return forge.pki.certificateFromAsn1(asn1);
  }
}
