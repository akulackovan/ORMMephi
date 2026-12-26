package org.orm_project.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.ProfileRequest;
import org.orm_project.dto.response.ProfileResponse;
import org.orm_project.service.ProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Tag(name = "Профили", description = "Управление профилями пользователей")
public class ProfileController {
    private final ProfileService profileService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать профиль", description = "Создает профиль для существующего пользователя")
    public ProfileResponse createProfile(@Valid @RequestBody ProfileRequest request) {
        return profileService.createProfile(request);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Получить профиль пользователя", description = "Возвращает профиль по ID пользователя")
    public ProfileResponse getProfileByUserId(@PathVariable Long userId) {
        return profileService.getProfileByUserId(userId);
    }

    @PutMapping("/user/{userId}")
    @Operation(summary = "Обновить профиль", description = "Обновляет биографию и аватар профиля по его ID")
    public ProfileResponse updateProfile(@PathVariable Long id, @Valid @RequestBody ProfileRequest request) {
        return profileService.updateProfile(id, request);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/user/{id}")
    @Operation(summary = "Удалить профиль", description = "Удаляет профиль пользователя по его ID")
    public void deleteUser(@PathVariable Long id) {
        profileService.deleteProfile(id);
    }
}
