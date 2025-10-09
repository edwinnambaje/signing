import { Type } from 'class-transformer';
import {
  IsBoolean,
  IsDefined,
  IsInt,
  IsNotEmpty,
  IsOptional,
  IsPositive,
  IsString,
  ValidateNested
} from 'class-validator';

export class SignerTextOptionsDto {
  @IsBoolean()
  @IsOptional()
  showSignerText?: boolean = true;

  @IsOptional()
  @IsString()
  reason?: string;

  @IsOptional()
  @IsString()
  location?: string;
}

export class PositionOptionsDto {
  @IsOptional()
  @IsString()
  keyword?: string;

  @IsOptional()
  @IsInt()
  @IsPositive()
  page?: number;

  @IsOptional()
  @IsInt()
  offsetX?: number;

  @IsOptional()
  @IsInt()
  offsetY?: number;

  @IsOptional()
  @IsInt()
  width?: number;

  @IsOptional()
  @IsInt()
  height?: number;
}

export class SignRequestDto {
  @IsString()
  @IsNotEmpty()
  pfxPath!: string;

  @IsString()
  @IsNotEmpty()
  rootCaCertPath!: string;

  @IsString()
  @IsNotEmpty()
  caCertPath!: string;

  @IsString()
  @IsNotEmpty()
  crlsRepoPath!: string;

  @IsString()
  @IsNotEmpty()
  docId!: string;

  @IsString()
  @IsNotEmpty()
  signerId!: string;

  @IsString()
  @IsNotEmpty()
  docPath!: string;

  @IsString()
  @IsOptional()
  outputPath?: string;

  @IsString()
  @IsOptional()
  imgPath?: string;

  @IsString()
  @IsNotEmpty()
  password!: string;

  @IsOptional()
  @ValidateNested()
  @Type(() => PositionOptionsDto)
  position?: PositionOptionsDto;

  @IsOptional()
  @ValidateNested()
  @Type(() => SignerTextOptionsDto)
  appearance?: SignerTextOptionsDto;
}
