package ru.baskaeva.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class UserCreateDTO {
    private String name;
    private String email;
    private Integer age;
}