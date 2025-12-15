package is.lab1.rest.controller;

import is.lab1.model.service.CarService;
import is.lab1.rest.dto.CarRequest;
import is.lab1.rest.dto.CarResponse;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/cars")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CarController {
    
    @Inject
    private CarService carService;
    
@GET
public Response getAll(
        @QueryParam("page") @DefaultValue("0") int page,
        @QueryParam("size") @DefaultValue("10") int size) {
    
    try {
        List<CarResponse> response = carService.findAllPaginated(page, size);
        return Response.ok(response).build();
    } catch (jakarta.ws.rs.NotFoundException e) {
        String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
        return Response.status(404)
                .entity(jsonError)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
    
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        try {
            CarResponse response = carService.findById(id);
            return Response.ok(response).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @POST
    public Response create(@Valid CarRequest request) {
        try {
            CarResponse response = carService.create(request);
            HumanBeingWebSocket.broadcastUpdate();
            return Response.status(Response.Status.CREATED)
                    .entity(response)
                    .build();
        } catch (Exception e) {
            String jsonError = "{\"error\": \"Failed to create car: " + e.getMessage() + "\", \"status\": 400}";
            return Response.status(400)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @PUT
    @Path("/{id}")
    public Response update(
            @PathParam("id") Long id,
            JsonObject request) {
        
        try {
            CarResponse response = carService.update(id, request);
            HumanBeingWebSocket.broadcastUpdate();
            return Response.ok(response).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        try {
            carService.delete(id);
            HumanBeingWebSocket.broadcastUpdate();
            return Response.noContent().build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @GET
    @Path("/red-lada-kalina")
    public Response getRedLadaKalina() {
        try {
            List<CarResponse> response = carService.findRedLadaKalina();
            return Response.ok(response).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @GET
    @Path("/color/{color}")
    public Response getByColor(@PathParam("color") String color) {
        try {
            List<CarResponse> response = carService.findByColor(color);
            return Response.ok(response).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @GET
    @Path("/name/{name}")
    public Response getByName(@PathParam("name") String name) {
        try {
            List<CarResponse> response = carService.findByName(name);
            return Response.ok(response).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @GET
    @Path("/cool/{cool}")
    public Response getByCoolStatus(@PathParam("cool") Boolean cool) {
        try {
            List<CarResponse> response = carService.findByCoolStatus(cool);
            return Response.ok(response).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @GET
    @Path("/{id}/owner-count")
    public Response getOwnerCount(@PathParam("id") Long id) {
        try {
            long count = carService.getHumanCountWithCar(id);
            String jsonResponse = "{\"ownerCount\": " + count + "}";
            return Response.ok(jsonResponse).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
}