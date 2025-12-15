package is.lab1.model.service;

import is.lab1.model.dao.CarDAO;
import is.lab1.model.dao.HumanBeingDAO;
import is.lab1.model.entity.Car;
import is.lab1.model.entity.Coordinates;
import is.lab1.model.entity.HumanBeing;
import is.lab1.model.entity.Mood;
import is.lab1.model.entity.WeaponType;
import is.lab1.rest.dto.HumanBeingRequest;
import is.lab1.rest.dto.HumanBeingResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.BadRequestException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@Transactional
public class HumanBeingService {
    
    @Inject
    private HumanBeingDAO humanBeingDAO;
    
    @Inject
    private CarDAO carDAO;
    
    public HumanBeingResponse create(HumanBeingRequest request) {
        try {
            HumanBeing humanBeing = new HumanBeing();
            
            humanBeing.setName(request.getName());
            
            Coordinates coordinates = new Coordinates();
            coordinates.setX(request.getCoordinates().getX());
            coordinates.setY(request.getCoordinates().getY());
            humanBeing.setCoordinates(coordinates);
            
            humanBeing.setRealHero(request.isRealHero());
            humanBeing.setHasToothpick(request.getHasToothpick());
            
            if (request.getCarColor() != null && request.getCarName() != null) {
                Car car = new Car();
                car.setCool(request.getCarCool());
                car.setColor(request.getCarColor());
                car.setName(request.getCarName());
                humanBeing.setCar(car);
            }
            
            humanBeing.setMood(request.getMood());
            humanBeing.setImpactSpeed(request.getImpactSpeed());
            humanBeing.setSoundtrackName(request.getSoundtrackName());
            humanBeing.setWeaponType(request.getWeaponType());
            humanBeing.setCreationDate(new Date());
            
            HumanBeing saved = humanBeingDAO.save(humanBeing);
            return toResponse(saved);
        } catch (Exception e) {
            throw new BadRequestException("Failed to create HumanBeing: " + e.getMessage());
        }
    }
    
