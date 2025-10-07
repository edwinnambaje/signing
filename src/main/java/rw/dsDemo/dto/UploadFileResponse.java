package rw.dsDemo.dto;


public class UploadFileResponse {
    private String email;
    private String IssueDate;
    private String ExpDate;
    private String CertPfxPath;




    public UploadFileResponse(String email, String issueDate, String expDate, String certPfxPath) {
        this.email = email;
        this.IssueDate = issueDate;
        this.ExpDate = expDate;
        this.CertPfxPath = certPfxPath;

         }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getIssueDate() {
        return IssueDate;
    }

    public void setIssueDate(String issueDate) {
        IssueDate = issueDate;
    }

    public String getExpDate() {
        return ExpDate;
    }

    public void setExpDate(String expDate) {
        ExpDate = expDate;
    }


    public String getCertPfxPath() {
        return CertPfxPath;
    }

    public void setCertPfxPath(String certPfxPath) {
        CertPfxPath = certPfxPath;
    }


}
