
package com.clinic.clinic.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.clinic.clinic.Service.PatientService;
import com.clinic.clinic.dto.PatientRequest;
import com.clinic.clinic.dto.PatientResponse;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // 1. عرض كل المرضى
    @GetMapping({"", "/"})
    public String findAll(Model model) {
        model.addAttribute("patients", patientService.findAll());
        return "Patient/patients";
    }

    // 2. فتح نموذج الإضافة
    @GetMapping("/add")
        public String showAddForm(Model model) {
        model.addAttribute("patient", new PatientRequest());
        model.addAttribute("users", patientService.findAvailableUsers());
        return "Patient/add-patient";
    }

    // 3. حفظ المريض الجديد
    @PostMapping("/save")
    public String addPatient(@Valid  @ModelAttribute("patient") PatientRequest request,BindingResult result , Model model) {
        if (result.hasErrors()){
        model.addAttribute("users", patientService.findAvailableUsers());
         return "Patient/add-patient";


        }
        try {
            patientService.addPatient(request);
            return "redirect:/patients";
        } catch (DuplicateResourceException | InvalidRequestException | ResourceNotFoundException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("users", patientService.findAvailableUsers());
            return "Patient/add-patient";
        }
    }

    // 4. فتح نموذج التعديل
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            PatientResponse existing = patientService.findById(id);

            PatientRequest request = new PatientRequest();
            request.setFullName(existing.getFullName());
            request.setPhone(existing.getPhone());
            request.setBirthDate(existing.getBirthDate());
            request.setUserId(existing.getUserId());

            model.addAttribute("patient", request);
            model.addAttribute("patientId", id);
            return "Patient/edit-patient";

        } catch (ResourceNotFoundException e) {
            return "redirect:/patients";
        }
    }

    // 5. حفظ التعديل
    @PostMapping("/update/{id}")
    public String updatePatient(@PathVariable Long id,@Valid   @ModelAttribute("patient") PatientRequest request,BindingResult result ,Model model) {
        if(result.hasErrors()){
         model.addAttribute("patientId", id);
         model.addAttribute("users", patientService.findAvailableUsers());
            return "Patient/edit-patient";

        }
        try {
            patientService.updatePatient(id, request);
            return "redirect:/patients";

        } catch (ResourceNotFoundException e) {
            return "redirect:/patients";

        } catch (InvalidRequestException e) {
            model.addAttribute("patientId", id);
            model.addAttribute("error", e.getMessage());
            return "Patient/edit-patient";
        }
    }

    // 6. حذف المريض
    @PostMapping("/delete/{id}")
    public String deletePatient(@PathVariable Long id) {
        try {
            patientService.deletePatient(id);
        } catch (ResourceNotFoundException e) {
            // اتحذف قبل كده، نرجع للقائمة عادي
        }

        return "redirect:/patients";
    }
}
