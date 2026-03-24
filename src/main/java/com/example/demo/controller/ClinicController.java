package com.example.demo.controller;

import com.example.demo.model.Appointment;
import com.example.demo.model.Doctor;
import com.example.demo.model.Patient;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.RoleRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ClinicController {

    private final DoctorRepository doctorRepo;
    private final DepartmentRepository departmentRepo;
    private final PatientRepository patientRepo;
    private final AppointmentRepository appointmentRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;

    public ClinicController(DoctorRepository doctorRepo,
                            DepartmentRepository departmentRepo,
                            PatientRepository patientRepo,
                            AppointmentRepository appointmentRepo,
                            RoleRepository roleRepo,
                            PasswordEncoder passwordEncoder) {
        this.doctorRepo = doctorRepo;
        this.departmentRepo = departmentRepo;
        this.patientRepo = patientRepo;
        this.appointmentRepo = appointmentRepo;
        this.roleRepo = roleRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping({"/", "/doctors"})
    public String listDoctors(@RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "search", required = false) String search,
                              Model model) {
        int pageSize = 5;
        org.springframework.data.domain.Page<Doctor> doctorPage;
        
        if (search != null && !search.trim().isEmpty()) {
            doctorPage = doctorRepo.findByNameContainingIgnoreCase(search.trim(), org.springframework.data.domain.PageRequest.of(page, pageSize));
            model.addAttribute("search", search);
        } else {
            doctorPage = doctorRepo.findAll(org.springframework.data.domain.PageRequest.of(page, pageSize));
        }
        
        model.addAttribute("doctors", doctorPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", doctorPage.getTotalPages());
        return "doctors";
    }

    @GetMapping({"/admin", "/admin/"})
    public String adminIndex() {
        return "redirect:/admin/doctors";
    }

    @GetMapping({"/patient", "/patient/"})
    public String patientIndex() {
        return "redirect:/appointments";
    }

    @GetMapping("/admin/doctors")
    public String adminListDoctors(@RequestParam(value = "page", defaultValue = "0") int page, Model model) {
        int pageSize = 5;
        org.springframework.data.domain.Page<Doctor> doctorPage = doctorRepo.findAll(org.springframework.data.domain.PageRequest.of(page, pageSize));
        model.addAttribute("doctors", doctorPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", doctorPage.getTotalPages());
        return "admin-doctors";
    }

    @GetMapping("/admin/doctors/new")
    public String adminNewDoctor(Model model) {
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("departments", departmentRepo.findAll());
        return "admin-doctor-form";
    }

    @PostMapping("/admin/doctors")
    public String adminCreateDoctor(@ModelAttribute Doctor doctor, @RequestParam("department.id") Long departmentId) {
        departmentRepo.findById(departmentId).ifPresent(doctor::setDepartment);
        doctorRepo.save(doctor);
        return "redirect:/admin/doctors";
    }

    @GetMapping("/admin/doctors/edit/{id}")
    public String adminEditDoctor(@PathVariable Long id, Model model) {
        Doctor doctor = doctorRepo.findById(id).orElseThrow();
        model.addAttribute("doctor", doctor);
        model.addAttribute("departments", departmentRepo.findAll());
        return "admin-doctor-form";
    }

    @PostMapping("/admin/doctors/update/{id}")
    public String adminUpdateDoctor(@PathVariable Long id, @ModelAttribute Doctor doctorForm, @RequestParam("department.id") Long departmentId) {
        Doctor doc = doctorRepo.findById(id).orElseThrow();
        doc.setName(doctorForm.getName());
        doc.setSpecialty(doctorForm.getSpecialty());
        doc.setImage(doctorForm.getImage());
        departmentRepo.findById(departmentId).ifPresent(doc::setDepartment);
        doctorRepo.save(doc);
        return "redirect:/admin/doctors";
    }

    @PostMapping("/admin/doctors/delete/{id}")
    public String adminDeleteDoctor(@PathVariable Long id) {
        doctorRepo.deleteById(id);
        return "redirect:/admin/doctors";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("patient") Patient patient, Model model) {
        if (patient.getUsername()==null || patient.getUsername().isBlank() || patient.getPassword()==null || patient.getPassword().isBlank() || patient.getEmail()==null || patient.getEmail().isBlank()) {
            model.addAttribute("error", "Vui lòng điền đầy đủ thông tin");
            return "register";
        }

        if (patientRepo.findByUsername(patient.getUsername()).isPresent()) {
            model.addAttribute("error", "Tên người dùng đã tồn tại");
            return "register";
        }

        patient.setPassword(passwordEncoder.encode(patient.getPassword()));
        patient.getRoles().clear();
        roleRepo.findByName("PATIENT").ifPresent(patient.getRoles()::add);
        patientRepo.save(patient);
        return "redirect:/login";
    }

    @GetMapping("/appointments/form")
    public String appointmentForm(@RequestParam("doctorId") Long doctorId, Model model) {
        Doctor doctor = doctorRepo.findById(doctorId).orElseThrow();
        model.addAttribute("doctor", doctor);
        return "appointment-form";
    }

    @PostMapping("/appointments/book")
    public String bookAppointment(@RequestParam("doctorId") Long doctorId,
                                  @RequestParam("appointmentDate") String appointmentDate, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Patient patient = patientRepo.findByUsername(username).orElseThrow();
        Doctor doctor = doctorRepo.findById(doctorId).orElseThrow();

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(LocalDateTime.parse(appointmentDate))
                .build();
        appointmentRepo.save(appointment);

        return "redirect:/appointments";
    }

    @GetMapping("/appointments")
    public String myAppointments(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Patient patient = patientRepo.findByUsername(username).orElseThrow();

        model.addAttribute("appointments", appointmentRepo.findByPatient(patient));
        return "appointments";
    }
}
