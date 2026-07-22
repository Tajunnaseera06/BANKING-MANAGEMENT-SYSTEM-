package com.banking.service.impl;

import com.banking.dto.CustomerDTO;
import com.banking.entity.Customer;
import com.banking.entity.User;
import com.banking.exception.CustomerNotFoundException;
import com.banking.repository.CustomerRepository;
import com.banking.repository.UserRepository;
import com.banking.service.CustomerService;
import com.banking.util.CustomerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository, UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    @Override
    public CustomerDTO getProfile(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new CustomerNotFoundException("Customer profile not found for user: " + username));
        return CustomerMapper.toDTO(customer);
    }

    @Override
    @Transactional
    public CustomerDTO createProfile(String username, CustomerDTO customerDTO) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        if (customerRepository.findByUserUsername(username).isPresent()) {
            throw new RuntimeException("Customer profile already exists for user: " + username);
        }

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

        Customer saved = customerRepository.save(customer);
        return CustomerMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public CustomerDTO updateProfile(String username, CustomerDTO customerDTO) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new CustomerNotFoundException("Customer profile not found for user: " + username));

        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setPhone(customerDTO.getPhone());
        customer.setAddress(customerDTO.getAddress());

        User user = customer.getUser();
        if (customerDTO.getUser() != null && customerDTO.getUser().getEmail() != null) {
            user.setEmail(customerDTO.getUser().getEmail());
        }
        userRepository.save(user);

        Customer saved = customerRepository.save(customer);
        return CustomerMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public void deleteProfile(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new CustomerNotFoundException("Customer profile not found for user: " + username));
        customerRepository.delete(customer);
    }
}
