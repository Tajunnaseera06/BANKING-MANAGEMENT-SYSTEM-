package com.banking.service;

import com.banking.dto.AdminDTO;
import com.banking.dto.JwtResponse;
import com.banking.dto.LoginRequest;
import com.banking.dto.UserDTO;
import com.banking.entity.Admin;
import com.banking.entity.User;
import com.banking.enums.UserRole;
import com.banking.repository.AdminRepository;
import com.banking.repository.CustomerRepository;
import com.banking.repository.UserRepository;
import com.banking.security.JwtTokenProvider;
import com.banking.service.impl.LoginServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private LoginServiceImpl loginService;

    private User adminUser;
    private User customerUser;
    private Admin adminEntity;
    private AdminDTO adminDTO;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L)
                .username("admin1")
                .password("encoded_pass")
                .email("admin@bank.com")
                .role(UserRole.ADMIN)
                .build();

        customerUser = User.builder()
                .id(2L)
                .username("cust1")
                .password("encoded_pass")
                .email("cust@bank.com")
                .role(UserRole.CUSTOMER)
                .build();

        adminEntity = Admin.builder()
                .id(10L)
                .name("Admin Manager")
                .user(adminUser)
                .build();

        adminDTO = AdminDTO.builder()
                .name("Admin Manager")
                .user(UserDTO.builder()
                        .username("admin1")
                        .password("raw_pass")
                        .email("admin@bank.com")
                        .build())
                .build();
    }

    @Test
    void registerAdmin_Success() {
        when(userRepository.existsByUsername("admin1")).thenReturn(false);
        when(userRepository.existsByEmail("admin@bank.com")).thenReturn(false);
        when(passwordEncoder.encode("raw_pass")).thenReturn("encoded_pass");
        when(adminRepository.save(any(Admin.class))).thenReturn(adminEntity);

        AdminDTO result = loginService.registerAdmin(adminDTO);

        assertNotNull(result);
        assertEquals("Admin Manager", result.getName());
        assertEquals("admin1", result.getUser().getUsername());
        assertEquals(UserRole.ADMIN, result.getUser().getRole());

        verify(adminRepository, times(1)).save(any(Admin.class));
    }

    @Test
    void registerAdmin_UsernameAlreadyExists_ThrowsException() {
        when(userRepository.existsByUsername("admin1")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                loginService.registerAdmin(adminDTO));

        assertEquals("Username already exists", exception.getMessage());
        verify(adminRepository, never()).save(any());
    }

    @Test
    void loginAdmin_Success() {
        LoginRequest request = new LoginRequest("admin1", "raw_pass");
        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(adminUser));
        when(jwtTokenProvider.generateToken(auth)).thenReturn("jwt-token-xyz");

        JwtResponse response = loginService.loginAdmin(request);

        assertNotNull(response);
        assertEquals("jwt-token-xyz", response.getToken());
        assertEquals("admin1", response.getUsername());
        assertEquals("ADMIN", response.getRole());
    }

    @Test
    void loginAdmin_NonAdminRole_ThrowsAccessDeniedException() {
        LoginRequest request = new LoginRequest("cust1", "raw_pass");
        Authentication auth = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(userRepository.findByUsername("cust1")).thenReturn(Optional.of(customerUser));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () ->
                loginService.loginAdmin(request));

        assertTrue(exception.getMessage().contains("User is not an admin"));
        verify(jwtTokenProvider, never()).generateToken(any());
    }
}
