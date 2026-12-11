
package com.clinic.clinic.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.clinic.clinic.Service.SpecializationService;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.model.Specialization;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/specializations")
public class SpecializationController {

    private final SpecializationService specializationService;

    public SpecializationController(SpecializationService specializationService) {
        this.specializationService = specializationService;
    }

    // عرض جميع التخصصات
    @GetMapping({"", "/"})
    public String findAll(Model model) {

        List<Specialization> specializations = specializationService.findAll();

        model.addAttribute("specializations", specializations);

        return "Specialization/specializations";
    }

    // عرض صفحة إضافة تخصص جديد
    @GetMapping("/add")
    public String showAddForm(Model model) {

        Specialization specialization = new Specialization();

        model.addAttribute("specialization", specialization);

        return "Specialization/add-specialization";
    }

    // إضافة تخصص جديد
    @PostMapping("/save")
    public String addSpecialization(
            @Valid @ModelAttribute Specialization specialization,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {

            model.addAttribute("specialization", specialization);

            return "Specialization/add-specialization";
        }

        try {

            specializationService.addSpecialization(specialization);

            return "redirect:/specializations";

        } catch (DuplicateResourceException e) {

            model.addAttribute("specialization", specialization);
            model.addAttribute("error", e.getMessage());

            return "Specialization/add-specialization";
        }
    }

    // عرض صفحة تعديل التخصص
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        Specialization specialization = specializationService.findById(id);

        model.addAttribute("specialization", specialization);

        return "Specialization/edit-specialization";
    }

    // تعديل التخصص
    @PostMapping("/update/{id}")
    public String updateSpecialization(
            @PathVariable Long id,
            @Valid @ModelAttribute Specialization updatedSpecialization,
            BindingResult result,
            Model model) {

        updatedSpecialization.setId(id);

        if (result.hasErrors()) {

            model.addAttribute("specialization", updatedSpecialization);

            return "Specialization/edit-specialization";
        }

        try {

            specializationService.updateSpecialization(id, updatedSpecialization);

            return "redirect:/specializations";

        } catch (DuplicateResourceException e) {

            model.addAttribute("specialization", updatedSpecialization);
            model.addAttribute("error", e.getMessage());

            return "Specialization/edit-specialization";
        }
    }

    // حذف التخصص
    @PostMapping("/delete/{id}")
    public String deleteSpecialization(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            specializationService.deleteSpecialization(id);

        } catch (DuplicateResourceException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/specializations";
    }
}
