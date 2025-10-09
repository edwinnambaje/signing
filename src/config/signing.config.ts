import { registerAs } from '@nestjs/config';

export const signingConfig = registerAs('signing', () => ({
  tsa: {
    url: process.env.TSA_URL ?? '',
    username: process.env.TSA_USERNAME ?? '',
    password: process.env.TSA_PASSWORD ?? ''
  },
  signature: {
    defaultImagePath: process.env.SIGNATURE_DEFAULT_IMAGE_PATH ?? '',
    keyword: process.env.SIGNATURE_KEYWORD ?? 'Signature'
  }
}));
