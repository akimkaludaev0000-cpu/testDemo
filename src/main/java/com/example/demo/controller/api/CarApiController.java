package com.example.demo.controller.api;

import com.example.demo.model.Car;
import com.example.demo.model.Showroom;
import com.example.demo.model.TestDrive;
import com.example.demo.service.CarService;
import com.example.demo.service.ShowroomService;
import com.example.demo.service.TestDriveService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Small read-only JSON API (useful for checking data from Postman / browser).
 */
@RestController
@RequestMapping("/api")
public class CarApiController {

    private final CarService carService;
    private final ShowroomService showroomService;
    private final TestDriveService testDriveService;

    public CarApiController(CarService carService, ShowroomService showroomService,
                            TestDriveService testDriveService) {
        this.carService = carService;
        this.showroomService = showroomService;
        this.testDriveService = testDriveService;
    }

    @GetMapping("/cars")
    public List<Car> cars() {
        return carService.findAll();
    }

    @GetMapping("/cars/{id}")
    public Car car(@PathVariable int id) {
        return carService.findById(id);
    }

    @GetMapping("/showrooms")
    public List<Showroom> showrooms() {
        return showroomService.findAll();
    }

    @GetMapping("/test-drives")
    public List<TestDrive> testDrives() {
        return testDriveService.findAll();
    }
}
