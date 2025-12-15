package is.lab1.rest.dto;

import is.lab1.model.entity.Coordinates;
import is.lab1.model.entity.Mood;
import is.lab1.model.entity.WeaponType;
import java.util.Date;

public class HumanBeingResponse {
    private Long id;
    private String name;
    private Coordinates coordinates;
    private Date creationDate;
    private boolean realHero;
    private Boolean hasToothpick;
    
    private Boolean carCool;
    private String carColor;
    private String carName;
    
    private Mood mood;
    private float impactSpeed;
    private String soundtrackName;
    private WeaponType weaponType;
    
    public HumanBeingResponse() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }
    
    public Date getCreationDate() { return creationDate; }
    public void setCreationDate(Date creationDate) { this.creationDate = creationDate; }
    
    public boolean isRealHero() { return realHero; }
    public void setRealHero(boolean realHero) { this.realHero = realHero; }
    
    public Boolean getHasToothpick() { return hasToothpick; }
    public void setHasToothpick(Boolean hasToothpick) { this.hasToothpick = hasToothpick; }
    
    public Boolean getCarCool() { return carCool; }
    public void setCarCool(Boolean carCool) { this.carCool = carCool; }
    
    public String getCarColor() { return carColor; }
    public void setCarColor(String carColor) { this.carColor = carColor; }
    
    public String getCarName() { return carName; }
    public void setCarName(String carName) { this.carName = carName; }
    
    public Mood getMood() { return mood; }
    public void setMood(Mood mood) { this.mood = mood; }
    
    public float getImpactSpeed() { return impactSpeed; }
    public void setImpactSpeed(float impactSpeed) { this.impactSpeed = impactSpeed; }
    
    public String getSoundtrackName() { return soundtrackName; }
    public void setSoundtrackName(String soundtrackName) { this.soundtrackName = soundtrackName; }
    
    public WeaponType getWeaponType() { return weaponType; }
    public void setWeaponType(WeaponType weaponType) { this.weaponType = weaponType; }
}