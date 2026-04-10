package com.mrp.executor.application.job;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateJobCommand(
    @NotBlank(message = "Nome é obrigatório")
    String name,
    
    @NotBlank(message = "Tipo é obrigatório")
    String type,
    
    @NotNull(message = "Prioridade é obrigatória")
    @Positive(message = "Prioridade deve ser um número positivo")
    Integer priority
) {
}
