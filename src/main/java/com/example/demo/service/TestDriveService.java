package com.example.demo.service;

import com.example.demo.dto.BookingForm;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Car;
import com.example.demo.model.Driver;
import com.example.demo.model.TestDrive;
import com.example.demo.model.TestDriveStatus;
import com.example.demo.repository.TestDriveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TestDriveService {

    /** Customers can book at most this many days ahead. */
    static final int MAX_DAYS_AHEAD = 30;

    private final TestDriveRepository testDriveRepository;
    private final CarService carService;
    private final DriverService driverService;

    public TestDriveService(TestDriveRepository testDriveRepository,
                            CarService carService,
                            DriverService driverService) {
        this.testDriveRepository = testDriveRepository;
        this.carService = carService;
        this.driverService = driverService;
    }

    public List<TestDrive> findAll() {
        return testDriveRepository.findAll();
    }

    public List<TestDrive> findByPhone(String phone) {
        return testDriveRepository.findByDriverPhone(phone.trim());
    }

    public TestDrive findById(int id) {
        return testDriveRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Test drive", id));
    }

    public int countByStatus(TestDriveStatus status) {
        return testDriveRepository.countByStatus(status);
    }

    /**
     * Customer books a test drive for a car.
     * Rules: car must be available, date must be between tomorrow and MAX_DAYS_AHEAD days,
     * the same driver cannot book the same car twice on the same day.
     */
    @Transactional
    public TestDrive book(int carId, BookingForm form) {
        Car car = carService.findById(carId);
        if (!car.isAvailable()) {
            throw new BusinessException("Car " + car.getTitle() + " is not available for test drives");
        }

        LocalDate today = LocalDate.now();
        LocalDate date = form.getDriveDate();
        if (!date.isAfter(today)) {
            throw new BusinessException("Test drive date must be in the future (from tomorrow)");
        }
        if (date.isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            throw new BusinessException("You can book at most " + MAX_DAYS_AHEAD + " days ahead");
        }

        Driver driver = driverService.findOrCreate(form.getFullName(), form.getPhone(), form.getLicenseNumber());
        if (testDriveRepository.existsActive(driver.getId(), carId, date)) {
            throw new BusinessException("You already have a test drive for this car on " + date);
        }

        TestDrive testDrive = new TestDrive(null, driver.getId(), carId, date, TestDriveStatus.PENDING);
        return testDriveRepository.save(testDrive);
    }

    /** Admin (approve / reject / complete) or customer (cancel) changes the status. */
    public void changeStatus(int id, TestDriveStatus newStatus) {
        TestDrive testDrive = findById(id);
        if (!testDrive.getStatus().canChangeTo(newStatus)) {
            throw new BusinessException("Cannot change status from " + testDrive.getStatus() + " to " + newStatus);
        }
        testDriveRepository.updateStatus(id, newStatus);
    }

    /** Customer cancels their own booking; phone is used as a simple ownership check. */
    public void cancelByCustomer(int id, String phone) {
        TestDrive testDrive = findById(id);
        if (!testDrive.getDriverPhone().equals(phone.trim())) {
            throw new BusinessException("This booking does not belong to phone " + phone);
        }
        changeStatus(id, TestDriveStatus.CANCELLED);
    }
}
