package com.banking.service.impl;

import com.banking.dto.AdminDTO;
import com.banking.dto.CustomerDTO;
import com.banking.dto.JwtResponse;
import com.banking.dto.LoginRequest;
import com.banking.entity.Admin;
import com.banking.entity.Customer;
import com.banking.entity.User;
import com.banking.enums.UserRole;
import com.banking.repository.AdminRepository;
import com.banking.repository.CustomerRepository;
import com.banking.repository.UserRepository;
import com.banking.security.JwtTokenProvider;
import com.banking.service.LoginService;
import com.banking.util.AdminMapper;
import com.banking.util.CustomerMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginServiceImpl implements LoginService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginServiceImpl(AuthenticationManager authenticationManager,
                            JwtTokenProvider jwtTokenProvider,
                            UserRepository userRepository,
                            CustomerRepository customerRepository,
                            AdminRepository adminRepository,
                            PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public JwtResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenProvider.generateToken(authentication);

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return JwtResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    @Override
    public JwtResponse loginAdmin(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("Access denied: User is not an admin");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenProvider.generateToken(authentication);

        return JwtResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    @Override
    @Transactional
    public CustomerDTO registerCustomer(CustomerDTO customerDTO) {
        if (userRepository.existsByUsername(customerDTO.getUser().getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(customerDTO.getUser().getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(customerDTO.getUser().getUsername())
                .password(passwordEncoder.encode(customerDTO.getUser().getPassword()))
                .email(customerDTO.getUser().getEmail())
                .role(UserRole.CUSTOMER)
                .build();

        String uniqueCustomerId = "CUST" + String.format("%06d", (int) (Math.random() * 1000000));
        while (customerRepository.existsByCustomerId(uniqueCustomerId)) {
            uniqueCustomerId = "CUST" + String.format("%06d", (int) (Math.random() * 1000000));
        }

        Customer customer = Customer.builder()
                .customerId(uniqueCustomerId)
                .firstName(customerDTO.getFirstName())
                .lastName(customerDTO.getLastName())
                .phone(customerDTO.getPhone())
                .address(customerDTO.getAddress())
                .user(user)
                .build();

        Customer savedCustomer = customerRepository.save(customer);
        return CustomerMapper.toDTO(savedCustomer);
    }

    @Override
    @Transactional
    public AdminDTO registerAdmin(AdminDTO adminDTO) {
        if (userRepository.existsByUsername(adminDTO.getUser().getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(adminDTO.getUser().getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(adminDTO.getUser().getUsername())
                .password(passwordEncoder.encode(adminDTO.getUser().getPassword()))
                .email(adminDTO.getUser().getEmail())
                .role(UserRole.ADMIN)
                .build();

        Admin admin = Admin.builder()
                .name(adminDTO.getName())
                .user(user)
                .build();

        Admin savedAdmin = adminRepository.save(admin);
        return AdminMapper.toDTO(savedAdmin);
    }
}
