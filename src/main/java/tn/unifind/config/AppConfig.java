package tn.unifind.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

 




public final class AppConfig {

    private static final Properties FILE_PROPS = load();

    private AppConfig() { }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("unifind.properties")) {
            if (in != null) {
                p.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
             
        }
        return p;
    }

    private static String get(String envName, String propKey, String defaultValue) {
        String v = System.getenv(envName);
        if (v == null || v.isBlank()) v = System.getProperty(propKey);
        if (v == null || v.isBlank()) v = FILE_PROPS.getProperty(propKey);
        return (v == null) ? defaultValue : v.trim();
    }

    public static String dbUrl() {
        return get("UNIFIND_DB_URL", "db.url",
                "jdbc:mariadb://localhost:3306/unifind_db");
    }

    public static String dbUser() { return get("UNIFIND_DB_USER", "db.user", "root"); }

    public static String dbPassword() { return get("UNIFIND_DB_PASSWORD", "db.password", ""); }

    public static String soapPublishUrl() {
        return get("UNIFIND_SOAP_PUBLISH_URL", "soap.publish.url", "http://localhost:8081/ws/matching");
    }

    public static String soapWsdlUrl() {
        return get("UNIFIND_SOAP_WSDL_URL", "soap.wsdl.url", "http://localhost:8081/ws/matching?wsdl");
    }
}
