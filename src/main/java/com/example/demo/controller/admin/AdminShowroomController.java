package com.example.demo.controller.admin;

import com.example.demo.exception.BusinessException;
import com.example.demo.model.Showroom;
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
@RequestMapping("/admin/showrooms")
public class AdminShowroomController {

    private final ShowroomService showroomService;

    public AdminShowroomController(ShowroomService showroomService) {
        this.showroomService = showroomService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("showrooms", showroomService.findAll());
        return "admin/showrooms";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("showroom", new Showroom());
        return "admin/showroom-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable int id, Model model) {
        model.addAttribute("showroom", showroomService.findById(id));
        return "admin/showroom-form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("showroom") Showroom showroom,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "admin/showroom-form";
        }
        try {
            showroomService.save(showroom);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "admin/showroom-form";
        }
        redirect.addFlashAttribute("success", "Showroom saved");
        return "redirect:/admin/showrooms";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable int id, RedirectAttributes redirect) {
        try {
            showroomService.delete(id);
            redirect.addFlashAttribute("success", "Showroom deleted");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/showrooms";
    }
}
