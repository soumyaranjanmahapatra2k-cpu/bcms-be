package com.bcms.modules.user.repository;

import com.bcms.modules.user.entity.UserDelegation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserDelegationRepository extends JpaRepository<UserDelegation, String> {

    @Query("select d from UserDelegation d where d.delegateUserId = :uid and d.activeFlag = true " +
           "and d.effectiveFrom <= :now and d.effectiveTo >= :now")
    Optional<UserDelegation> findActiveDelegationFor(@Param("uid") String delegateUserId, @Param("now") LocalDateTime now);

    List<UserDelegation> findByDelegatorUserIdOrderByEffectiveFromDesc(String delegatorUserId);
}
