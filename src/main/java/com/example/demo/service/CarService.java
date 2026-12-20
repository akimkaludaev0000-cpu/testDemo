package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Car;
import com.example.demo.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final ShowroomService showroomService;

    public CarService(CarRepository carRepository, ShowroomService showroomService) {
        this.carRepository = carRepository;
        this.showroomService = showroomService;
    }

    public List<Car> findAll() {
        return carRepository.findAll();
    }

    /** Cars that customers can see in the catalog, optionally filtered by showroom. */
    public List<Car> findAvailable(Integer showroomId) {
        return carRepository.findAvailable(showroomId);
    }

    public Car findById(int id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Car", id));
    }

    public Car save(Car car) {
        if (!car.isNew()) {
            findById(car.getId());
        }
        // showroom must exist (throws NotFoundException otherwise)
        showroomService.findById(car.getShowroomId());
        car.setBrand(car.getBrand().trim());
        car.setModel(car.getModel().trim());
        return carRepository.save(car);
    }

    public void delete(int id) {
        findById(id);
        carRepository.deleteById(id);
    }

    public void toggleAvailability(int id) {
        Car car = findById(id);
        car.setAvailable(!car.isAvailable());
        carRepository.save(car);
    }
}
