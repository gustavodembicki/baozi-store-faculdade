package com.baozi.store.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record ClienteRequest(@NotBlank String nome, LocalDate clienteDesde) {
}
