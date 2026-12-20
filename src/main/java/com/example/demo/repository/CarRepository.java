package com.example.demo.repository;

import com.example.demo.model.Car;

import java.util.List;
import java.util.Optional;

public interface CarRepository {

    List<Car> findAll();

    List<Car> findAvailable(Integer showroomId);

    Optional<Car> findById(int id);

    int countByShowroomId(int showroomId);

    Car save(Car car);

    void deleteById(int id);
}
