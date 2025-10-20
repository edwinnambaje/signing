# PKI Document Signing System - Frontend

A modern, responsive web interface for the PKI Document Signing System built with HTML, CSS, and vanilla JavaScript.

## Features

### Certificate Upload
- Upload PFX/P12 certificate files
- Certificate validation with password
- User ID or TIN verification
- Display certificate details (email, issue date, expiration date)
- Certificate path storage for later use

### Document Signing
- Sign PDF documents with registered certificates
- Configure signature position using keywords
- Customize signature appearance (with/without signer text)
- Support for multiple certificate authorities
- CRL (Certificate Revocation List) validation

## Project Structure

```
src/main/resources/static/
├── index.html          # Main HTML interface
├── css/
│   └── styles.css      # Styling and layout
└── js/
    └── app.js          # JavaScript functionality
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven
- Spring Boot application running on port 9190

### Running the Application

1. Start the Spring Boot backend:
   ```bash
   ./mvnw spring-boot:run
   ```

2. Open your browser and navigate to:
   ```
   http://localhost:9190
   ```

## Usage Guide

### 1. Upload Certificate

**Step 1:** Click on the "Certificate Upload" tab

**Step 2:** Fill in the form:
- **Certificate File**: Select your .pfx or .p12 file
- **Certificate Password**: Enter the password for your certificate
- **User ID or TIN**: Enter your user identifier or TIN

**Step 3:** Click "Upload Certificate"

**Result:** You will see:
- Email associated with the certificate
- Issue date
- Expiration date
- File path where the certificate is stored

### 2. Sign Document

**Step 1:** Click on the "Sign Document" tab

**Step 2:** Fill in the required fields:

**Certificate Information:**
- **PFX Certificate Path**: Full path to your uploaded certificate
  - Example: `C:/Users/Administrator/Desktop/Demo/Resources/UploadedCerts/123456.pfx`
- **Certificate Password**: Your certificate password

**Document Information:**
- **Document Path**: Full path to the PDF document you want to sign
  - Example: `C:/Users/Administrator/Desktop/documents/contract.pdf`
- **Signature Image Path**: Full path to your signature image (PNG format)
  - Example: `C:/Users/Administrator/Desktop/signatures/signature.png`

**Certificate Authority Paths:**
- **Root CA Certificate Path**: Path to root CA certificate (.der file)
- **CA Certificate Path**: Path to intermediate CA certificate (.cer file)
- **CRL Repository Path**: Path to folder containing CRL files

**Signature Configuration:**
- **Signature Position Keyword**: Text in the PDF where signature should appear
  - Example: `Signature:`
- **Document ID**: Unique identifier for the document
- **Signer ID**: Unique identifier for the signer
- **Show Signer Text**: Check to display signer name on signature

**Step 3:** Click "Sign Document"

**Result:** Document will be digitally signed and saved

## API Endpoints

### Upload Certificate
- **URL**: `/uploadFile`
- **Method**: `POST`
- **Content-Type**: `multipart/form-data`
- **Parameters**:
  - `file`: Certificate file (.pfx/.p12)
  - `password`: Certificate password
  - `UserId`: User ID or TIN

**Success Response:**
```json
{
  "email": "user@example.com",
  "issueDate": "2025-01-01",
  "expirationDate": "2026-01-01",
  "certPfxPath": "/path/to/stored/certificate.pfx"
}
```

### Sign Document
- **URL**: `/sign`
- **Method**: `POST`
- **Content-Type**: `application/json`

**Request Body:**
```json
{
  "pfxPath": "/path/to/certificate.pfx",
  "pwd": "password",
  "docPath": "/path/to/document.pdf",
  "imgPath": "/path/to/signature.png",
  "rootCaCertPath": "/path/to/rootCA.der",
  "CaCertPath": "/path/to/CA.cer",
  "CRLsRepoPath": "/path/to/CRLs",
  "keyword": "Signature:",
  "docID": "DOC001",
  "SignerID": "SIGNER001",
  "isSigner_Text_Shown": true
}
```

**Success Response:**
```json
{
  "result": "Signed"
}
```

## Features Breakdown

### User Interface
- **Responsive Design**: Works on desktop, tablet, and mobile devices
- **Modern Styling**: Clean, professional appearance with gradient background
- **Tab Navigation**: Easy switching between upload and signing functions
- **Form Validation**: Real-time input validation with visual feedback
- **Loading States**: Spinners and disabled states during API calls
- **Result Display**: Clear success/error messages with detailed information

### Security Features
- HTTPS support (when configured)
- Password field masking
- Certificate validation
- CRL checking
- Certificate revocation verification

### User Experience
- File name display after selection
- Loading indicators during processing
- Clear error messages
- Success confirmations with details
- Form reset after successful upload
- Accessible color scheme

## Configuration

### Backend Configuration
The backend is configured in `src/main/resources/application.properties`:
- **Server Port**: 9190
- **Upload Directory**: Configured for certificate storage
- **File Size Limits**: Set for multipart uploads

### CORS Configuration
CORS is enabled in `WebConfig.java` to allow frontend-backend communication.

## Troubleshooting

### Common Issues

**1. Cannot connect to backend**
- Ensure Spring Boot application is running
- Check that port 9190 is not blocked by firewall
- Verify the application started without errors

**2. Certificate upload fails**
- Verify file is valid .pfx or .p12 format
- Check password is correct
- Ensure certificate is not revoked

**3. Document signing fails**
- Verify all file paths are correct and absolute
- Check that PDF document is not corrupted
- Ensure signature image exists and is accessible
- Verify certificate is valid and not expired

**4. File paths not working**
- Use absolute paths, not relative paths
- On Windows: Use format `C:/path/to/file` or `C:\\path\\to\\file`
- On Linux/Mac: Use format `/path/to/file`

## Browser Compatibility

Tested and working on:
- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

## Development

### Modifying the Frontend

**To change styling:**
Edit `src/main/resources/static/css/styles.css`

**To modify functionality:**
Edit `src/main/resources/static/js/app.js`

**To update the layout:**
Edit `src/main/resources/static/index.html`

### Adding New Features

1. Add HTML elements in `index.html`
2. Style them in `styles.css`
3. Add event handlers in `app.js`
4. Create corresponding backend endpoints in Spring Boot controllers

## Support

For issues or questions:
1. Check the backend logs for detailed error messages
2. Verify all configuration paths are correct
3. Ensure all required certificates and files are in place

## License

This project is part of the PKI Demo application for digital document signing.
