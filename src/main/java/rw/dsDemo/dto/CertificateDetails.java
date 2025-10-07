package rw.dsDemo.dto;

import org.springframework.stereotype.Service;

@Service
public class CertificateDetails {
    private String email;
    private String issueDate;
    private String expirationDate;
    private String CertPfxPath;
    private String CertDerPath;

    // Getters and setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    public String getCertPfxPath() {
        return CertPfxPath;
    }

    public void setCertPfxPath(String certPfxPath) {
        CertPfxPath = certPfxPath;
    }

    public String getCertDerPath() {
        return CertDerPath;
    }

    public void setCertDerPath(String certDerPath) {
        CertDerPath = certDerPath;
    }
}
