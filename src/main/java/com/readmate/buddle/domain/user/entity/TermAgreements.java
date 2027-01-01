package com.readmate.buddle.domain.user.entity;

import static com.readmate.buddle.domain.user.exception.UserErrorCode.USER_REQUIRED_TERMS_NOT_AGREED;

import com.readmate.buddle.global.exception.BusinessException;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record TermAgreements(Map<TermType, Boolean> agreedByType) {

  private static final Set<TermType> REQUIRED_TYPES = EnumSet.allOf(TermType.class);

  public TermAgreements {
    agreedByType = Map.copyOf(agreedByType);
  }

  public void validateRequiredTerms() {
    if (isAllAgreed()) {
      return;
    }
    throw new BusinessException(USER_REQUIRED_TERMS_NOT_AGREED);
  }

  public List<UserTermAgreement> toEntities(UserId userId) {
    return REQUIRED_TYPES.stream()
        .map(termType -> UserTermAgreement.create(userId, termType, isAgreed(termType)))
        .toList();
  }

  private boolean isAllAgreed() {
    return REQUIRED_TYPES.stream().allMatch(this::isAgreed);
  }

  private boolean isAgreed(TermType termType) {
    return agreedByType.getOrDefault(termType, false);
  }
}
