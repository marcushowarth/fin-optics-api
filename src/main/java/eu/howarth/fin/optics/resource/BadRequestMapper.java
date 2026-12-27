package eu.howarth.fin.optics.resource;

import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.time.format.DateTimeParseException;
import java.util.Map;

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

    private static Response badRequest(String message) {
        return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", message)).build();
    }
}
