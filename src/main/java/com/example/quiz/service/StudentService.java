package com.example.quiz.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.quiz.dto.StudentRequestDTO;
import com.example.quiz.dto.StudentResponseDTO;
import com.example.quiz.entity.Student;
import com.example.quiz.repository.StudentRepository;
import com.example.quiz.dto.LoginRequestDTO;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public StudentResponseDTO registerStudent(StudentRequestDTO request) {

        Student student = new Student();

        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setRole("STUDENT");

        // Hash the password before saving
        student.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        Student savedStudent = studentRepository.save(student);

        return new StudentResponseDTO(
                savedStudent.getId(),
                savedStudent.getName(),
                savedStudent.getEmail()
        );
        
    }
        
    public Student loginStudent(LoginRequestDTO request) {

        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    System.out.println("Login failed: Email not found - " + request.getEmail());
                    return new RuntimeException("Invalid email or password");
                });

        if (!passwordEncoder.matches(
                request.getPassword(),
                student.getPassword())) {

            System.out.println("Login failed: Incorrect password");

            throw new RuntimeException("Invalid email or password");
        }

        System.out.println("Login successful: " + student.getEmail());

        return student;
    }
    public Student getStudentByEmail(String email) {

        return studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));
    }
    public List<StudentResponseDTO> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(student -> new StudentResponseDTO(
                        student.getId(),
                        student.getName(),
                        student.getEmail()
                ))
                .toList();
    }
    
}