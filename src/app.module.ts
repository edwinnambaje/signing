import { Module } from '@nestjs/common';
import { ConfigModule } from '@nestjs/config';

import { signingConfig } from './config/signing.config';
import { SigningModule } from './signing/signing.module';

@Module({
  imports: [
    ConfigModule.forRoot({
      isGlobal: true,
      load: [signingConfig]
    }),
    SigningModule
  ]
})
export class AppModule {}
