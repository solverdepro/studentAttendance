package com.example.schoolattendancesystem.service;

import com.example.schoolattendancesystem.model.Attendance;
import com.example.schoolattendancesystem.model.User;
import com.example.schoolattendancesystem.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private UserService userService;

    public void markAttendance(Long teacherId, Long studentId, Attendance.AttendanceStatus status) {
        User teacher = userService.getUserById(teacherId);
        if (teacher == null) {
            throw new IllegalArgumentException("Invalid teacher ID: " + teacherId);
        }
        User student = userService.getUserById(studentId);
        if (student == null) {
            throw new IllegalArgumentException("Invalid student ID: " + studentId);
        }
        Attendance attendance = new Attendance();
        attendance.setTeacher(teacher);
        attendance.setStudent(student);
        attendance.setStatus(status);
        attendanceRepository.save(attendance);
    }

    public List<Attendance> getAllAttendanceRecords() {
        return attendanceRepository.findAllByOrderByRecordedAtDesc();
    }
    public List<Attendance> getAttendanceByStudentId(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }
}