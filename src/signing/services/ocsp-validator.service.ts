import { Injectable } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import axios from 'axios';
import * as forge from 'node-forge';

@Injectable()
export class OcspValidatorService {
  private readonly vaUrl = 'https://va.govca.rw/va-service';
  
  constructor(private readonly configService: ConfigService) {}

  async validateCertificateViaOcsp(certificate: forge.pki.Certificate): Promise<void> {
    const apiKey = this.configService.get<string>('VA_API_KEY') || "DF8636ACF8CB4C28";
    console.log(`VA API Key: ${apiKey ? '****' : 'Not Set'}`);
    if (!apiKey) {
      console.log('VA API key not configured, skipping OCSP validation');
      return;
    }
    try {
      const certPem = forge.pki.certificateToPem(certificate);
      const response = await axios.post(
        `${this.vaUrl}`,
        { certString: certPem },
        {
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${apiKey}`
          }
        }
      );
      console.log('response.data:', response);
      if (response.data.code !== 2000) {
        throw new Error(`OCSP validation failed: ${response.data.message}`);
      }
      console.log('OCSP validation successful');
    } catch (error) {
      throw new Error(`Certificate OCSP validation failed: ${error}`);
    }
  }
}