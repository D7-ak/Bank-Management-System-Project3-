package com.example.project3.DTOIN;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CustomerDTOIN {
    @NotBlank
    @Size(min = 4, max = 10)
    private String username;
    @NotBlank
    @Size(min = 8, max = 64)
    private String password;
    @NotBlank
    @Size(min = 2, max = 20)
    private String name;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    @Pattern(regexp = "^05[0-9]{8}$", message = "must be a Saudi mobile number like 05XXXXXXXX")
    private String phoneNumber;
}
