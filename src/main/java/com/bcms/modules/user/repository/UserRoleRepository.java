package com.bcms.modules.user.repository;

import com.bcms.modules.user.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, String> {

    @Query("select r.roleName from UserRole ur join Role r on ur.roleId = r.roleId where ur.userId = :uid " +
           "and (ur.effectiveFrom is null or ur.effectiveFrom <= CURRENT_TIMESTAMP) " +
           "and (ur.effectiveTo   is null or ur.effectiveTo   >= CURRENT_TIMESTAMP)")
    List<String> findActiveRolesByUserId(@Param("uid") String userId);

    @Query("select ur from UserRole ur where ur.userId = :uid")
    List<UserRole> findByUserId(@Param("uid") String userId);

    @Query("select distinct ur.userId from UserRole ur join Role r on ur.roleId = r.roleId where r.roleName = :role")
    List<String> findUserIdsByRoleName(@Param("role") String roleName);
}
