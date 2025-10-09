import { Injectable } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import axios from 'axios';
import { createHash } from 'node:crypto';
import { promises as fs } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

@Injectable()
export class TimestampService {
  constructor(private readonly configService: ConfigService) {}

  async requestTimestampToken(pdfBuffer: Buffer, docId: string): Promise<string | undefined> {
    const url = this.configService.get<string>('signing.tsa.url');
    if (!url) {
      return undefined;
    }

    const username = this.configService.get<string>('signing.tsa.username');
    const password = this.configService.get<string>('signing.tsa.password');
    const digest = createHash('sha256').update(pdfBuffer).digest('hex');

    try {
      const response = await axios.post(url, { documentId: docId, digest }, {
        responseType: 'arraybuffer',
        auth: username && password ? { username, password } : undefined,
        headers: {
          'Content-Type': 'application/json'
        }
      });

      const filePath = join(tmpdir(), `${docId}-${Date.now()}.tsr`);
      await fs.writeFile(filePath, Buffer.from(response.data));
      return filePath;
    } catch (error) {
      throw new Error('Failed to retrieve timestamp token from TSA.');
    }
  }
}
