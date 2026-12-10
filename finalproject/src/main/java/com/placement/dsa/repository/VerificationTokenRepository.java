package com.placement.dsa.repository;

import com.placement.dsa.entity.TokenType;
import com.placement.dsa.entity.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findTopByEmailAndTokenTypeAndUsedFalseOrderByCreatedAtDesc(String email, TokenType tokenType);

    Optional<VerificationToken> findTopByEmailAndTokenTypeOrderByCreatedAtDesc(String email, TokenType tokenType);

    Optional<VerificationToken> findByTokenAndTokenTypeAndUsedFalse(String token, TokenType tokenType);

    Optional<VerificationToken> findByTokenHashAndTokenTypeAndUsedFalse(String tokenHash, TokenType tokenType);

    List<VerificationToken> findAllByEmailAndTokenType(String email, TokenType tokenType);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE VerificationToken t SET t.used = true WHERE t.id = :id AND t.used = false")
    int markUsedIfUnused(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE VerificationToken t SET t.used = true WHERE t.email = :email AND t.tokenType = :tokenType AND t.used = false")
    int invalidateAllUnused(@Param("email") String email, @Param("tokenType") TokenType tokenType);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    void deleteAllByEmail(String email);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("DELETE FROM VerificationToken t WHERE LOWER(t.email) = LOWER(:email)")
    void deleteAllByEmailIgnoreCase(@Param("email") String email);
}
