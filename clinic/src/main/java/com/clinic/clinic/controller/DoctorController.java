
package com.clinic.clinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.clinic.clinic.Service.DoctorService;
import com.clinic.clinic.Service.SpecializationService;
import com.clinic.clinic.dto.DoctorRequest;
import com.clinic.clinic.dto.DoctorResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService doctorService;
    private final SpecializationService specializationService;

    public DoctorController(DoctorService doctorService,
                            SpecializationService specializationService) {
        this.doctorService = doctorService;
        this.specializationService = specializationService;
    }

    // 1. عرض كل الأطباء
    @GetMapping({"", "/"})
    public String findAll(Model model) {
        model.addAttribute("doctors", doctorService.findAll());
        return "Doctors/doctors";
    }

    // 2. فتح نموذج الإضافة
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("doctor", new DoctorRequest());
        model.addAttribute("users", doctorService.findAvailableUsers());
        model.addAttribute("specializations", specializationService.findAll());
        return "Doctors/add-doctor";
    }

    // 3. حفظ الدكتور الجديد
    @PostMapping("/save")
    public String addDoctor(@Valid  @ModelAttribute("doctor") DoctorRequest request,BindingResult result, Model model) {
        if(result.hasErrors()){
            
            model.addAttribute("users", doctorService.findAvailableUsers());
            model.addAttribute("specializations", specializationService.findAll());
             return "Doctors/add-doctor";

        }
        try {
            doctorService.addDoctor(request);
            return "redirect:/doctors";
        } catch (DuplicateResourceException
                 | InvalidRequestException
                 | ResourceNotFoundException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("users", doctorService.findAvailableUsers());
            model.addAttribute("specializations", specializationService.findAll());
            return "Doctors/add-doctor";
        }
    }

    // 4. فتح نموذج التعديل
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            DoctorResponse existing = doctorService.findById(id);

            DoctorRequest request = new DoctorRequest();
            request.setFullName(existing.getFullName());
            request.setPhone(existing.getPhone());
            request.setUserId(existing.getUserId());
            request.setSpecializationId(existing.getSpecializationId());

            model.addAttribute("doctor", request);
            model.addAttribute("doctorId", id);
            model.addAttribute("specializations", specializationService.findAll());

            return "Doctors/edit-doctor";

        } catch (ResourceNotFoundException e) {
            return "redirect:/doctors";
        }
    }

    // 5. حفظ التعديل
    @PostMapping("/update/{id}")
    public String updateDoctor(@PathVariable Long id,@Valid  @ModelAttribute("doctor") DoctorRequest request,BindingResult result,Model model) {
       if(result.hasErrors()){
            model.addAttribute("users", doctorService.findAvailableUsers());
            model.addAttribute("specializations", specializationService.findAll());
            return "Doctors/edit-doctor";

       }
        try {
            doctorService.updateDoctor(id, request);
            return "redirect:/doctors";

        } catch (ResourceNotFoundException e) {
            return "redirect:/doctors";

        } catch (InvalidRequestException e) {
            model.addAttribute("doctorId", id);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("specializations", specializationService.findAll());

            return "Doctors/edit-doctor";
        }
    }

    // 6. حذف الدكتور
    @PostMapping("/delete/{id}")
    public String deleteDoctor(@PathVariable Long id) {
        try {
            doctorService.deleteDoctor(id);
        } catch (ResourceNotFoundException e) {
            // اتحذف قبل كده، نرجع للقائمة عادي
        }

        return "redirect:/doctors";
    }
}
