package com.example.demo.controller.web;

import com.example.demo.dto.BookingForm;
import com.example.demo.exception.BusinessException;
import com.example.demo.model.Car;
import com.example.demo.service.CarService;
import com.example.demo.service.ShowroomService;
import com.example.demo.service.TestDriveService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Customer flow: browse cars, book a test drive, see / cancel own bookings.
 */
@Controller
public class CustomerController {

    private final CarService carService;
    private final ShowroomService showroomService;
    private final TestDriveService testDriveService;

    public CustomerController(CarService carService,
                              ShowroomService showroomService,
                              TestDriveService testDriveService) {
        this.carService = carService;
        this.showroomService = showroomService;
        this.testDriveService = testDriveService;
    }

    @GetMapping("/")
    public String catalog(@RequestParam(required = false) Integer showroomId, Model model) {
        model.addAttribute("cars", carService.findAvailable(showroomId));
        model.addAttribute("showrooms", showroomService.findAll());
        model.addAttribute("selectedShowroomId", showroomId);
        return "customer/catalog";
    }

    @GetMapping("/cars/{id}")
    public String carDetails(@PathVariable int id, Model model) {
        BookingForm form = new BookingForm();
        form.setDriveDate(LocalDate.now().plusDays(1));
        return showCarPage(carService.findById(id), form, model);
    }

    @PostMapping("/cars/{id}/book")
    public String book(@PathVariable int id,
                       @Valid @ModelAttribute("bookingForm") BookingForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirect) {
        Car car = carService.findById(id);
        if (bindingResult.hasErrors()) {
            return showCarPage(car, form, model);
        }
        try {
            testDriveService.book(id, form);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return showCarPage(car, form, model);
        }
        redirect.addFlashAttribute("success", "Test drive for " + car.getTitle() + " booked! Status: PENDING.");
        redirect.addAttribute("phone", form.getPhone().trim());
        return "redirect:/my-bookings";
    }

    @GetMapping("/my-bookings")
    public String myBookings(@RequestParam(required = false) String phone, Model model) {
        model.addAttribute("phone", phone);
        if (phone != null && !phone.isBlank()) {
            model.addAttribute("bookings", testDriveService.findByPhone(phone));
        }
        return "customer/my-bookings";
    }

    @PostMapping("/my-bookings/{id}/cancel")
    public String cancel(@PathVariable int id, @RequestParam String phone, RedirectAttributes redirect) {
        try {
            testDriveService.cancelByCustomer(id, phone);
            redirect.addFlashAttribute("success", "Booking cancelled");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        redirect.addAttribute("phone", phone);
        return "redirect:/my-bookings";
    }

    private String showCarPage(Car car, BookingForm form, Model model) {
        model.addAttribute("car", car);
        model.addAttribute("bookingForm", form);
        return "customer/car-details";
    }
}
