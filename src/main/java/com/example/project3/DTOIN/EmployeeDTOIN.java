package com.example.project3.DTOIN;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class EmployeeDTOIN {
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
    private String position;
    @NotNull
    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    private BigDecimal salary;
}
