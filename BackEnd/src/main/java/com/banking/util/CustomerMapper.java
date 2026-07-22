package com.banking.util;

import com.banking.dto.CustomerDTO;
import com.banking.entity.Customer;

public class CustomerMapper {

    public static CustomerDTO toDTO(Customer customer) {
        if (customer == null) {
            return null;
        }
        return CustomerDTO.builder()
                .id(customer.getId())
                .customerId(customer.getCustomerId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .user(UserMapper.toDTO(customer.getUser()))
                .managedByAdminId(customer.getManagedByAdmin() != null ? customer.getManagedByAdmin().getId() : null)
                .build();
    }

    public static Customer toEntity(CustomerDTO dto) {
        if (dto == null) {
            return null;
        }
        return Customer.builder()
                .id(dto.getId())
                .customerId(dto.getCustomerId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .user(UserMapper.toEntity(dto.getUser()))
                .build();
    }
}
