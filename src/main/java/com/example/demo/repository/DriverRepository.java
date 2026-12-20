package com.example.demo.repository;

import com.example.demo.model.Driver;

import java.util.List;
import java.util.Optional;

public interface DriverRepository {

    List<Driver> findAll();

    Optional<Driver> findById(int id);

    Optional<Driver> findByLicenseNumber(String licenseNumber);

    Driver save(Driver driver);

    void deleteById(int id);
}
