package course.mdm;

import javax.ws.rs.*;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import java.util.*;

@Path("/products")
@Produces("application/json")
public class Api {
    public static class Errors implements ExceptionMapper<Problem> {
        @Override public Response toResponse(Problem problem) {
            return Response.status(problem.status)
                    .entity(Map.of("field", problem.field, "message", problem.getMessage())).build();
        }
    }

    @POST @Consumes("application/json")
    public Card save(Card input) {
        return App.platform.save(input);
    }

    @GET @Path("/{code}")
    public Card get(@PathParam("code") String code) throws Exception {
        return App.platform.get(code);
    }

    @POST @Path("/import") @Consumes("application/xml")
    public Map<String,Object> load(byte[] body) throws Exception {
        return App.platform.load(body);
    }

    @GET @Path("/jobs/{id}")
    public Map<String,Object> status(@PathParam("id") long id) {
        return App.platform.status(id);
    }

    @GET @Path("/search")
    public List<Card> find(@QueryParam("q") String query) throws Exception {
        return App.platform.search(query);
    }

    @POST @Path("/sync")
    public Map<String,Integer> sync() throws Exception {
        return Map.of("processed", App.platform.sync());
    }
}