    public HumanBeingResponse findById(Long id) {
        return humanBeingDAO.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("HumanBeing not found with id: " + id));
    }
    
    public List<HumanBeingResponse> findAll() {
        List<HumanBeing> humans = humanBeingDAO.findAll();
        if (humans.isEmpty()) {
            throw new NotFoundException("No HumanBeings found");
        }
        return humans.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<HumanBeingResponse> findAllPaginated(int page, int size) {
        List<HumanBeing> humans = humanBeingDAO.findAllPaginated(page, size);
        if (humans.isEmpty() && page > 0) {
            throw new NotFoundException("Page " + page + " not found");
        }
        return humans.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public HumanBeingResponse update(Long id, JsonObject jsonRequest) {
        HumanBeing humanBeing = humanBeingDAO.findById(id)
                .orElseThrow(() -> new NotFoundException("HumanBeing not found with id: " + id));
        
        try {
            if (jsonRequest.containsKey("name")) {
                String name = jsonRequest.getString("name");
                if (name == null || name.trim().isEmpty()) {
                    throw new BadRequestException("Name cannot be empty");
                }
                humanBeing.setName(name);
            }
            
            if (jsonRequest.containsKey("coordinates")) {
                JsonObject coords = jsonRequest.getJsonObject("coordinates");
                Coordinates coordinates = new Coordinates();
                coordinates.setX(coords.getJsonNumber("x").doubleValue());
                coordinates.setY(coords.getInt("y"));
                humanBeing.setCoordinates(coordinates);
            }
            
            if (jsonRequest.containsKey("realHero")) {
                boolean realHero = jsonRequest.getBoolean("realHero");
                humanBeing.setRealHero(realHero);
            }
            
            if (jsonRequest.containsKey("hasToothpick")) {
                if (jsonRequest.isNull("hasToothpick")) {
                    humanBeing.setHasToothpick(null);
                } else {
                    boolean hasToothpick = jsonRequest.getBoolean("hasToothpick");
                    humanBeing.setHasToothpick(hasToothpick);
                }
            }
            
            if (jsonRequest.containsKey("impactSpeed")) {
                float impactSpeed = (float) jsonRequest.getJsonNumber("impactSpeed").doubleValue();
                humanBeing.setImpactSpeed(impactSpeed);
            }
            
            if (jsonRequest.containsKey("carId")) {
                if (jsonRequest.isNull("carId")) {
                    humanBeing.setCar(null);
                } else {
                    Long carId = jsonRequest.getJsonNumber("carId").longValue();
                    Car car = carDAO.findById(carId)
                            .orElseThrow(() -> new NotFoundException("Car not found with id: " + carId));
                    humanBeing.setCar(car);
                }
            }
            
            if (jsonRequest.containsKey("mood")) {
                if (jsonRequest.isNull("mood")) {
                    humanBeing.setMood(null);
                } else {
                    String moodStr = jsonRequest.getString("mood");
                    Mood mood = Mood.valueOf(moodStr);
                    humanBeing.setMood(mood);
                }
            }
            
            if (jsonRequest.containsKey("soundtrackName")) {
                String soundtrackName = jsonRequest.getString("soundtrackName");
                humanBeing.setSoundtrackName(soundtrackName);
            }
            
            if (jsonRequest.containsKey("weaponType")) {
                String weaponTypeStr = jsonRequest.getString("weaponType");
                WeaponType weaponType = WeaponType.valueOf(weaponTypeStr);
                humanBeing.setWeaponType(weaponType);
            }
            
            HumanBeing updated = humanBeingDAO.update(humanBeing);
            return toResponse(updated);
            
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid enum value: " + e.getMessage());
        } catch (Exception e) {
            throw new BadRequestException("Failed to update HumanBeing: " + e.getMessage());
        }
    }
    
    public void delete(Long id) {
        HumanBeing human = humanBeingDAO.findById(id)
                .orElseThrow(() -> new NotFoundException("HumanBeing not found with id: " + id));
        humanBeingDAO.delete(id);
    }
    
    public HumanBeingResponse findWithMaxCoordinates() {
        return humanBeingDAO.findWithMaxCoordinates()
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("No HumanBeings found"));
    }
    
    public long countByImpactSpeed(float speed) {
        long count = humanBeingDAO.countByImpactSpeed(speed);
        if (count == 0) {
            throw new NotFoundException("No HumanBeings found with impactSpeed: " + speed);
        }
        return count;
    }
    
    public int deleteHeroesWithoutToothpicks() {
        int deletedCount = humanBeingDAO.deleteHeroesWithoutToothpicks();
        if (deletedCount == 0) {
            throw new NotFoundException("No heroes without toothpicks found");
        }
        return deletedCount;
    }
    
    public HumanBeingResponse deleteOneByImpactSpeed(float speed) {
        return humanBeingDAO.deleteOneByImpactSpeed(speed)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("No HumanBeing found with impactSpeed: " + speed));
    }
    
    public int assignRedLadaKalinaToHeroesWithoutCar() {
        List<HumanBeing> heroesWithoutCar = humanBeingDAO.findHeroesWithoutCar();
        if (heroesWithoutCar.isEmpty()) {
            throw new NotFoundException("No heroes without car found");
        }
        
        int updatedCount = 0;
        for (HumanBeing human : heroesWithoutCar) {
            Car redLada = new Car();
            redLada.setCool(true);
            redLada.setColor("Red");
            redLada.setName("Lada Kalina");
            human.setCar(redLada);
            humanBeingDAO.update(human);
            updatedCount++;
        }
        
        return updatedCount;
    }
    
    private HumanBeingResponse toResponse(HumanBeing humanBeing) {
        HumanBeingResponse response = new HumanBeingResponse();
        
        response.setId(humanBeing.getId());
        response.setName(humanBeing.getName());
        response.setCoordinates(humanBeing.getCoordinates());
        response.setCreationDate(humanBeing.getCreationDate());
        response.setRealHero(humanBeing.isRealHero());
        response.setHasToothpick(humanBeing.getHasToothpick());
        
        if (humanBeing.getCar() != null) {
            response.setCarCool(humanBeing.getCar().getCool());
            response.setCarColor(humanBeing.getCar().getColor());
            response.setCarName(humanBeing.getCar().getName());
        }
        
        response.setMood(humanBeing.getMood());
        response.setImpactSpeed(humanBeing.getImpactSpeed());
        response.setSoundtrackName(humanBeing.getSoundtrackName());
        response.setWeaponType(humanBeing.getWeaponType());
        
        return response;
    }
}