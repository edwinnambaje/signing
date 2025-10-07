/*
 * Copyright KICA.,LTD.
 * All rights reserved.
 *
 * This software is the confidential and proprietary information
 * of KICA.,LTD. ("Confidential Information").
 */
/**
 * @file NamespaceConstants.java
 * @brief mybatis query xml 占쏙옙 namespace Constants
 */
/**
 * @namespace com.kica.ext.signgate.constant
 * @brief 占쏙옙占� 占쏙옙占쏙옙 package
 */
package rw.dsDemo.OcspCertValidation.constant;

/**
 * @brief namespace Constants
 * @details mybatis query xml 占쏙옙 namespace Constants
 * @author : SH.LEE
 * @date : 2014. 10. 7. 占쏙옙占쏙옙 3:38:07
 * @version : 1.0.0
 */
public interface NamespaceConstants {

	/// 占쏙옙占쏙옙 Query(User.xml) namespace
	String user = "com.kica.ext.signgate.cloud.service.user.UserService.";
   	
   	/// 占쏙옙占쏙옙占쏙옙 Query(Certificate.xml) namespace
   	String cert = "com.kica.ext.signgate.cloud.service.certificate.CertificateService.";
   	
    /// 占쏙옙占쏙옙 Query(Mail.xml) namespace
   	String mail = "com.kica.ext.signgate.cloud.service.mail.MailService.";
   	
   	String issue = "com.kica.ext.signgate.cloud.service.issue.IsueService.";
   	
   	String renew = "com.kica.ext.signgate.cloud.service.renew.RenewService.";
   	
   	String history = "com.kica.ext.signgate.cloud.service.history.HistoryService.";
   	
   	String client = "com.kica.ext.signgate.cloud.service.client.ClientService.";
   	
   	
}
