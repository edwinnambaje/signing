# Digital Signature Service (NestJS)

![License](https://img.shields.io/badge/license-Proprietary-red)
![Node.js](https://img.shields.io/badge/Node.js-18%2B-green)
![NestJS](https://img.shields.io/badge/NestJS-10-brightred)

A robust NestJS-based digital signature system for securely signing PDF documents with certificate validation, visual signatures, and timestamp authority integration.

## ✨ Features

- 📝 **PDF Document Signing** – Digitally sign PDF documents using PKCS#12 certificates (PFX)
- 🔒 **Certificate Validation** – Validate certificates against certificate chains and CRLs
- ⏱️ **Timestamp Authority** – Optional TSA integration with digest forwarding
- 🎯 **Flexible Positioning** – Keyword-based or coordinate-based signature placement
- 👁️ **Visual Signatures** – Overlay signature images and signer metadata
- 🔑 **Password Protection** – Verifies certificate ownership via PKCS#12 passphrase

## 🚀 Quick Start

### Prerequisites

- Node.js 18+
- npm 9+
- Access to Certificate Authority (CA) certificates
- Certificate Revocation Lists (CRLs)
- Timestamp Authority (TSA) endpoint (optional)

### Installation

1. Install dependencies:

   ```bash
   npm install
   ```

2. Build the project:

   ```bash
   npm run build
   ```

3. Run the application:

   ```bash
   npm start
   ```

   The service starts on port `3000` by default. Configure the `PORT` environment variable to override it.

### Development Mode

Run the server with automatic restarts:

```bash
npm run start:dev
```

## ⚙️ Configuration

Environment variables can be defined in a `.env` file or injected via your deployment platform.

| Variable | Description |
| --- | --- |
| `PORT` | HTTP port (default: `3000`) |
| `TSA_URL` | Timestamp authority endpoint |
| `TSA_USERNAME` | TSA HTTP basic auth username |
| `TSA_PASSWORD` | TSA HTTP basic auth password |
| `SIGNATURE_DEFAULT_IMAGE_PATH` | Optional default signature image path |
| `SIGNATURE_KEYWORD` | Default keyword used for placement |

## 💻 API Usage

### REST Endpoint

```http
POST /sign
Content-Type: application/json
```

Request body:

```json
{
  "pfxPath": "/path/to/certificate.pfx",
  "rootCaCertPath": "/path/to/rootca.der",
  "caCertPath": "/path/to/ca.der",
  "crlsRepoPath": "/path/to/crls",
  "docId": "document-123",
  "signerId": "user-456",
  "docPath": "/path/to/document.pdf",
  "outputPath": "/path/to/document-signed.pdf",
  "imgPath": "/path/to/signature.png",
  "password": "certificate-password",
  "position": {
    "keyword": "Signature",
    "page": 1,
    "offsetX": 420,
    "offsetY": 80,
    "width": 160,
    "height": 80
  },
  "appearance": {
    "showSignerText": true,
    "reason": "Approved",
    "location": "Kigali"
  }
}
```

Response:

```json
{
  "result": "Signed",
  "signedDocumentPath": "/path/to/document-signed.pdf",
  "timestampTokenPath": "/tmp/document-123-1700000000000.tsr"
}
```

When signing fails the API responds with:

```json
{
  "result": "Rejected",
  "reason": "Certificate chain validation failed."
}
```

## 📄 Core Architecture

```
src/
├── app.module.ts
├── main.ts
├── config/
│   └── signing.config.ts
└── signing/
    ├── dto/
    │   └── sign-request.dto.ts
    ├── interfaces/
    │   └── signing-result.interface.ts
    ├── services/
    │   ├── certificate.service.ts
    │   ├── crl-validator.service.ts
    │   ├── pdf-signing.service.ts
    │   ├── positioning.service.ts
    │   └── timestamp.service.ts
    ├── utils/
    │   └── pdf-keyword-search.ts
    ├── signing.controller.ts
    ├── signing.module.ts
    └── signing.service.ts
```

## 🔍 Certificate Validation

- **Ownership Verification** – Ensures the provided password unlocks the PKCS#12 certificate.
- **Chain Validation** – Validates the signer certificate against the CA and root certificates.
- **CRL Checking** – Parses PEM or DER encoded CRL files and ensures the certificate is not revoked.

## 🎨 Signature Appearance & Positioning

- **Keyword-based placement** – Uses PDF text extraction to locate keywords and position the signature nearby.
- **Coordinate overrides** – Provide explicit coordinates and dimensions for full control.
- **Visual customization** – Optional signature image and signer metadata overlay.

## ⏱️ Timestamp Authority Integration

If `TSA_URL` is provided the service forwards a SHA-256 digest of the signed PDF to the TSA endpoint and stores the binary response (`.tsr`) in the system temp directory.

## 🛠️ Troubleshooting

- **Invalid password** – Ensure the PFX password is correct.
- **Certificate chain failure** – Verify CA and Root certificates match the signer certificate chain.
- **CRL lookup errors** – Confirm CRL directory contains valid `.crl` files in PEM or DER format.
- **Keyword not found** – Provide fallback coordinates or confirm the keyword exists on the target page.

## 👥 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m "feat: add amazing feature"`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

Copyright © 2024 by Nambaje Edwin. All rights reserved.
