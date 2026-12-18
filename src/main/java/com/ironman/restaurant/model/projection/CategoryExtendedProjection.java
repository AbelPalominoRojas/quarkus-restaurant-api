package com.ironman.restaurant.model.projection;

import io.quarkus.runtime.annotations.RegisterForReflection;
import java.time.LocalDateTime;

@RegisterForReflection
public record CategoryExtendedProjection(
    Integer id, String name, String description, LocalDateTime createdAt) {}
