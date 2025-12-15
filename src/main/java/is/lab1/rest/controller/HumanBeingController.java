package is.lab1.rest.controller;

import is.lab1.model.service.HumanBeingService;
import is.lab1.rest.dto.HumanBeingRequest;
import is.lab1.rest.dto.HumanBeingResponse;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/human-beings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HumanBeingController {
    
    @Inject
    private HumanBeingService humanBeingService;
    
    @GET
    public Response getAll(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        
        try {
            List<HumanBeingResponse> response = humanBeingService.findAllPaginated(page, size);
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
            HumanBeingResponse response = humanBeingService.findById(id);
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
    public Response create(@Valid HumanBeingRequest request) {
        try {
            // Проверка координат
            if (request.getCoordinates() == null) {
                throw new BadRequestException("Coordinates cannot be null");
            }
            
            if (request.getCoordinates().getX() <= -876) {
                throw new BadRequestException("Coordinate x must be greater than -876");
            }
            
            if (request.getCoordinates().getY() == null) {
                throw new BadRequestException("Coordinate y cannot be null");
            }
            
            if (request.getCoordinates().getY() > 216) {
                throw new BadRequestException("Coordinate y cannot be greater than 216");
            }
            
            HumanBeingResponse response = humanBeingService.create(request);
            HumanBeingWebSocket.broadcastUpdate();
            return Response.status(Response.Status.CREATED)
                    .entity(response)
                    .build();
        } catch (jakarta.ws.rs.BadRequestException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 400}";
            return Response.status(400)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(
         @PathParam("id") Long id,
         JsonObject request) {
     
     try {
         // Проверка координат при обновлении
         if (request.containsKey("coordinates")) {
             JsonObject coordinates = request.getJsonObject("coordinates");
             
             if (coordinates != null) {
                 if (coordinates.containsKey("x")) {
                     double x = coordinates.getJsonNumber("x").doubleValue();
                     if (x <= -876) {
                         throw new BadRequestException("Coordinate x must be greater than -876");
                     }
                 }
                 
                 if (coordinates.containsKey("y")) {
                     if (coordinates.isNull("y")) {
                         throw new BadRequestException("Coordinate y cannot be null");
                     }
                     int y = coordinates.getInt("y");
                     if (y > 216) {
                         throw new BadRequestException("Coordinate y cannot be greater than 216");
                     }
                 }
             }
         }
         
         HumanBeingResponse response = humanBeingService.update(id, request);
         HumanBeingWebSocket.broadcastUpdate();
         return Response.ok(response).build();
     } catch (jakarta.ws.rs.NotFoundException e) {
         String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
         return Response.status(404)
                 .entity(jsonError)
                 .type(MediaType.APPLICATION_JSON)
                 .build();
     } catch (jakarta.ws.rs.BadRequestException e) {
         String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 400}";
         return Response.status(400)
                 .entity(jsonError)
                 .type(MediaType.APPLICATION_JSON)
                 .build();
    } catch (Exception e) {
         String jsonError = "{\"error\": \"Invalid request: " + e.getMessage() + "\", \"status\": 400}";
         return Response.status(400)
                 .entity(jsonError)
                 .type(MediaType.APPLICATION_JSON)
                 .build();
     }
    }
    
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        try {
            humanBeingService.delete(id);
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
    
    @DELETE
    @Path("/by-impact-speed/{speed}")
    public Response deleteByImpactSpeed(@PathParam("speed") float speed) {
        try {
            HumanBeingResponse deleted = humanBeingService.deleteOneByImpactSpeed(speed);
            HumanBeingWebSocket.broadcastUpdate();
            return Response.ok(deleted).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @GET
    @Path("/max-coordinates")
    public Response getWithMaxCoordinates() {
        try {
            HumanBeingResponse human = humanBeingService.findWithMaxCoordinates();
            return Response.ok(human).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @GET
    @Path("/count-by-impact-speed/{speed}")
    public Response countByImpactSpeed(@PathParam("speed") float speed) {
        try {
            long count = humanBeingService.countByImpactSpeed(speed);
            String jsonResponse = "{\"count\": " + count + "}";
            return Response.ok(jsonResponse).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @DELETE
    @Path("/heroes-without-toothpicks")
    public Response deleteHeroesWithoutToothpicks() {
        try {
            int deletedCount = humanBeingService.deleteHeroesWithoutToothpicks();
            HumanBeingWebSocket.broadcastUpdate();
            String jsonResponse = "{\"deletedCount\": " + deletedCount + "}";
            return Response.ok(jsonResponse).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            String jsonError = "{\"error\": \"" + e.getMessage() + "\", \"status\": 404}";
            return Response.status(404)
                    .entity(jsonError)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
    
    @POST
    @Path("/assign-red-lada-kalina")
    public Response assignRedLadaKalinaToHeroesWithoutCar() {
        try {
            int updatedCount = humanBeingService.assignRedLadaKalinaToHeroesWithoutCar();
            HumanBeingWebSocket.broadcastUpdate();
            String jsonResponse = "{\"updatedCount\": " + updatedCount + "}";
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