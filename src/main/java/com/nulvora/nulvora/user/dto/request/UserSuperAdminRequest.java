package com.nulvora.nulvora.user.dto.request;

import com.nulvora.nulvora.user.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserSuperAdminRequest(
        @NotBlank(message = "Nome obrigatório")
        @Size(min = 2, max = 40, message = "Nome deve ter entre 2 e 40 caracteres")
        String name,

        @NotBlank(message = "Email obrigatório")
        @Email(message = "Email inválido")
        @Size(max = 100, message = "Email muito longo")
        String email,

        @NotBlank(message = "Senha obrigatória")
        @Size(min = 8, max = 64, message = "Senha deve ter entre 8 e 64 caracteres")
        String password,

        UserRole role

) {
}
