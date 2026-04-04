package dk.sgc.callcenter.adapter.in.rest.admin;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/test-metric")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TestMetricResource {

    @Inject
    TestMetricService testMetricService;

    @POST
    @Path("/{value}")
    public Response setValue(@PathParam("value") int value, Map<String, String> labels) {
        if (value != 0 && value != 1) {
            return Response.status(400).entity("{\"error\":\"value must be 0 or 1\"}").build();
        }
        testMetricService.setValue(value, labels != null ? labels : Map.of());
        return Response.ok("{\"call_center_test_alarm\":" + value + "}").build();
    }
}
