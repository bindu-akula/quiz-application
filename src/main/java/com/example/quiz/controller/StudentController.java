package com.example.quiz.controller;

import java.util.List;




import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.quiz.dto.StudentRequestDTO;
import com.example.quiz.dto.StudentResponseDTO;
import com.example.quiz.entity.Student;
import com.example.quiz.service.StudentService;
import com.example.quiz.dto.LoginRequestDTO;
import com.example.quiz.dto.LoginResponseDTO;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;



import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;


@RestController
@RequestMapping("/students")
public class StudentController {
	
	private final AuthenticationManager authenticationManager;

	private final SecurityContextRepository securityContextRepository;
	
	private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

    private final StudentService studentService;

    public StudentController(
            StudentService studentService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            SessionAuthenticationStrategy sessionAuthenticationStrategy) {

        this.studentService = studentService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
    }

    @PostMapping("/register")
    public StudentResponseDTO registerStudent(
            @Valid @RequestBody StudentRequestDTO studentRequestDTO) {

        return studentService.registerStudent(studentRequestDTO);
    }



@PostMapping("/student-login")
public LoginResponseDTO studentLogin(
        @Valid @RequestBody LoginRequestDTO request,
        HttpServletRequest httpRequest,
        HttpServletResponse httpResponse) {

    return authenticateAndLogin(
            request, "STUDENT", httpRequest, httpResponse);
}

@PostMapping("/admin-login")
public LoginResponseDTO adminLogin(
        @Valid @RequestBody LoginRequestDTO request,
        HttpServletRequest httpRequest,
        HttpServletResponse httpResponse) {

    return authenticateAndLogin(
            request, "ADMIN", httpRequest, httpResponse);
}

private LoginResponseDTO authenticateAndLogin(
        LoginRequestDTO request,
        String requiredRole,
        HttpServletRequest httpRequest,
        HttpServletResponse httpResponse) {

    Authentication authentication =
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()));

    Student student =
            studentService.getStudentByEmail(request.getEmail());

    if (!requiredRole.equals(student.getRole())) {
        throw new org.springframework.security.access.AccessDeniedException(
                "Access denied! " + requiredRole + " account required.");
    }
    
    sessionAuthenticationStrategy.onAuthentication(
            authentication, httpRequest, httpResponse);

    SecurityContext context =
            SecurityContextHolder.createEmptyContext();

    context.setAuthentication(authentication);
    SecurityContextHolder.setContext(context);

    securityContextRepository.saveContext(
            context, httpRequest, httpResponse);

    return new LoginResponseDTO(
            "LOGIN SUCCESSFUL",
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getRole());
}


    @GetMapping
    public List<StudentResponseDTO> getAllStudents() {
        return studentService.getAllStudents();
    }
    
    @PostMapping("/logout")
    public String logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) {

        new SecurityContextLogoutHandler()
                .logout(request, response, authentication);

        return "Logged out successfully";
    }
}