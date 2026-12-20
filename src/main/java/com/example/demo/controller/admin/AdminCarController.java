package com.example.demo.controller.admin;

import com.example.demo.model.Car;
import com.example.demo.service.CarService;
import com.example.demo.service.ShowroomService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/cars")
public class AdminCarController {

    private final CarService carService;
    private final ShowroomService showroomService;

    public AdminCarController(CarService carService, ShowroomService showroomService) {
        this.carService = carService;
        this.showroomService = showroomService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("cars", carService.findAll());
        return "admin/cars";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        return showForm(new Car(), model);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable int id, Model model) {
        return showForm(carService.findById(id), model);
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("car") Car car,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return showForm(car, model);
        }
        carService.save(car);
        redirect.addFlashAttribute("success", "Car " + car.getTitle() + " saved");
        return "redirect:/admin/cars";
    }

    @PostMapping("/{id}/toggle")
    public String toggleAvailability(@PathVariable int id) {
        carService.toggleAvailability(id);
        return "redirect:/admin/cars";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable int id, RedirectAttributes redirect) {
        carService.delete(id);
        redirect.addFlashAttribute("success", "Car deleted");
        return "redirect:/admin/cars";
    }

    private String showForm(Car car, Model model) {
        model.addAttribute("car", car);
        model.addAttribute("showrooms", showroomService.findAll());
        return "admin/car-form";
    }
}
