import { Injectable } from '@nestjs/common';

import { SignRequestDto } from './dto/sign-request.dto';
import { SigningResult } from './interfaces/signing-result.interface';
import { CertificateService } from './services/certificate.service';
import { CrlValidatorService } from './services/crl-validator.service';
import { PdfSigningService } from './services/pdf-signing.service';
import { PositioningService } from './services/positioning.service';
import { TimestampService } from './services/timestamp.service';
import { OcspValidatorService } from './services/ocsp-validator.service';

@Injectable()
export class SigningService {
  constructor(
    private readonly certificateService: CertificateService,
    private readonly crlValidatorService: CrlValidatorService,
    private readonly pdfSigningService: PdfSigningService,
    private readonly ocspValidatorService: OcspValidatorService,
    private readonly positioningService: PositioningService,
    private readonly timestampService: TimestampService
  ) {}

  async signDocument(payload: SignRequestDto): Promise<SigningResult> {
    try {
      const bundle = await this.certificateService.loadCertificateBundle(
        payload.pfxPath,
        payload.caCertPath,
        payload.rootCaCertPath,
        payload.password
      );

      await this.certificateService.validateCertificateChain(bundle);
      await this.crlValidatorService.validateCertificateAgainstCrl(
        bundle.certificate,
        payload.crlsRepoPath
      );
      // await this.ocspValidatorService.validateCertificateViaOcsp(bundle.certificate);
      const position = await this.positioningService.resolvePosition(payload.docPath, payload.position);
      console.log('Resolved signature position:', position);
      const { signedPath, signedPdf } = await this.pdfSigningService.signPdf({
        docPath: payload.docPath,
        outputPath: payload.outputPath,
        position,
        imgPath: payload.imgPath,
        signerCommonName: bundle.certificate.subject.getField('CN')?.value ?? payload.signerId,
        appearance: payload.appearance,
        password: payload.password,
        p12Buffer: bundle.rawPfx
      });

      const timestampTokenPath = await this.timestampService.requestTimestampToken(
        signedPdf,
        payload.docId
      );

      return {
        result: 'Signed',
        signedDocumentPath: signedPath,
        timestampTokenPath
      };
    } catch (error) {
      console.log('Error during signing process:', error);
      return {
        result: 'Rejected',
        reason: error instanceof Error ? error.message : 'Unknown error occurred during signing.'
      };
    }
  }
}
