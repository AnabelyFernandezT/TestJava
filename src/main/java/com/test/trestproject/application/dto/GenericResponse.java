package com.test.trestproject.application.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenericResponse {
    private String message;
    private Boolean success;
}
