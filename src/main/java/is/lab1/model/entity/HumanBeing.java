package is.lab1.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Date;

@Entity
@Table(name = "human_beings")
public class HumanBeing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    @NotBlank
    private String name;
    
    @Embedded
    @NotNull
    private Coordinates coordinates;
    
    @Column(name = "creation_date", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    @NotNull
    private Date creationDate;
    
    @Column(name = "real_hero", nullable = false)
    private boolean realHero;
    
    @Column(name = "has_toothpick")
    private Boolean hasToothpick;
    
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "car_id")
    private Car car;
    
    @Enumerated(EnumType.STRING)
    private Mood mood;
    
    @Column(name = "impact_speed", nullable = false)
    private float impactSpeed;
    
    @Column(name = "soundtrack_name", nullable = false)
    @NotBlank
    private String soundtrackName;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "weapon_type", nullable = false)
    @NotNull
    private WeaponType weaponType;
    
    public HumanBeing() {
        this.creationDate = new Date();
    }
    
    @PrePersist
    protected void onCreate() {
        if (creationDate == null) {
            creationDate = new Date();
        }
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Coordinates getCoordinates() {
        return coordinates;
    }
    
    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }
    
    public Date getCreationDate() {
        return creationDate;
    }
    
    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }
    
    public boolean isRealHero() {
        return realHero;
    }
    
    public void setRealHero(boolean realHero) {
        this.realHero = realHero;
    }
    
    public Boolean getHasToothpick() {
        return hasToothpick;
    }
    
    public void setHasToothpick(Boolean hasToothpick) {
        this.hasToothpick = hasToothpick;
    }
    
    public Car getCar() {
        return car;
    }
    
    public void setCar(Car car) {
        this.car = car;
    }
    
    public Mood getMood() {
        return mood;
    }
    
    public void setMood(Mood mood) {
        this.mood = mood;
    }
    
    public float getImpactSpeed() {
        return impactSpeed;
    }
    
    public void setImpactSpeed(float impactSpeed) {
        this.impactSpeed = impactSpeed;
    }
    
    public String getSoundtrackName() {
        return soundtrackName;
    }
    
    public void setSoundtrackName(String soundtrackName) {
        this.soundtrackName = soundtrackName;
    }
    
    public WeaponType getWeaponType() {
        return weaponType;
    }
    
    public void setWeaponType(WeaponType weaponType) {
        this.weaponType = weaponType;
    }
}