package com.example.demo.controller.admin;

import com.example.demo.exception.BusinessException;
import com.example.demo.model.TestDriveStatus;
import com.example.demo.service.TestDriveService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/test-drives")
public class AdminTestDriveController {

    private final TestDriveService testDriveService;

    public AdminTestDriveController(TestDriveService testDriveService) {
        this.testDriveService = testDriveService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("testDrives", testDriveService.findAll());
        return "admin/test-drives";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable int id,
                               @RequestParam TestDriveStatus status,
                               RedirectAttributes redirect) {
        try {
            testDriveService.changeStatus(id, status);
            redirect.addFlashAttribute("success", "Test drive #" + id + " is now " + status);
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/test-drives";
    }
}
