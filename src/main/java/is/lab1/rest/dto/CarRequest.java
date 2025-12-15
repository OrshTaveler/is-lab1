package is.lab1.rest.dto;

import jakarta.validation.constraints.NotBlank;

public class CarRequest {
    private Boolean cool;
    
    @NotBlank
    private String color;
    
    @NotBlank
    private String name;
    
    public CarRequest() {}
    
    public Boolean getCool() { return cool; }
    public void setCool(Boolean cool) { this.cool = cool; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}