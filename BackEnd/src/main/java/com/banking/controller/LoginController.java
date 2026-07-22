package com.banking.controller;

import com.banking.dto.AdminDTO;
import com.banking.dto.CustomerDTO;
import com.banking.dto.JwtResponse;
import com.banking.dto.LoginRequest;
import com.banking.service.LoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for user sign-in and registration")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and return JWT token")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse response = loginService.login(loginRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/login")
    @Operation(summary = "Authenticate admin user and return JWT token")
    public ResponseEntity<JwtResponse> loginAdmin(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse response = loginService.loginAdmin(loginRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register-customer")
    @Operation(summary = "Self-registration for new customers")
    public ResponseEntity<CustomerDTO> registerCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO registered = loginService.registerCustomer(customerDTO);
        return new ResponseEntity<>(registered, HttpStatus.CREATED);
    }

    @PostMapping("/register-admin")
    @Operation(summary = "Self-registration for new admin users")
    public ResponseEntity<AdminDTO> registerAdmin(@Valid @RequestBody AdminDTO adminDTO) {
        AdminDTO registered = loginService.registerAdmin(adminDTO);
        return new ResponseEntity<>(registered, HttpStatus.CREATED);
    }
}
