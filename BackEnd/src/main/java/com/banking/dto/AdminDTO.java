package com.banking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDTO {

    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @Valid
    private UserDTO user;
}
