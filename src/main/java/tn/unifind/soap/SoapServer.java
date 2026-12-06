package tn.unifind.soap;

import jakarta.xml.ws.Endpoint;
import tn.unifind.config.AppConfig;

 



public class SoapServer {

    public static void main(String[] args) throws InterruptedException {
        String url = args.length > 0 ? args[0] : AppConfig.soapPublishUrl();
        Endpoint endpoint = Endpoint.publish(url, new MatchingServiceImpl());

        System.out.println("=== UniFind MatchingService (SOAP) ===");
        System.out.println("Service publié : " + url);
        System.out.println("WSDL           : " + url + "?wsdl");
        System.out.println("Ctrl+C pour arrêter.");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (endpoint.isPublished()) endpoint.stop();
        }));
        Thread.currentThread().join();
    }
}
