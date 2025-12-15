package is.lab1.rest.dto;

public class CarResponse {
    private Long id;
    private Boolean cool;
    private String color;
    private String name;

    public CarResponse() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Boolean getCool() { return cool; }
    public void setCool(Boolean cool) { this.cool = cool; }
    
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}