package ma.enset.tp05.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class UserDTO {
    private Long id;
    @NotBlank
    private String username;
    private String password;
    @NotBlank
    @Email
    private String email;
    private Set<String> roles;
    private boolean enabled;
}
