package com.example.project3.DTOIN;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmployeeDTOIN {
    @NotEmpty
    private String username;
    @NotEmpty
    private String password;
    @NotEmpty
    private String name;
    @Email
    private String email;
    @NotEmpty
    private String position;
    @NotNull
    @PositiveOrZero(message = "salary must be Positive Or Zero")
    private Double salary;
}