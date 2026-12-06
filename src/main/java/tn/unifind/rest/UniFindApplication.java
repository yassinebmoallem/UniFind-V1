package tn.unifind.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.Set;

 
@ApplicationPath("/api")
public class UniFindApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                ReportResource.class,
                SystemResource.class,
                XmlResource.class,
                GlobalExceptionMapper.class);
    }
}
