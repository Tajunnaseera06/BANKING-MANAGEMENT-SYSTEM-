package com.banking.service;

import com.banking.dto.CustomerDTO;

public interface CustomerService {
    CustomerDTO getProfile(String username);
    CustomerDTO createProfile(String username, CustomerDTO customerDTO);
    CustomerDTO updateProfile(String username, CustomerDTO customerDTO);
    void deleteProfile(String username);
}
