package com.example.project3.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Employee {
    @Id
    private Integer id;
    @NotEmpty(message = "Sorry, the position can't be empty, please try again")
    @Column
    private String position;
    @NotNull(message = "Sorry, the salary can't be empty, please try again")
    @PositiveOrZero(message = "Sorry, the salary can't be negative, please try again")
    @Column(precision = 19, scale = 2)
    private BigDecimal salary;
    @OneToOne
    @MapsId
    private User user;
}
