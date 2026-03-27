package com.example.schoolattendancesystem.controller;

import com.example.schoolattendancesystem.model.User;
import com.example.schoolattendancesystem.service.AttendanceService;
import com.example.schoolattendancesystem.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/students")
public class StudentController {
     private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

    @Autowired
    private UserService userService;
    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/list")
    public String listStudents(Model model) {
        model.addAttribute("students", userService.getAllStudents());
        return "student/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("student", new User());
        return "student/add";
    }

    @PostMapping("/add")
    public String addStudent(@ModelAttribute("student") User student, Model model) {
        student.setRole("STUDENT");
        try {
            userService.registerUser(student);
            return "redirect:/students/list";
        } catch (Exception e) {
            model.addAttribute("error", "Error adding student: " + e.getMessage());
            return "student/add";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        User student = userService.getUserById(id);
        if (student == null) {
            model.addAttribute("error", "Invalid student ID: " + id);
            return "student/list";
        }
        model.addAttribute("student", student);
        return "student/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateStudent(@PathVariable("id") Long id,
                                @ModelAttribute("student") User student,
                                Model model) {
        User existingUser = userService.getUserById(id);
        if (existingUser == null) {
            model.addAttribute("error", "Invalid student ID: " + id);
            return "student/edit";
        }
        try {
            student.setId(id);
            if (student.getRole() == null || student.getRole().isEmpty()) {
                student.setRole("STUDENT");
            }
            if (student.getPassword() == null || student.getPassword().isEmpty()) {
                student.setPassword(existingUser.getPassword());
            }
            userService.updateUser(student);
            return "redirect:/students/list";
        } catch (Exception e) {
            model.addAttribute("error", "Error updating student: " + e.getMessage());
            return "student/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.getUserById(id);
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "User with ID " + id + " not found.");
                return "redirect:/students/list";
            }
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "Student deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting student: " + e.getMessage());
        }
        return "redirect:/students/list";
    }


    @GetMapping("/view/{id}")
    public String viewStudent(@PathVariable("id") Long id, Model model) {
        User student = userService.getUserById(id);
        if (student == null) {
            model.addAttribute("error", "Invalid student ID: " + id);
            return "student/list";
        }
        model.addAttribute("student", student);
        model.addAttribute("attendanceRecords", attendanceService.getAttendanceByStudentId(id));
        return "student/view";
    }
}