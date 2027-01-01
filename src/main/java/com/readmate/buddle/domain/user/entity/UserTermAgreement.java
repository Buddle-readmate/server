package com.readmate.buddle.domain.user.entity;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

import com.readmate.buddle.global.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
    name = "user_term_agreements",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_user_term_agreements_user_id_term_type",
            columnNames = {"user_id", "term_type"}))
@NoArgsConstructor(access = PROTECTED)
public class UserTermAgreement extends BaseEntity {

  @Id
  @GeneratedValue(strategy = IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Enumerated(STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(name = "term_type", nullable = false, length = 20)
  private TermType termType;

  @Column(name = "agreed", nullable = false)
  private boolean agreed;

  private UserTermAgreement(Long userId, TermType termType, boolean agreed) {
    this.userId = userId;
    this.termType = termType;
    this.agreed = agreed;
  }

  public static UserTermAgreement create(UserId userId, TermType termType, boolean agreed) {
    return new UserTermAgreement(userId.value(), termType, agreed);
  }
}
