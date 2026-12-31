package com.readmate.buddle.global.security.oauth;

import static com.readmate.buddle.domain.auth.exception.AuthErrorCode.AUTH_INVALID_REDIRECT_URI;

import com.readmate.buddle.global.exception.BusinessException;
import java.util.List;

public class RedirectUriPolicy {

  private final RedirectUri defaultUri;
  private final List<String> allowedUris;

  public RedirectUriPolicy(RedirectUri defaultUri, List<String> allowedUris) {
    this.defaultUri = defaultUri;
    this.allowedUris = List.copyOf(allowedUris);
  }

  public RedirectUri resolve(String requestedUri) {
    if (requestedUri == null || requestedUri.isBlank()) {
      return defaultUri;
    }
    if (allowedUris.contains(requestedUri)) {
      return new RedirectUri(requestedUri);
    }
    throw new BusinessException(AUTH_INVALID_REDIRECT_URI);
  }
}
