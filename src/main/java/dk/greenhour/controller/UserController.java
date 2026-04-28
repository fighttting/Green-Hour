package dk.greenhour.controller;

import dk.greenhour.domain.user.User;
import dk.greenhour.dto.user.UserDTO;
import dk.greenhour.mapper.UserMapper;
import dk.greenhour.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Users", description = "Account creation, profile management and account deletion")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @Operation(summary = "Register a new user account")
    @PostMapping
    public ResponseEntity<UserDTO.Response> createUser(
            @Valid @RequestBody UserDTO.CreateRequest request) {
        User user = userMapper.toEntity(request);
        // TODO: hash password in auth milestone – stored plain-text for now
        user.setPasswordHash(request.password());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userMapper.toResponse(userService.createUser(user)));
    }

    @Operation(summary = "Get user profile by ID")
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO.Response> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userMapper.toResponse(userService.getById(id)));
    }

    @Operation(summary = "Update user profile (partial update)")
    @PatchMapping("/{id}")
    public ResponseEntity<UserDTO.Response> updateUser(
            @PathVariable Long id,
            @RequestBody UserDTO.UpdateRequest request) {
        User user = userService.getById(id);
        userMapper.applyUpdate(request, user);
        return ResponseEntity.ok(userMapper.toResponse(userService.save(user)));
    }

    @Operation(summary = "Change password")
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody UserDTO.PasswordUpdateRequest request) {
        // TODO: hash before storing in auth milestone
        userService.updatePassword(id, request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Permanently delete account and all personal data")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
