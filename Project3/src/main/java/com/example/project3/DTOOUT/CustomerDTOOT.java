package com.example.project3.DTOOUT;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CustomerDTOOT {
    private String username;
    private String name;
    private String email;
    private String role;
    private String phoneNumber;
}
