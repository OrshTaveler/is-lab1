package is.lab1.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Embeddable  
public class Coordinates {
    
    @Column(name = "coord_x", nullable = false)
    @Min(value = -875, message = "X must be greater than -876") 
    private double x;
    
    @Column(name = "coord_y", nullable = false)
    @NotNull(message = "Y cannot be null")
    @Max(value = 216, message = "Y must be less than or equal to 216")
    private Integer y;
    
    public Coordinates() {

    }
    
    public Coordinates(double x, Integer y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }
    
    public Integer getY() {
        return y;
    }
    
    public void setX(double x) {
        this.x = x;
    }
    
    public void setY(Integer y) {
        this.y = y;
    }
    
    @Override
    public String toString() {
        return "Coordinates{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Coordinates that = (Coordinates) o;
        
        if (Double.compare(that.x, x) != 0) return false;
        return y != null ? y.equals(that.y) : that.y == null;
    }
    
    @Override
    public int hashCode() {
        int result;
        long temp;
        temp = Double.doubleToLongBits(x);
        result = (int) (temp ^ (temp >>> 32));
        result = 31 * result + (y != null ? y.hashCode() : 0);
        return result;
    }
}