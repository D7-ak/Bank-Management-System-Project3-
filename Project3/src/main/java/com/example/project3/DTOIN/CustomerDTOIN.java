package com.example.project3.DTOIN;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CustomerDTOIN {
    @NotEmpty(message = "username can't be empty")
    @Size(min = 4,max = 10)
    private String username;
    @NotEmpty
    @Size(min = 6)
    private String password;
    @NotEmpty
    @Size(min = 2, max = 20)
    private String name;
    @Email
    private String email;
    @NotEmpty(message = "phone number must be filled")
    @Pattern(regexp = "^05[0-9]{8,}$")
    private String phoneNumber;
}