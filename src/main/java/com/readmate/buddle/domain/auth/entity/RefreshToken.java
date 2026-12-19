package com.readmate.buddle.domain.auth.entity;

import java.util.UUID;

public record RefreshToken(String token) {

  public static RefreshToken generate() {
    UUID randomValue = UUID.randomUUID();
    return new RefreshToken(randomValue.toString());
  }
}
