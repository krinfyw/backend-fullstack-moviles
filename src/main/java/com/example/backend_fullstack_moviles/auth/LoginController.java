package com.example.backend_fullstack_moviles.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Autenticación", description = "Registro de clientes e inicio de sesión")
class LoginController {
    private final LoginService service;

    LoginController(LoginService service) {
        this.service = service;
    }

    @PostMapping("/api/v1/auth/login")
    @Operation(summary = "Inicia sesión y devuelve un JWT", description = "El token dura el tiempo indicado en expiraEnSegundos.")
    @ApiResponse(responseCode = "200", description = "Token emitido")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos, o cuenta desactivada")
    LoginService.TokenRespuesta login(@Valid @RequestBody Solicitud solicitud) {
        return service.login(solicitud.correo(), solicitud.password(), solicitud.aplicacion());
    }

    record Solicitud(
            @NotBlank @Email @Size(max = 150) String correo,
            @NotBlank @Size(max = 128) String password,
            @Pattern(regexp = "SONIDO_VIVO|MOVIL") String aplicacion) {
    }
}
