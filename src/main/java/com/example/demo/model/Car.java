package com.example.demo.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Objects;

/**
 * A car that belongs to exactly one showroom (N:1).
 * Drivers and cars are linked N:M through {@link TestDrive}.
 */
public class Car {

    private Integer id;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Model is required")
    private String model;

    @NotNull(message = "Release year is required")
    @Min(value = 1990, message = "Release year must be 1990 or later")
    @Max(value = 2030, message = "Release year is too far in the future")
    private Integer releaseYear;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Integer price;

    @NotNull(message = "Horsepower is required")
    @Positive(message = "Horsepower must be positive")
    private Integer horsepower;

    private boolean available = true;

    @NotNull(message = "Showroom is required")
    private Integer showroomId;

    /** Read-only, filled by a JOIN for display. */
    private String showroomName;

    public Car() {
    }

    public Car(Integer id, String brand, String model, Integer releaseYear, Integer price,
               Integer horsepower, boolean available, Integer showroomId) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.releaseYear = releaseYear;
        this.price = price;
        this.horsepower = horsepower;
        this.available = available;
        this.showroomId = showroomId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }

    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }

    public Integer getHorsepower() { return horsepower; }
    public void setHorsepower(Integer horsepower) { this.horsepower = horsepower; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public Integer getShowroomId() { return showroomId; }
    public void setShowroomId(Integer showroomId) { this.showroomId = showroomId; }

    public String getShowroomName() { return showroomName; }
    public void setShowroomName(String showroomName) { this.showroomName = showroomName; }

    /** "BMW X5 (2023)" */
    public String getTitle() {
        return brand + " " + model + " (" + releaseYear + ")";
    }

    public boolean isNew() {
        return id == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Car other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Car{id=" + id + ", brand='" + brand + "', model='" + model + "', releaseYear=" + releaseYear
                + ", price=" + price + ", horsepower=" + horsepower + ", available=" + available
                + ", showroomId=" + showroomId + "}";
    }
}
