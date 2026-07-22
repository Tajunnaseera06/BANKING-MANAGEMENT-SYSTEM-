package com.banking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDTO {

    private Long id;

    private String customerId;

    @NotBlank(message = "{customer.firstName.required}")
    private String firstName;

    @NotBlank(message = "{customer.lastName.required}")
    private String lastName;

    @NotBlank(message = "{customer.phone.required}")
    @Pattern(regexp = "^\\d{10}$", message = "{customer.phone.pattern}")
    private String phone;

    @NotBlank(message = "{customer.address.required}")
    private String address;

    @Valid
    private UserDTO user;

    private Long managedByAdminId;
}
