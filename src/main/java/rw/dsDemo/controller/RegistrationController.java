package rw.dsDemo.controller;


import com.sg.openews.api.SGAPI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import rw.dsDemo.CrlCertValidation.CRLAndCertificateValidator;
import rw.dsDemo.Exception.FileStorageException;
import rw.dsDemo.dto.CertificateDetails;
import rw.dsDemo.dto.UploadFileResponse;
import rw.dsDemo.service.PFXCertificateDetailsExtractor;
import rw.dsDemo.service.PfxUploadingService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

@RestController

public class RegistrationController {
    @Autowired
    PfxUploadingService fileStorageService;
    @Autowired
    PFXCertificateDetailsExtractor certificateDetailsExtractor;

    private static final Logger logger = LoggerFactory.getLogger(RegistrationController.class);
    private static final String CRL_FOLDER_PATH = "C:\\Users\\Administrator\\Desktop\\Demo20032025\\Resources\\CRLFiles";
    private static final String ROOT_CA_PATH = "C:\\Users\\Administrator\\Desktop\\Demo20032025\\Resources\\rootcaCert\\ROOTCA.der";
    private static final String UploadDirPath="C:\\Users\\Administrator\\Desktop\\Demo20032025\\Resources\\UploadedCerts";


    @PostMapping("/uploadFile")
    public UploadFileResponse uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("password") String password,@RequestParam("UserId") String IDorTIN) throws Exception {
        //String userid = "0001";
        String userid = fileStorageService.getSerialNumberFromPfx(file,password);
        String newFileName = userid + ".pfx";
        String certPfxPath = UploadDirPath + "/" + newFileName;

        SGAPI.init();

        String[] allowedFileTypes = {"application/x-pkcs12", "application/pkcs12"};
        String fileType = file.getContentType();

        logger.info("Received file upload request. File name: {}", file.getOriginalFilename());

        // Validate file type
        if (fileType == null || !Arrays.asList(allowedFileTypes).contains(fileType)) {
            logger.error("Invalid file type for file: {}. Expected .pfx or .p12 files.", file.getOriginalFilename());
            throw new FileStorageException("Invalid file type. Only .pfx or .p12 files are allowed.");
        }

        boolean isValidCertificate = CRLAndCertificateValidator.ValidateCertificate(file, password, CRL_FOLDER_PATH, ROOT_CA_PATH);
        if (!isValidCertificate) {
            throw new FileStorageException("Your Certificate is revoked. Please contact your administrator for further details.");
        }

        Path fileStorageLocation = Paths.get(UploadDirPath).toAbsolutePath().normalize();
        if (!Files.exists(fileStorageLocation)) {
            Files.createDirectories(fileStorageLocation);
        }
        fileStorageService.storeFileWithNewName(file, UploadDirPath, newFileName,password,IDorTIN);
        CertificateDetails details = certificateDetailsExtractor.extractCertificateDetails(file, password);
        logger.info("Extracted certificate details for file: {}. Email: {}, Issue Date: {}, Expiration Date: {}",
                file.getOriginalFilename(), details.getEmail(), details.getIssueDate(), details.getExpirationDate());

        return new UploadFileResponse(details.getEmail(), details.getIssueDate(), details.getExpirationDate(), certPfxPath);
    }

}
