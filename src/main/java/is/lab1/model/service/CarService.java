package is.lab1.model.service;

import is.lab1.model.dao.CarDAO;
import is.lab1.model.dao.HumanBeingDAO;
import is.lab1.model.entity.Car;
import is.lab1.rest.dto.CarRequest;
import is.lab1.rest.dto.CarResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@Transactional
public class CarService {
    
    @Inject
    private CarDAO carDAO;
    
    @Inject
    private HumanBeingDAO humanBeingDAO;
    
    public CarResponse create(CarRequest request) {
        Car car = new Car();
        car.setCool(request.getCool());
        car.setColor(request.getColor());
        car.setName(request.getName());
        
        Car saved = carDAO.save(car);
        return toResponse(saved);
    }
    
    public CarResponse findById(Long id) {
        return carDAO.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Car not found with id: " + id));
    }
    
    public List<CarResponse> findAll() {
        return carDAO.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<CarResponse> findAllPaginated(int page, int size) {
        return carDAO.findAllPaginated(page, size).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public CarResponse update(Long id, JsonObject jsonRequest) {
        Car car = carDAO.findById(id)
            .orElseThrow(() -> new NotFoundException("Car not found with id: " + id));
    
        try {
            if (jsonRequest.containsKey("cool")) {
                if (jsonRequest.isNull("cool")) {
                    car.setCool(null);
                } else {
                    boolean cool = jsonRequest.getBoolean("cool");
                    car.setCool(cool);
                }
            }
        
            if (jsonRequest.containsKey("color")) {
                String color = jsonRequest.getString("color");
                car.setColor(color);
            }
        
            if (jsonRequest.containsKey("name")) {
                String name = jsonRequest.getString("name");
                if (name == null || name.trim().isEmpty()) {
                    throw new BadRequestException("Name cannot be empty");
                }
                car.setName(name);
            }
        
            Car updated = carDAO.update(car);
            return toResponse(updated);
        
        } catch (Exception e) {
            throw new BadRequestException("Failed to update Car: " + e.getMessage());
        }
    }
    
    public void delete(Long id) {
        Car car = carDAO.findById(id)
                .orElseThrow(() -> new NotFoundException("Car not found with id: " + id));
        
        carDAO.delete(id);
    }
    
    public CarResponse findOrCreateRedLadaKalina() {
        return carDAO.findOrCreateRedLadaKalina()
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Cannot create red Lada Kalina"));
    }
    
    public List<CarResponse> findRedLadaKalina() {
        return carDAO.findRedLadaKalina().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<CarResponse> findByColor(String color) {
        return carDAO.findByColor(color).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<CarResponse> findByName(String name) {
        return carDAO.findByName(name).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public long getHumanCountWithCar(Long carId) {
        return humanBeingDAO.countByCarId(carId);
    }
    
    public List<CarResponse> findByCoolStatus(Boolean cool) {
        return carDAO.findByCoolStatus(cool).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    private CarResponse toResponse(Car car) {
        CarResponse response = new CarResponse();
        response.setId(car.getId());
        response.setCool(car.getCool());
        response.setColor(car.getColor());
        response.setName(car.getName());
        return response;
    }
}