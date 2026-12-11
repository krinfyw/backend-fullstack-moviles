package com.example.backend_fullstack_moviles.usuarios;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/v1/perfil")
@Tag(name = "Perfil", description = "Datos de la cuenta que inició sesión (cualquier rol)")
@SecurityRequirement(name = "bearerAuth")
class PerfilController {
    private final UsuarioService service;
    PerfilController(UsuarioService service) {
        this.service = service;
    }
    @GetMapping
    @Operation(summary = "Consulta los datos propios")
    @ApiResponse(responseCode = "200", description = "Datos de la cuenta")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    UsuarioResumen ver(@Parameter(hidden = true) Authentication usuario) {
        return service.obtener(Long.parseLong(usuario.getName()));
    }
    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifica el nombre y el correo propios", description = "No permite cambiar el rol.")
    @ApiResponse(responseCode = "204", description = "Datos actualizados")
    @ApiResponse(responseCode = "400", description = "Nombre o correo inválidos")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    void modificar(@Parameter(hidden = true) Authentication usuario, @Valid @RequestBody DatosPerfil datos) {
        service.modificar(Long.parseLong(usuario.getName()), datos.nombre(), datos.correo());
    }
    record DatosPerfil(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email @Size(max = 150) String correo) {
    }
}
