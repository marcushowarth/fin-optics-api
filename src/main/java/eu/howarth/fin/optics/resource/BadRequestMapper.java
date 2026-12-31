package eu.howarth.fin.optics.resource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.stream.Collectors;

/** A request the model cannot use (a bad date, a sale loop, a missing target) is a 400 that says why. */
public class BadRequestMapper {

    @ServerExceptionMapper
    public Response badValue(IllegalArgumentException e) {
        return badRequest(e.getMessage());
    }

    @ServerExceptionMapper
    public Response badDate(DateTimeParseException e) {
        return badRequest(e.getMessage());
    }

    /** Bean Validation failures (a missing or blank field) keep the same {"error": ...} shape, naming each field. */
    @ServerExceptionMapper
    public Response invalidRequest(ConstraintViolationException e) {
        return badRequest(e.getConstraintViolations().stream()
                .map(v -> fieldName(v) + " " + v.getMessage())
                .sorted()
                .collect(Collectors.joining("; ")));
    }

    private static String fieldName(ConstraintViolation<?> violation) {
        String name = "request body";
        for (Path.Node node : violation.getPropertyPath()) {
            name = node.getName();
        }
        // The body parameter has no name without -parameters (arg0); say what it is instead.
        return name.matches("arg\\d+") ? "request body" : name;
    }

    private static Response badRequest(String message) {
        return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", message)).build();
    }
}
