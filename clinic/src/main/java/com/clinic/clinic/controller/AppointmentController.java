
package com.clinic.clinic.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import com.clinic.clinic.Service.AppointmentService;
import com.clinic.clinic.Service.DoctorService;
import com.clinic.clinic.Service.PatientService;
import com.clinic.clinic.dto.AppointmentRequest;
import com.clinic.clinic.dto.AppointmentResponse;
import com.clinic.clinic.exception.AccessForbiddenException;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public AppointmentController(
            AppointmentService appointmentService,
            DoctorService doctorService,
            PatientService patientService) {

        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    // 1. عرض المواعيد حسب دور المستخدم
    @GetMapping({"", "/"})
    public String findAll(Model model, Authentication authentication) {

        model.addAttribute("appointments", appointmentService.findAll(authentication));
        model.addAttribute("role", roleOf(authentication));

        return "Appointments/appointments";
    }

    // 2. فتح نموذج الحجز
    @GetMapping("/add")
    public String showAddForm(Model model, Authentication authentication) {

        model.addAttribute("appointment", new AppointmentRequest());

        fillLists(model, authentication);

        return "Appointments/add-appointment";
    }

    // 3. حفظ الحجز
    @PostMapping("/save")
    public String addAppointment(
            @Valid @ModelAttribute("appointment") AppointmentRequest request,
            BindingResult result,
            Model model,
            Authentication authentication) {

        // التحقق من وجود أخطاء في البيانات المدخلة
        if (result.hasErrors()) {
            fillLists(model, authentication);
            return "Appointments/add-appointment";
        }

        try {
            appointmentService.addAppointment(request, authentication);

            return "redirect:/appointments";

        } catch (DuplicateResourceException |
                 InvalidRequestException |
                 ResourceNotFoundException e) {

            model.addAttribute("error", e.getMessage());

            fillLists(model, authentication);

            return "Appointments/add-appointment";
        }
    }

    // 4. فتح نموذج تعديل الوقت
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            AppointmentResponse existing =
                    appointmentService.findById(id, authentication);

            AppointmentRequest request = new AppointmentRequest();

            request.setAppointmentTime(existing.getAppointmentTime());

            model.addAttribute("appointment", request);
            model.addAttribute("appointmentId", id);
            model.addAttribute("info", existing);

            return "Appointments/edit-appointment";

        } catch (ResourceNotFoundException e) {

            return "redirect:/appointments";

        } catch (AccessForbiddenException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());

            return "redirect:/appointments";
        }
    }

    // 5. حفظ تعديل الوقت
    @PostMapping("/update/{id}")
    public String updateAppointment(
            @PathVariable Long id,
            @Valid @ModelAttribute("appointment") AppointmentRequest request,
            BindingResult result,
            Model model,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        // التحقق من صحة البيانات قبل إرسالها للخدمة
        if (result.hasErrors()) {

            model.addAttribute("appointmentId", id);

            model.addAttribute("info",
                    appointmentService.findById(id, authentication));

            return "Appointments/edit-appointment";
        }

        try {
            appointmentService.updateAppointment(id, request, authentication);

            return "redirect:/appointments";

        } catch (ResourceNotFoundException e) {

            return "redirect:/appointments";

        } catch (AccessForbiddenException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());

            return "redirect:/appointments";

        } catch (DuplicateResourceException | InvalidRequestException e) {

            model.addAttribute("appointmentId", id);

            model.addAttribute("info",
                    appointmentService.findById(id, authentication));

            model.addAttribute("error", e.getMessage());

            return "Appointments/edit-appointment";
        }
    }

    // 6. تأكيد الموعد
    @PostMapping("/confirm/{id}")
    public String confirmAppointment(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            appointmentService.confirmAppointment(id, authentication);

        } catch (InvalidRequestException | AccessForbiddenException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());

        } catch (ResourceNotFoundException e) {
            // الموعد غير موجود أو تم حذفه سابقًا
        }

        return "redirect:/appointments";
    }

    // 7. إلغاء الموعد
    @PostMapping("/cancel/{id}")
    public String cancelAppointment(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            appointmentService.cancelAppointment(id, authentication);

        } catch (InvalidRequestException | AccessForbiddenException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());

        } catch (ResourceNotFoundException e) {
            // الموعد غير موجود أو تم حذفه سابقًا
        }

        return "redirect:/appointments";
    }

    // 8. حذف الموعد للمدير فقط
    @PostMapping("/delete/{id}")
    public String deleteAppointment(@PathVariable Long id) {

        try {
            appointmentService.deleteAppointment(id);

        } catch (ResourceNotFoundException e) {
            // الموعد غير موجود أو تم حذفه سابقًا
        }

        return "redirect:/appointments";
    }


    //-------------------------------------------دوال مساعدة-----------------------------------------------

    // تجهيز قوائم الأطباء والمرضى داخل نماذج الحجز
    private void fillLists(Model model, Authentication authentication) {

        boolean isAdmin = "ADMIN".equals(roleOf(authentication));

        model.addAttribute("doctors", doctorService.findAll());

        model.addAttribute("isAdmin", isAdmin);

        if (isAdmin) {
            model.addAttribute("patients", patientService.findAll());
        }
    }

    // استخراج دور المستخدم الحالي وإزالة البادئة الخاصة به
    private String roleOf(Authentication authentication) {

        return authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");
    }
}
