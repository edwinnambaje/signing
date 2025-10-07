/*
 * Copyright KICA.,LTD.
 * All rights reserved.
 *
 * This software is the confidential and proprietary information
 * of KICA.,LTD. ("Confidential Information").
 */
/**
 * @file IsueService.java
 * @brief 발급 서비스interface
 */
/**
 * @namespace com.kica.ext.signgate.front.service.issue
 * @brief 발급 패키지
 */
package rw.dsDemo.OcspCertValidation.constant;

import java.util.Map;

/**
 * @brief 발급 서비스interface
 * @details 사업자/개인 인증서의 발급 대상 조회, 약관동의, 발급완료 등의 발급절차가 정의된 메소드를 관리하는 서비스 interface
 * @author : JB.KIM
 * @date : 2014. 10. 22. 오후 6:41:23
 * @version : 1.0.0
 */
public interface IsueService {
    
    /**
     * @brief der,key base64 DB insert
     * @details
     * @author : YJ.CHA
     * @date : 2019. 10. 29.
     * @param
     * <pre>
     * </pre>
     * @return Map<String, Object> 인증서 정보
     */
    public int setDerKeyBase64(Map<String, Object> inMap);
    
    /**
     * @brief der,key base64 DB select
     * @details
     * @author : YJ.CHA
     * @date : 2019. 10. 29.
     * @param
     * <pre>
     * </pre>
     * @return Map<String, Object> 인증서 정보
     */
    public Map<String,Object> getDerKeyBase64(Map<String, Object> inMap);
    
    /**
     * @brief der,key connect CMP Util
     * @details
     * @author : YJ.CHA
     * @date : 2019. 10. 29.
     * @param
     * <pre>
     * </pre>
     * @return Map<String, Object> 
     */
    public Map<String,Object> chkCertValid(Map<String, String> inMap);

	public int updateKeyBase64(Map<String, Object> inMap);

	public int updateKeyBase64forPassword(Map<String, Object> inMap);

	public Map<String, Object> getDerKeyBase64ByDn(Map<String, Object> inMap);

}
