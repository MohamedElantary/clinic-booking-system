
package com.clinic.clinic.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinic.clinic.Repository.AppointmentRepository;
import com.clinic.clinic.Repository.DoctorRepository;
import com.clinic.clinic.Repository.PatientRepository;
import com.clinic.clinic.dto.AppointmentRequest;
import com.clinic.clinic.dto.AppointmentResponse;
import com.clinic.clinic.exception.AccessForbiddenException;
import com.clinic.clinic.exception.DuplicateResourceException;
import com.clinic.clinic.exception.InvalidRequestException;
import com.clinic.clinic.exception.ResourceNotFoundException;
import com.clinic.clinic.model.Appointment;
import com.clinic.clinic.model.AppointmentStatus;
import com.clinic.clinic.model.Doctor;
import com.clinic.clinic.model.Patient;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository,  PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // المدير يشوف كل المواعيد، والدكتور يشوف مواعيده فقط، والمريض يشوف مواعيده فقط
    @Transactional(readOnly = true)
    public List<AppointmentResponse> findAll(Authentication auth) {

        List<Appointment> appointments;

        if (hasRole(auth, "ROLE_ADMIN")) {
            appointments = appointmentRepository.findAll();
        } else if (hasRole(auth, "ROLE_DOCTOR")) {
            appointments = appointmentRepository.findByDoctorUserEmail(auth.getName());
        } else {
            appointments = appointmentRepository.findByPatientUserEmail(auth.getName());
        }

        return appointments.stream()
                .map(this::convertToResponse)
                .toList();
    }

    // البحث عن موعد باستخدام رقمه، مع التأكد أن المستخدم لديه صلاحية الوصول إليه
    @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id, Authentication auth) {
        Appointment appointment = getAppointmentOrThrow(id);
        checkAccess(appointment, auth);
        return convertToResponse(appointment);
    }

    // إنشاء موعد جديد، حيث يتم تحديد المريض تلقائياً من حسابه إذا كان مريضاً، أو يحدده المدير بنفسه
    @Transactional
    public AppointmentResponse addAppointment(AppointmentRequest request, Authentication auth) {

        if (request.getDoctorId() == null) {
            throw new InvalidRequestException("Doctor id is required");
        }
        if (request.getAppointmentTime() == null) {
            throw new InvalidRequestException("Appointment time is required");
        }

        Patient patient = resolvePatient(request, auth);

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor Not Found"));

        validateFutureTime(request.getAppointmentTime());
        validateDoctorIsFree(doctor.getId(), request.getAppointmentTime());

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setStatus(AppointmentStatus.PENDING);

        return convertToResponse(appointmentRepository.save(appointment));
    }

    // تعديل موعد موجود، بشرط أن تكون حالته قيد الانتظار، مع التحقق من الصلاحيات والوقت الجديد
    @Transactional
    public AppointmentResponse updateAppointment(Long id, AppointmentRequest request,
                                                 Authentication auth) {

        Appointment appointment = getAppointmentOrThrow(id);
        checkAccess(appointment, auth);

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new InvalidRequestException("Only pending appointments can be updated");
        }

        if (request.getAppointmentTime() == null) {
            throw new InvalidRequestException("Appointment time is required");
        }

        boolean timeChanged = !appointment.getAppointmentTime().equals(request.getAppointmentTime());

        if (timeChanged) {
            validateFutureTime(request.getAppointmentTime());
            validateDoctorIsFree(appointment.getDoctor().getId(), request.getAppointmentTime());
            appointment.setAppointmentTime(request.getAppointmentTime());
        }

        return convertToResponse(appointment);
    }

    // تأكيد الموعد وتغيير حالته من قيد الانتظار إلى مؤكد، بشرط أن تكون حالته الحالية قيد الانتظار
    @Transactional
    public AppointmentResponse confirmAppointment(Long id, Authentication auth) {

        Appointment appointment = getAppointmentOrThrow(id);
        checkAccess(appointment, auth);

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new InvalidRequestException("Only pending appointments can be confirmed");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        return convertToResponse(appointment);
    }

    // إلغاء الموعد وتغيير حالته إلى ملغي، مع منع إلغاء الموعد إذا كان ملغياً بالفعل
    @Transactional
    public AppointmentResponse cancelAppointment(Long id, Authentication auth) {

        Appointment appointment = getAppointmentOrThrow(id);
        checkAccess(appointment, auth);

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidRequestException("Appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        return convertToResponse(appointment);
    }

    // حذف موعد من قاعدة البيانات، وهذه العملية مخصصة للمدير فقط وفقاً لإعدادات الحماية
    @Transactional
    public void deleteAppointment(Long id) {
        appointmentRepository.delete(getAppointmentOrThrow(id));
    }

    // ---------- دوال مساعدة ----------

    // تحديد المريض الذي سيتم حجز الموعد له، فإذا كان المستخدم مريضاً يتم جلب ملفه تلقائياً، أما المدير فيحدد رقم المريض
    private Patient resolvePatient(AppointmentRequest request, Authentication auth) {

        if (hasRole(auth, "ROLE_PATIENT")) {
            return patientRepository.findByUserEmail(auth.getName())
                    .orElseThrow(() -> new InvalidRequestException(
                            "No patient profile is linked to your account"));
        }

        if (request.getPatientId() == null) {
            throw new InvalidRequestException("Patient id is required");
        }

        return patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient Not Found"));
    }

    // التحقق مما إذا كان المستخدم يمتلك صلاحية معينة عن طريق البحث عن دوره ضمن الصلاحيات المرتبطة بحسابه
    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities()
        //   الخاصة بالمستخدم الحالي.(Authorities) دي بترجع قائمة الصلاحيات 
        .stream() 
        .anyMatch(a -> a.getAuthority().equals(role));
    }

    // التحقق من أن المستخدم مسموح له بالتعامل مع الموعد، فالمدير مسموح له دائماً، أما غيره فيجب أن يكون الطبيب أو المريض المرتبط بالموعد
    private void checkAccess(Appointment appointment, Authentication auth) {

        if (hasRole(auth, "ROLE_ADMIN")) {
            return;
        }

        String email = auth.getName();

        boolean isDoctorOfAppointment =
                appointment.getDoctor().getUser().getEmail().equals(email);
        boolean isPatientOfAppointment =
                appointment.getPatient().getUser().getEmail().equals(email);

        if (!isDoctorOfAppointment && !isPatientOfAppointment) {
            throw new AccessForbiddenException("You are not allowed to access this appointment");
        }
    }

    // التأكد من أن تاريخ ووقت الموعد لم يمر بعد، وأنه يقع في المستقبل
    private void validateFutureTime(LocalDateTime time) {
        if (!time.isAfter(LocalDateTime.now())) {
            throw new InvalidRequestException("Appointment time must be in the future");
        }
    }

    // التأكد من أن الطبيب ليس لديه موعد آخر في نفس الوقت، مع تجاهل المواعيد التي تم إلغاؤها
    private void validateDoctorIsFree(Long doctorId, LocalDateTime time) {
        if (appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(
                doctorId, time, AppointmentStatus.CANCELLED)) {
            throw new DuplicateResourceException("Doctor is already booked at this time");
        }
    }

    // البحث عن الموعد باستخدام رقمه، وإذا لم يكن موجوداً يتم إظهار استثناء يفيد بعدم العثور عليه
    private Appointment getAppointmentOrThrow(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment Not Found"));
    }

    // تحويل بيانات الموعد من الكيان المرتبط بقاعدة البيانات إلى كائن الاستجابة الذي يتم إرساله للمستخدم
    private AppointmentResponse convertToResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFullName()
        );
    }
}
