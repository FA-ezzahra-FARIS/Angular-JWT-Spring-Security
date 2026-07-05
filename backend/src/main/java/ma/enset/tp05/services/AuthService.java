package ma.enset.tp05.services;

import lombok.RequiredArgsConstructor;
import ma.enset.tp05.dtos.AuthResponse;
import ma.enset.tp05.dtos.ChangePasswordRequest;
import ma.enset.tp05.dtos.LoginRequest;
import ma.enset.tp05.dtos.UserDTO;
import ma.enset.tp05.entities.AppUser;
import ma.enset.tp05.entities.Role;
import ma.enset.tp05.enums.RoleName;
import ma.enset.tp05.exceptions.BusinessException;
import ma.enset.tp05.exceptions.ResourceNotFoundException;
import ma.enset.tp05.mappers.BankingMapper;
import ma.enset.tp05.repositories.AppUserRepository;
import ma.enset.tp05.repositories.RoleRepository;
import ma.enset.tp05.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final BankingMapper mapper;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        String token = jwtService.generateToken(
                org.springframework.security.core.userdetails.User.builder()
                        .username(user.getUsername())
                        .password(user.getPassword())
                        .authorities(user.getRoles().stream()
                                .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + r.getName()))
                                .collect(Collectors.toSet()))
                        .build()
        );
        Set<String> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toSet());
        return new AuthResponse(token, user.getUsername(), roles);
    }

    public void changePassword(ChangePasswordRequest request) {
        String username = getCurrentUsername();
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Mot de passe actuel incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        appUserRepository.save(user);
    }

    public List<UserDTO> findAllUsers() {
        return appUserRepository.findAll().stream().map(mapper::toUserDTO).toList();
    }

    public UserDTO createUser(UserDTO dto) {
        if (appUserRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("Nom d'utilisateur deja utilise");
        }
        if (appUserRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email deja utilise");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 4) {
            throw new BusinessException("Mot de passe requis (min 4 caracteres)");
        }
        AppUser user = AppUser.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .enabled(dto.isEnabled())
                .roles(resolveRoles(dto.getRoles()))
                .build();
        return mapper.toUserDTO(appUserRepository.save(user));
    }

    public UserDTO updateUser(Long id, UserDTO dto) {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable: " + id));
        user.setEmail(dto.getEmail());
        user.setEnabled(dto.isEnabled());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getRoles() != null) {
            user.setRoles(resolveRoles(dto.getRoles()));
        }
        return mapper.toUserDTO(appUserRepository.save(user));
    }

    public void deleteUser(Long id) {
        appUserRepository.deleteById(id);
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        Set<Role> roles = new HashSet<>();
        if (roleNames == null || roleNames.isEmpty()) {
            roleRepository.findByName(RoleName.USER.name()).ifPresent(roles::add);
            return roles;
        }
        for (String roleName : roleNames) {
            Role role = roleRepository.findByName(roleName.toUpperCase())
                    .orElseThrow(() -> new BusinessException("Role inconnu: " + roleName));
            roles.add(role);
        }
        return roles;
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new BusinessException("Utilisateur non authentifie");
        }
        return authentication.getName();
    }
}
