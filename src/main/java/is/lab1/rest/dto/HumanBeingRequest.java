package is.lab1.rest.dto;

import is.lab1.model.entity.Coordinates;
import is.lab1.model.entity.Mood;
import is.lab1.model.entity.WeaponType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class HumanBeingRequest {
    @NotBlank
    private String name;
    
    @NotNull
    private Coordinates coordinates;
    
    private boolean realHero;
    private Boolean hasToothpick;
    
    private Boolean carCool;
    private String carColor;
    private String carName;
    
    private Mood mood;
    private float impactSpeed;
    
    @NotBlank
    private String soundtrackName;
    
    @NotNull
    private WeaponType weaponType;
    
    public HumanBeingRequest() {}
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Coordinates getCoordinates() { return coordinates; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }
    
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