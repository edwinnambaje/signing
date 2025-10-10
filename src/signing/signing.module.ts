import { Module } from '@nestjs/common';
import { ConfigModule } from '@nestjs/config';

import { SigningController } from './signing.controller';
import { SigningService } from './signing.service';
import { CertificateService } from './services/certificate.service';
import { CrlValidatorService } from './services/crl-validator.service';
import { PdfSigningService } from './services/pdf-signing.service';
import { PositioningService } from './services/positioning.service';
import { TimestampService } from './services/timestamp.service';
import { OcspValidatorService } from './services/ocsp-validator.service';

@Module({
  imports: [ConfigModule],
  controllers: [SigningController],
  providers: [
    SigningService,
    CertificateService,
    CrlValidatorService,
    PdfSigningService,
    PositioningService,
    TimestampService,
    OcspValidatorService
  ]
})
export class SigningModule {}
