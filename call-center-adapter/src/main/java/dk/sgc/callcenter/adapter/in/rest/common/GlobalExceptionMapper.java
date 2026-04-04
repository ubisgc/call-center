package dk.sgc.callcenter.adapter.in.rest.common;

import dk.sgc.callcenter.application.exception.AlreadyAcknowledgedException;
import dk.sgc.callcenter.application.exception.IncidentNotFoundException;
import dk.sgc.callcenter.application.exception.TeamNotFoundException;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger log = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof WebApplicationException e) {
            return e.getResponse();
        }
        if (exception instanceof TeamNotFoundException e) {
            return notFound("TEAM_NOT_FOUND", e.getMessage());
        }
        if (exception instanceof IncidentNotFoundException e) {
            return notFound("INCIDENT_NOT_FOUND", e.getMessage());
        }
        if (exception instanceof AlreadyAcknowledgedException e) {
            return conflict("ALREADY_ACKNOWLEDGED", e.getMessage());
        }
        if (exception instanceof ValidationException e) {
            return badRequest("VALIDATION_ERROR", e.getMessage());
        }
        if (exception instanceof IllegalStateException e) {
            return badRequest("ILLEGAL_STATE", e.getMessage());
        }
        if (exception instanceof IllegalArgumentException e) {
            return badRequest("ILLEGAL_ARGUMENT", e.getMessage());
        }

        log.log(Level.SEVERE, "Unhandled exception: " + exception.getMessage(), exception);
        return internalServerError("INTERNAL_ERROR", "An unexpected error occurred");
    }

    private Response notFound(String code, String message) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(code, message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private Response conflict(String code, String message) {
        return Response.status(Response.Status.CONFLICT)
                .entity(new ErrorResponse(code, message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private Response badRequest(String code, String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse(code, message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private Response internalServerError(String code, String message) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse(code, message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
