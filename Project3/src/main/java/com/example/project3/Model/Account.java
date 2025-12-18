package com.example.project3.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotEmpty(message = "account number must be filled")
    @Pattern(regexp = "^[a-zA-Z0-9]{4}-[a-zA-Z0-9]{4}-[a-zA-Z0-9]{4}-[a-zA-Z0-9]{4}$")
    @Column(nullable = false)
    private String accountNumber;
    @NotNull(message = "Sorry, the balance can't be empty, please try again")
    @PositiveOrZero(message = "balance must be positive a number")
    @Column(nullable = false)
    private Double balance;
    @Column
    private Boolean isActive;
    @ManyToOne
    private Customer customer;
}
