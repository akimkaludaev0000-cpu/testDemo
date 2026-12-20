package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Driver;
import com.example.demo.repository.DriverRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverService {

    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public List<Driver> findAll() {
        return driverRepository.findAll();
    }

    public Driver findById(int id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Driver", id));
    }

    /**
     * A driver is identified by license number. If the driver already exists,
     * their name and phone are updated; otherwise a new driver is created.
     */
    public Driver findOrCreate(String fullName, String phone, String licenseNumber) {
        String license = licenseNumber.trim().toUpperCase();
        Driver driver = driverRepository.findByLicenseNumber(license)
                .orElseGet(() -> new Driver(null, null, null, license));
        driver.setFullName(fullName.trim());
        driver.setPhone(phone.trim());
        return driverRepository.save(driver);
    }

    public void delete(int id) {
        findById(id);
        driverRepository.deleteById(id);
    }
}
