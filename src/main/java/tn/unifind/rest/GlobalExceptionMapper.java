package tn.unifind.rest;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;
import tn.unifind.dto.ApiError;
import tn.unifind.exception.DataAccessException;
import tn.unifind.exception.ResourceNotFoundException;
import tn.unifind.exception.SoapUnavailableException;
import tn.unifind.exception.ValidationException;
import tn.unifind.exception.XmlProcessingException;

 



@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        if (ex instanceof ValidationException) {
            ValidationException v = (ValidationException) ex;
            return build(400, "Requête invalide", v.getMessage(), v);
        }
        if (ex instanceof XmlProcessingException) return build(400, "XML/XPath invalide", ex.getMessage(), null);
        if (ex instanceof ResourceNotFoundException) return build(404, "Introuvable", ex.getMessage(), null);
        if (ex instanceof SoapUnavailableException) {
            LOG.log(Level.WARNING, "SOAP indisponible", ex);
            return build(503, "Service SOAP indisponible", ex.getMessage(), null);
        }
        if (ex instanceof WebApplicationException) {
            int status = ((WebApplicationException) ex).getResponse().getStatus();
            return build(status, reason(status), friendly(status), null);
        }
        if (isJsonProblem(ex)) return build(400, "Requête invalide", "Le corps JSON de la requête est invalide.", null);
        if (ex instanceof DataAccessException) {
            LOG.log(Level.SEVERE, "Erreur base de données", ex);
            return build(500, "Erreur serveur", "Erreur d'accès à la base de données. Vérifiez que MySQL est démarré.", null);
        }
        LOG.log(Level.SEVERE, "Erreur inattendue", ex);
        return build(500, "Erreur serveur", "Une erreur interne est survenue.", null);
    }

    private static Response build(int status, String error, String message, ValidationException v) {
        ApiError body = new ApiError(status, error, message, v == null ? null : v.getFieldErrors());
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(body).build();
    }

    private static boolean isJsonProblem(Throwable t) {
        for (Throwable c = t; c != null; c = c.getCause()) {
            String n = c.getClass().getName();
            if (n.startsWith("jakarta.json") || n.startsWith("org.eclipse.yasson") || n.startsWith("org.eclipse.parsson")) {
                return true;
            }
            if (c.getCause() == c) break;
        }
        return false;
    }

    private static String reason(int status) {
        switch (status) {
            case 404: return "Introuvable";
            case 405: return "Méthode non autorisée";
            case 415: return "Type de contenu non supporté";
            default: return "Erreur";
        }
    }

    private static String friendly(int status) {
        switch (status) {
            case 404: return "Ressource introuvable.";
            case 405: return "Méthode HTTP non autorisée pour cette ressource.";
            case 415: return "Le type de contenu doit être application/json.";
            default: return "La requête n'a pas pu être traitée.";
        }
    }
}
