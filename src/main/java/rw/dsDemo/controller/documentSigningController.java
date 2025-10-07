/* By Gilbert Bizimana */
package rw.dsDemo.controller;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.freepascal.rtl.system;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import rw.dsDemo.dto.signingData;
import rw.dsDemo.service.signingManager;
import rw.dsDemo.util.*;

import static rw.dsDemo.util.certificateCNutils.getCommonNameFromPfx;


@Controller
public class documentSigningController {
    private static signingManager signManager;


    public documentSigningController() throws Exception {
        signManager = new signingManager();
        signManager.setPropertyPath("/Users/edwinnambaje/Desktop/namba/Music/SFH/SFH/Signing/SigningBackEnd/src/main/resources/");
        signManager.lib_init();
    }
    @RequestMapping(
            value = {"/sign"},
            method = {RequestMethod.POST}
    )
    @ResponseBody
    public Map<String, Object> Signing(HttpServletRequest request, @RequestBody String body) {
        HashMap<String, Object> responseVO = new HashMap<String, Object>();
        try {
            JSONObject signInfo = new JSONObject(body);
            signingData signingData = new signingData();
            byte[] certBuffer = null;
            try {
                File cert = new File((String) signInfo.get("pfxPath"));
                FileInputStream certStream = new FileInputStream(cert);
                int certByteLength = (int) cert.length();
                certBuffer = new byte[certByteLength];
                certStream.read(certBuffer, 0, certByteLength);
                certStream.close();
            } catch (Exception e) {
                e.printStackTrace();
                responseVO.put("ERROR", e);
                return responseVO;
            }
            signingData.setPfxFilePath((String) signInfo.get("pfxPath"));
           // signingData.setUserCertPath((String) signInfo.get("UserCertPath"));
            signingData.setRootCAPath((String) signInfo.get("rootCaCertPath"));
            signingData.setCaPath((String) signInfo.get("CaCertPath"));
            signingData.setCRLsPaths((String) signInfo.get("CRLsRepoPath"));
            signingData.setDocID((String) signInfo.get("docID"));
            signingData.setSignerID((String) signInfo.get("SignerID"));
            signingData.setDocFilePath((String) signInfo.get("docPath"));
            signingData.setSignImgPath((String) signInfo.get("imgPath"));
            signingData.setPfxData(certBuffer);
            signingData.setPassword((String) signInfo.get("pwd"));
            signingData.setSignerName(getCommonNameFromPfx(signingData.getPfxFilePath(), signingData.getPassword()));
            Path pdfPath = Paths.get(signingData.getDocFilePath());
            byte[] file = Files.readAllBytes(pdfPath);
            PDDocument pdDocument = PDDocument.load(file);
            int page = pdDocument.getNumberOfPages();
            String keyword = (String) signInfo.get("keyword");
            List<positionMakerUtil> subWords = findSubWords(pdDocument, page, keyword);
            if (subWords.size() > 0) {
                positionMakerUtil sequence = subWords.get(subWords.size() - 1);
             // Without Text
            //    signingData.setWidth(159);
            //     signingData.setHeight(50);
                // With Text
             signingData.setWidth(110);
                signingData.setHeight(100);
                signingData.setOffsetX((int) sequence.getX());
                signingData.setOffsetY((int) sequence.getY() - 70);
                signingData.setPage(page);
            } else {
                signingData.setWidth(159);
                signingData.setHeight(100);
                signingData.setOffsetX(419);
                signingData.setOffsetY(22);
                signingData.setPage(page);
            }
            signManager.setEmptyFieldSign(false);
            signingData.setSignerVisible(Boolean.parseBoolean(signInfo.get("isSigner_Text_Shown").toString()));
            signingData.setSignatureVisible(true);
            signManager.Sign(signingData);
            responseVO.put("result", "Signed");
        } catch (Exception var16) {
            responseVO.put("Response", "Not Signed!!!");
            var16.printStackTrace();
        }
        return responseVO;
    }
    private List<positionMakerUtil> findSubWords(PDDocument document, int page, final String searchTerm) throws IOException {
        final List<positionMakerUtil> hits = new ArrayList<>();
        PDFTextStripper stripper = new PDFTextStripper() {
            @Override
            protected void writeString(String text, List<TextPosition> textPositions) {
                positionMakerUtil word = new positionMakerUtil(textPositions);
                String string = word.toString();
                int fromIndex = 0;
                int index;
                while ((index = string.indexOf(searchTerm, fromIndex)) > -1) {
                    hits.add(word.subSequence(index, index + searchTerm.length()));
                    fromIndex = index + 1;
                }
            }
        };
        stripper.setSortByPosition(true);
        stripper.setStartPage(page);
        stripper.setEndPage(page);
        stripper.getText(document);
        return hits;
    }
}
