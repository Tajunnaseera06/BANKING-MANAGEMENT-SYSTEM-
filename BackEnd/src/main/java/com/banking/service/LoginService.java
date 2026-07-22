package com.banking.service;

import com.banking.dto.AdminDTO;
import com.banking.dto.CustomerDTO;
import com.banking.dto.JwtResponse;
import com.banking.dto.LoginRequest;

public interface LoginService {
    JwtResponse login(LoginRequest request);
    JwtResponse loginAdmin(LoginRequest request);
    CustomerDTO registerCustomer(CustomerDTO customerDTO);
    AdminDTO registerAdmin(AdminDTO adminDTO);
}
