package com.example.backend_fullstack_moviles.usuarios;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Administración de usuarios de Sonido Vivo (solo ADMIN)")
@SecurityRequirement(name = "bearerAuth")
class UsuarioController {
    private final UsuarioService service;

    UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todos los usuarios")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    List<UsuarioResumen> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta un usuario por id")
    @ApiResponse(responseCode = "200", description = "Datos del usuario")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    UsuarioResumen obtener(@PathVariable long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un usuario con el rol indicado")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o contraseña de menos de 12 caracteres")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    UsuarioResumen crear(@Valid @RequestBody Alta datos) {
        return service.crear(datos.nombre(), datos.correo(), datos.password(), datos.rol());
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Modifica nombre y correo de un usuario")
    @ApiResponse(responseCode = "204", description = "Usuario actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    @ApiResponse(responseCode = "409", description = "El correo ya está registrado")
    void modificar(@PathVariable long id, @Valid @RequestBody Modificacion datos) {
        service.modificar(id, datos.nombre(), datos.correo());
    }

    @PutMapping("/{id}/activar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Vuelve a activar un usuario desactivado")
    @ApiResponse(responseCode = "204", description = "Usuario activado")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    void activar(@PathVariable long id) {
        service.activar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactiva un usuario")
    @ApiResponse(responseCode = "204", description = "Usuario desactivado")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    void desactivar(@PathVariable long id) {
        service.desactivar(id);
    }

    @PutMapping("/{id}/rol")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cambia el rol de un usuario", description = "El administrador no puede cambiar su propio rol.")
    @ApiResponse(responseCode = "204", description = "Rol actualizado")
    @ApiResponse(responseCode = "400", description = "Rol inválido")
    @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    @ApiResponse(responseCode = "409", description = "El administrador intentó cambiar su propio rol")
    void cambiarRol(@PathVariable long id, @Parameter(hidden = true) Authentication admin, @Valid @RequestBody CambioRol datos) {
        service.cambiarRol(id, datos.rol(), Long.parseLong(admin.getName()));
    }

    record CambioRol(@NotBlank @Pattern(regexp = "CLIENTE|VENDEDOR|ADMIN") String rol) {
    }

    record Alta(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email @Size(max = 150) String correo,
            @NotBlank @Size(min = 12, max = 128) String password,
            @NotBlank @Pattern(regexp = "CLIENTE|VENDEDOR|ADMIN") String rol) {
    }

    record Modificacion(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email @Size(max = 150) String correo) {
    }
}
