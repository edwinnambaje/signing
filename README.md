# Java Digital Signature

![License](https://img.shields.io/badge/license-Proprietary-red)
![Java](https://img.shields.io/badge/Java-11%2B-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.5%2B-brightgreen)

A robust Java-based digital signature system for securely signing PDF documents with certificate validation, visual signatures, and timestamp authority integration.

## ✨ Features

- 📝 **PDF Document Signing** - Digitally sign PDF documents with X.509 certificates
- 🔒 **Certificate Validation** - Validate certificates against CRLs and certificate chains
- ⏱️ **Timestamp Authority** - Add legally-binding timestamps to signatures
- 🎯 **Flexible Positioning** - Keyword-based, coordinate-based, or field-based positioning
- 👁️ **Visual Signatures** - Custom signature images with signer details
- 🔑 **Password Protection** - Secure certificate access validation

## 🚀 Quick Start

### Prerequisites

- Java 11 or higher
- Maven 3.6+
- Access to Certificate Authority (CA) certificates
- Certificate Revocation Lists (CRLs)
- Timestamp Authority (TSA) service

### Installation

1. Clone this repository:
   ```bash
   git clone https://github.com/edwinnambaje/signingbackend.git
   cd signingbackend
   ```

2. Configure your environment (see Configuration section)

3. Build the project:
   ```bash
   mvn clean install
   ```

4. Run the application:
   ```bash
   java -jar target/digital-signature-1.0.0.jar
   ```

## ⚙️ Configuration

Create a `application.properties` file in the `src/main/resources` directory:

```properties
# Certificate paths
certificate.root-ca-path=/path/to/rootca/ROOTCA.der
certificate.ca-path=/path/to/ca/CA_Certificate.der
certificate.crls-path=/path/to/crls

# Timestamp authority
tsa.url=http://197.243.3.35:5299
tsa.username=your_username
tsa.password=your_password

# Signature appearance
signature.default-image-path=/path/to/default/signature.jpg
signature.keyword=Signature
```

## 💻 API Usage

### REST API

```bash
POST /sign
```

Request body:
```json
{
  "pfxPath": "/path/to/certificate.pfx",
  "rootCaCertPath": "/path/to/rootca.der",
  "CaCertPath": "/path/to/ca.der",
  "CRLsRepoPath": "/path/to/crls",
  "docID": "document-123",
  "SignerID": "user-456",
  "docPath": "/path/to/document.pdf",
  "imgPath": "/path/to/signature.jpg",
  "pwd": "certificate-password",
  "keyword": "Signature",
  "isSigner_Text_Shown": true
}
```

Response:
```json
{
  "result": "Signed"
}
```

## 📄 Core Components

```
src/
├── main/
│   ├── java/
│   │   └── rw/
│   │       └── dsDemo/
│   │           ├── controller/
│   │           │   └── documentSigningController.java
│   │           ├── service/
│   │           │   └── documentSigningService.java
│   │           ├── Authentication/
│   │           │   └── passwordCheck/
│   │           │       └── CertificateOwnershipVerifier.java
│   │           ├── CrlCertValidation/
│   │           │   └── CRLAndCertificateValidator.java
│   │           ├── dto/
│   │           │   ├── signatureInfo.java
│   │           │   ├── signingData.java
│   │           │   └── signingResult.java
│   │           └── util/
│   │               ├── TSAUtil.java
│   │               └── positionMakerUtil.java
│   └── resources/
│       └── application.properties
```

## 🛠️ Signature Positioning Methods

### 1. Keyword-Based
The system finds a keyword in the document (e.g., "Signature") and positions the signature nearby:

```java
List<positionMakerUtil> subWords = findSubWords(pdDocument, page, "Signature");
if (subWords.size() > 0) {
    positionMakerUtil sequence = subWords.get(subWords.size() - 1);
    signingData.setWidth(110);
    signingData.setHeight(100);
    signingData.setOffsetX((int) sequence.getX());
    signingData.setOffsetY((int) sequence.getY() - 70);
    signingData.setPage(page);
}
```

### 2. Coordinate-Based
Manually specify coordinates for signature placement:

```java
signingData.setWidth(159);
signingData.setHeight(100);
signingData.setOffsetX(419);
signingData.setOffsetY(22);
signingData.setPage(page);
```

## 🔍 Certificate Validation

The system performs comprehensive certificate validation:

```java
// Password verification
if (CertificateOwnershipVerifier.verifyCertificateOwnership(pfxPath, password)) {
    System.out.println("Certificate ownership verified.");
} else {
    throw new RuntimeException("Wrong password!");
}

// CRL validation
boolean isValid = CRLAndCertificateValidator.validateCertificate(
    pfxPath, password, crlsPath, rootCAPath
);
```

## 🎨 Visual Signature Customization

Signature appearance is customizable with text and images:

```java
// Add signature image
wid.addImage(img, iOffsetX, iOffsetY, iwRate, ihRate);

// Add text elements
TElPDFSignatureWidgetTextList customText = wid.getCustomText();
customText.add("Digitally Signed by", x, y + 21, fontSize);
customText.add(signerName, x, y + 14, fontSize);
customText.add(signDate, x, y + 7, fontSize);
customText.add(signTime, x, y, fontSize);
```

## 📋 Logging

The system provides comprehensive logging for troubleshooting:

```java
System.out.println("Starting Certificate Ownership Verification...");
// ...
System.out.println("Starting CRL and Certificate Validation...");
// ...
System.out.println("Certificate is valid.");
```

## 🔧 Troubleshooting

### Common Issues

- **Certificate Loading Errors**
  - Check certificate password
  - Verify certificate path exists
  - Ensure certificate format is PKCS#12/PFX

- **CRL Validation Failures**
  - Update CRLs
  - Check network connectivity to CA servers
  - Verify CRL paths are correct

- **Signature Positioning Issues**
  - Ensure the keyword exists in the document
  - Check page number validity
  - Validate coordinate calculations

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

Copyright © 2023 by Nambaje Edwin. All rights reserved.
