/* By Gilbert Bizimana */
package rw.dsDemo.util;

import java.io.FileInputStream;
import java.net.URLDecoder;
import java.util.Properties;

public class TSAUtil {
    public static String TIMESTAMP_URL;
    public static String TIMESTAMP_USERNAME;
    public static String TIMESTAMP_PASSWORD;
    public static String SIGNING_TIMESTAMP_URL;
    public static String SIGNING_TIMESTAMP_USERNAME;
    public static String SIGNING_TIMESTAMP_PASSWORD;
    public static String WORK_DOCUMENT_PATH;


    public static void loadProperty(String path) throws Exception {
        try {
            String appConfigPath = path + "eds.properties";
            System.out.println(appConfigPath);
            Properties prop = new Properties();
            prop.load(new FileInputStream(appConfigPath));
            System.out.println("Read properties as a file.");
            TIMESTAMP_URL = prop.getProperty("TSA_URL");
            TIMESTAMP_USERNAME = prop.getProperty("TSA_USERNAME");
            TIMESTAMP_PASSWORD = prop.getProperty("TSA_PASSWORD");
            SIGNING_TIMESTAMP_URL = prop.getProperty("SIGN_TSA_URL");
            SIGNING_TIMESTAMP_USERNAME = prop.getProperty("SIGN_TSA_USERNAME");
            SIGNING_TIMESTAMP_PASSWORD = prop.getProperty("SIGN_TSA_PASSWORD");
            WORK_DOCUMENT_PATH = prop.getProperty("DOC_DIR");
        } catch (Exception var3) {
            Exception e = var3;
            e.printStackTrace();
            System.out.println("Read properties as system environment variables.");
            TIMESTAMP_URL = System.getenv("TSA_URL");
            TIMESTAMP_USERNAME = System.getenv("TSA_USERNAME");
            TIMESTAMP_PASSWORD = System.getenv("TSA_PASSWORD");
            SIGNING_TIMESTAMP_URL = System.getenv("SIGN_TSA_URL");
            SIGNING_TIMESTAMP_USERNAME = System.getenv("SIGN_TSA_USERNAME");
            SIGNING_TIMESTAMP_PASSWORD = System.getenv("SIGN_TSA_PASSWORD");
            WORK_DOCUMENT_PATH = System.getenv("DOC_DIR");
        }

        if (TIMESTAMP_URL != null && !TIMESTAMP_URL.equals("")) {
            if (TIMESTAMP_USERNAME != null && !TIMESTAMP_USERNAME.equals("")) {
                if (TIMESTAMP_PASSWORD != null && !TIMESTAMP_PASSWORD.equals("")) {
                    if (WORK_DOCUMENT_PATH == null || WORK_DOCUMENT_PATH.equals("")) {
                        throw new RuntimeException("Error: Valid temporary path is required.");
                    }
                } else {
                    throw new RuntimeException("Error: Valid TSA password is required..");
                }
            } else {
                throw new RuntimeException("Error: Valid TSA username is required. .");
            }
        } else {
            throw new RuntimeException("Error: Valid TSA URL is required.");
        }

    }
    public static void loadProperty() {
        try {
            String rootPath = "";

            try {
                rootPath = Thread.currentThread().getContextClassLoader().getResource("/").getPath();
            } catch (Exception var3) {
                ClassLoader loader = TSAUtil.class.getClassLoader();
                rootPath = loader.getResource("").toString().replace("file:/", "");
            }

            String appConfigPath = URLDecoder.decode(rootPath + "eds.properties", "UTF-8");
            System.out.println(appConfigPath);
            Properties prop = new Properties();
            prop.load(new FileInputStream(appConfigPath));
            System.out.println("Read properties as a file.");
            TIMESTAMP_URL = prop.getProperty("TSA_URL");
            TIMESTAMP_USERNAME = prop.getProperty("TSA_USERNAME");
            TIMESTAMP_PASSWORD = prop.getProperty("TSA_PASSWORD");
            SIGNING_TIMESTAMP_URL = prop.getProperty("SIGN_TSA_URL");
            SIGNING_TIMESTAMP_USERNAME = prop.getProperty("SIGN_TSA_USERNAME");
            SIGNING_TIMESTAMP_PASSWORD = prop.getProperty("SIGN_TSA_PASSWORD");
            WORK_DOCUMENT_PATH = prop.getProperty("DOC_DIR");
        } catch (Exception var4) {
            Exception e = var4;
            e.printStackTrace();
            System.out.println("Read properties as system environment variables.");
            TIMESTAMP_URL = System.getenv("TSA_URL");
            TIMESTAMP_USERNAME = System.getenv("TSA_USERNAME");
            TIMESTAMP_PASSWORD = System.getenv("TSA_PASSWORD");
            SIGNING_TIMESTAMP_URL = System.getenv("SIGN_TSA_URL");
            SIGNING_TIMESTAMP_USERNAME = System.getenv("SIGN_TSA_USERNAME");
            SIGNING_TIMESTAMP_PASSWORD = System.getenv("SIGN_TSA_PASSWORD");
            WORK_DOCUMENT_PATH = System.getenv("DOC_DIR");
        }

        if (TIMESTAMP_URL != null && !TIMESTAMP_URL.equals("")) {
            if (TIMESTAMP_USERNAME != null && !TIMESTAMP_USERNAME.equals("")) {
                if (TIMESTAMP_PASSWORD != null && !TIMESTAMP_PASSWORD.equals("")) {
                    if (WORK_DOCUMENT_PATH == null || WORK_DOCUMENT_PATH.equals("")) {
                        throw new RuntimeException("Error: Valid temporary path is required.");
                    }
                } else {
                    throw new RuntimeException("Error: Valid TSA password is required..");
                }
            } else {
                throw new RuntimeException("Error: Valid TSA username is required. .");
            }
        } else {
            throw new RuntimeException("Error: Valid TSA URL is required.");
        }

    }





}
