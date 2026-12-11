package com.example.backend_fullstack_moviles.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Autenticación", description = "Registro de clientes e inicio de sesión")
class RegistroController {
    private final RegistroService service;

    RegistroController(RegistroService service) {
        this.service = service;
    }

    @PostMapping("/api/v1/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra una cuenta CLIENTE", description = "El rol lo asigna el servidor; el cuerpo no puede elegirlo.")
    @ApiResponse(responseCode = "201", description = "Cuenta creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o contraseña de menos de 12 caracteres")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    ClienteRegistrado registrar(@Valid @RequestBody Solicitud solicitud) {
        return service.registrar(solicitud.nombre(), solicitud.correo(), solicitud.password());
    }

    record Solicitud(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email @Size(max = 150) String correo,
            @NotBlank @Size(min = 12, max = 128) String password) {
    }
}
