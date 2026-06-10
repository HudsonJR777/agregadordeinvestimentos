package tech.hx.agregadordeinvestimentos.dto;

import java.util.UUID;

public record UserResponseDto(UUID userId,
                              String username,
                              String email) {}
