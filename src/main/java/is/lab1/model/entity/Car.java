package is.lab1.model.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cars")
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "cool")
    private Boolean cool;
    
    @Column(name = "color", nullable = false)
    private String color;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    public Car() {}
    
    public Car(Boolean cool, String color, String name) {
        this.cool = cool;
        this.color = color;
        this.name = name;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Boolean getCool() {
        return cool;
    }
    
    public void setCool(Boolean cool) {
        this.cool = cool;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}