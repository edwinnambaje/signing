import { Body, Controller, HttpCode, HttpStatus, Post } from '@nestjs/common';

import { SignRequestDto } from './dto/sign-request.dto';
import { SigningService } from './signing.service';
import { SigningResult } from './interfaces/signing-result.interface';

@Controller('sign')
export class SigningController {
  constructor(private readonly signingService: SigningService) {}

  @Post()
  @HttpCode(HttpStatus.OK)
  async sign(@Body() payload: SignRequestDto): Promise<SigningResult> {
    return this.signingService.signDocument(payload);
  }
}
