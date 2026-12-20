package com.example.demo.controller.admin;

import com.example.demo.model.TestDriveStatus;
import com.example.demo.service.CarService;
import com.example.demo.service.DriverService;
import com.example.demo.service.ShowroomService;
import com.example.demo.service.TestDriveService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final ShowroomService showroomService;
    private final CarService carService;
    private final DriverService driverService;
    private final TestDriveService testDriveService;

    public AdminDashboardController(ShowroomService showroomService, CarService carService,
                                    DriverService driverService, TestDriveService testDriveService) {
        this.showroomService = showroomService;
        this.carService = carService;
        this.driverService = driverService;
        this.testDriveService = testDriveService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("showroomCount", showroomService.findAll().size());
        model.addAttribute("carCount", carService.findAll().size());
        model.addAttribute("driverCount", driverService.findAll().size());
        model.addAttribute("pendingCount", testDriveService.countByStatus(TestDriveStatus.PENDING));
        return "admin/dashboard";
    }
}
