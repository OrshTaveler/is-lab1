package is.lab1.model.dao;

import is.lab1.model.entity.Car;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class CarDAO {
    
    @PersistenceContext
    private EntityManager em;
    
    public Car save(Car car) {
        em.persist(car);
        return car;
    }
    
    public Optional<Car> findById(Long id) {
        return Optional.ofNullable(em.find(Car.class, id));
    }
    
    public List<Car> findAll() {
        return em.createQuery("SELECT c FROM Car c", Car.class)
                .getResultList();
    }
    
    public List<Car> findAllPaginated(int page, int size) {
        return em.createQuery("SELECT c FROM Car c", Car.class)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }
    
    public Car update(Car car) {
        return em.merge(car);
    }
    
    public void delete(Long id) {
        findById(id).ifPresent(em::remove);
    }
    
    public List<Car> findRedLadaKalina() {
        return em.createQuery(
            "SELECT c FROM Car c WHERE c.color = 'Red' AND c.name = 'Lada Kalina'", 
            Car.class)
            .getResultList();
    }
    
    public Optional<Car> findOrCreateRedLadaKalina() {
        List<Car> redLadas = findRedLadaKalina();
        if (!redLadas.isEmpty()) {
            return Optional.of(redLadas.get(0));
        }
        
        Car redLada = new Car();
        redLada.setCool(true);
        redLada.setColor("Red");
        redLada.setName("Lada Kalina");
        return Optional.of(save(redLada));
    }
    
    public List<Car> findByColor(String color) {
        return em.createQuery(
            "SELECT c FROM Car c WHERE c.color = :color", 
            Car.class)
            .setParameter("color", color)
            .getResultList();
    }
    
    public List<Car> findByName(String name) {
        return em.createQuery(
            "SELECT c FROM Car c WHERE c.name = :name", 
            Car.class)
            .setParameter("name", name)
            .getResultList();
    }
    
    public List<Car> findByCoolStatus(Boolean cool) {
        if (cool == null) {
            return em.createQuery(
                "SELECT c FROM Car c WHERE c.cool IS NULL", 
                Car.class)
                .getResultList();
        }
        return em.createQuery(
            "SELECT c FROM Car c WHERE c.cool = :cool", 
            Car.class)
            .setParameter("cool", cool)
            .getResultList();
    }
    
    public long countAll() {
        return em.createQuery("SELECT COUNT(c) FROM Car c", Long.class)
                .getSingleResult();
    }
}