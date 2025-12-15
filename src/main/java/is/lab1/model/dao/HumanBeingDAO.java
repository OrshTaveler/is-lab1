package is.lab1.model.dao;

import is.lab1.model.entity.Car;
import is.lab1.model.entity.HumanBeing;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class HumanBeingDAO {
    
    @PersistenceContext
    private EntityManager em;
    
    @Inject
    private CarDAO carDAO;
    
    public HumanBeing save(HumanBeing humanBeing) {
        if (humanBeing.getCar() != null) {
            carDAO.save(humanBeing.getCar());
        }
        em.persist(humanBeing);
        return humanBeing;
    }
    
    public Optional<HumanBeing> findById(Long id) {
        return Optional.ofNullable(em.find(HumanBeing.class, id));
    }
    
    public List<HumanBeing> findAll() {
        return em.createQuery("SELECT h FROM HumanBeing h", HumanBeing.class)
                .getResultList();
    }
    
    public List<HumanBeing> findAllPaginated(int page, int size) {
        return em.createQuery("SELECT h FROM HumanBeing h ORDER BY h.id", HumanBeing.class)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }
    
    public HumanBeing update(HumanBeing humanBeing) {
        if (humanBeing.getCar() != null && humanBeing.getCar().getId() == null) {
            carDAO.save(humanBeing.getCar());
        }
        return em.merge(humanBeing);
    }
    
    public void delete(Long id) {
        findById(id).ifPresent(human -> {
            if (human.getCar() != null) {
                em.remove(human.getCar());
            }
            em.remove(human);
        });
    }
    
    public long countAll() {
        return em.createQuery("SELECT COUNT(h) FROM HumanBeing h", Long.class)
                .getSingleResult();
    }
    
    public List<HumanBeing> filterByImpactSpeed(float speed) {
        return em.createQuery(
            "SELECT h FROM HumanBeing h WHERE h.impactSpeed = :speed", 
            HumanBeing.class)
            .setParameter("speed", speed)
            .getResultList();
    }
    
    public List<HumanBeing> findHeroesWithoutToothpicks() {
        return em.createQuery(
            "SELECT h FROM HumanBeing h WHERE h.realHero = true AND (h.hasToothpick IS NULL OR h.hasToothpick = false)", 
            HumanBeing.class)
            .getResultList();
    }
    
    public List<HumanBeing> findHeroesWithoutCar() {
        return em.createQuery(
            "SELECT h FROM HumanBeing h WHERE h.car IS NULL", 
            HumanBeing.class)
            .getResultList();
    }
    
    public Optional<HumanBeing> findWithMaxCoordinates() {
        List<HumanBeing> all = findAll();
        return all.stream()
                .max((h1, h2) -> {
                    double dist1 = Math.sqrt(
                        h1.getCoordinates().getX() * h1.getCoordinates().getX() + 
                        h1.getCoordinates().getY() * h1.getCoordinates().getY());
                    double dist2 = Math.sqrt(
                        h2.getCoordinates().getX() * h2.getCoordinates().getX() + 
                        h2.getCoordinates().getY() * h2.getCoordinates().getY());
                    return Double.compare(dist1, dist2);
                });
    }
    
    public long countByImpactSpeed(float speed) {
        return em.createQuery(
            "SELECT COUNT(h) FROM HumanBeing h WHERE h.impactSpeed = :speed", 
            Long.class)
            .setParameter("speed", speed)
            .getSingleResult();
    }
    
    public int deleteHeroesWithoutToothpicks() {
        List<HumanBeing> heroes = findHeroesWithoutToothpicks();
        heroes.forEach(human -> {
            if (human.getCar() != null) {
                em.remove(human.getCar());
            }
            em.remove(human);
        });
        return heroes.size();
    }
    
    public Optional<HumanBeing> deleteOneByImpactSpeed(float speed) {
        List<HumanBeing> humans = filterByImpactSpeed(speed);
        if (!humans.isEmpty()) {
            HumanBeing toDelete = humans.get(0);
            if (toDelete.getCar() != null) {
                em.remove(toDelete.getCar());
            }
            em.remove(toDelete);
            return Optional.of(toDelete);
        }
        return Optional.empty();
    }

    public int assignRedLadaKalinaToHeroesWithoutCar() {
        List<HumanBeing> heroesWithoutCar = findHeroesWithoutCar();
    
        int updatedCount = 0;
        for (HumanBeing human : heroesWithoutCar) {
            Car redLada = new Car();
            redLada.setCool(true);
            redLada.setColor("Red");
            redLada.setName("Lada Kalina");
            human.setCar(redLada);
            em.merge(human);
            updatedCount++;
        }
        
        return updatedCount;
    }
    public long countByCarId(Long carId) {
        return em.createQuery(
        "SELECT COUNT(h) FROM HumanBeing h WHERE h.car.id = :carId", 
        Long.class)
            .setParameter("carId", carId)
            .getSingleResult();
    }
}