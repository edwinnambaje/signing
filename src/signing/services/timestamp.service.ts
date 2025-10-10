import { Injectable } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { createHash } from 'node:crypto';
import { promises as fs } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import * as net from 'node:net';

@Injectable()
export class TimestampService {
  constructor(private readonly configService: ConfigService) {}

  async requestTimestampToken(pdfBuffer: Buffer, docId: string): Promise<string | undefined> {
    const url = this.configService.get<string>('SIGNING_TSA_URL') || 
                this.configService.get<string>('signing.tsa.url');
    
    if (!url) {
      console.log('TSA URL not configured, skipping timestamp');
      return undefined;
    }

    const username = this.configService.get<string>('SIGNING_TSA_USERNAME') || 
                     this.configService.get<string>('signing.tsa.username');
    const password = this.configService.get<string>('SIGNING_TSA_PASSWORD') || 
                     this.configService.get<string>('signing.tsa.password');
    const digest = createHash('sha256').update(pdfBuffer).digest('hex');

    try {
      const responseData = await this.makeTimestampRequestRaw(url, docId, digest, username, password);
      
      const filePath = join(tmpdir(), `${docId}-${Date.now()}.tsr`);
      await fs.writeFile(filePath, responseData);
      console.log('Timestamp token saved to:', filePath);
      return filePath;
    } catch (error) {
      console.log('Error requesting timestamp token:', error);
      return undefined;
    }
  }

  private makeTimestampRequestRaw(
    url: string,
    docId: string,
    digest: string,
    username?: string,
    password?: string
  ): Promise<Buffer> {
    return new Promise((resolve, reject) => {
      const urlObj = new URL(url);
      const postData = JSON.stringify({ documentId: docId, digest });
      const auth = username && password 
        ? Buffer.from(`${username}:${password}`).toString('base64')
        : null;
      const httpRequest = [
        `POST ${urlObj.pathname || '/'} HTTP/1.1`,
        `Host: ${urlObj.hostname}:${urlObj.port || 80}`,
        `Content-Type: application/json`,
        `Content-Length: ${Buffer.byteLength(postData)}`,
        ...(auth ? [`Authorization: Basic ${auth}`] : []),
        `Connection: close`,
        '',
        postData
      ].join('\r\n');

      const socket = net.connect({
        host: urlObj.hostname,
        port: parseInt(urlObj.port || '80')
      });

      const chunks: Buffer[] = [];

      socket.on('connect', () => {
        socket.write(httpRequest);
      });

      socket.on('data', (chunk) => {
        chunks.push(chunk);
      });

      socket.on('end', () => {
        const fullResponse = Buffer.concat(chunks);
        
        // Find the end of headers (double CRLF)
        const headerEnd = fullResponse.indexOf('\r\n\r\n');
        if (headerEnd === -1) {
          reject(new Error('Invalid HTTP response'));
          return;
        }

        // Extract body (the timestamp token)
        const body = fullResponse.slice(headerEnd + 4);
        
        console.log('Timestamp response received, size:', body.length);
        resolve(body);
      });

      socket.on('error', (error) => {
        reject(error);
      });
    });
  }
}