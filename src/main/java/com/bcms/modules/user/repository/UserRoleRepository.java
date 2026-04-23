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

    /** Active users with the given role AND department. Scoped lookup for hierarchical workflows. */
    @Query("select distinct ur.userId from UserRole ur " +
           "join Role r on ur.roleId = r.roleId " +
           "join User u on u.userId = ur.userId " +
           "where r.roleName = :role and u.departmentId = :deptId and u.status = 'ACTIVE'")
    List<String> findActiveUserIdsByRoleAndDepartment(@Param("role") String roleName, @Param("deptId") Long deptId);

    /** Active users with the given role AND business unit. */
    @Query("select distinct ur.userId from UserRole ur " +
           "join Role r on ur.roleId = r.roleId " +
           "join User u on u.userId = ur.userId " +
           "where r.roleName = :role and u.businessUnitId = :buId and u.status = 'ACTIVE'")
    List<String> findActiveUserIdsByRoleAndBusinessUnit(@Param("role") String roleName, @Param("buId") Long buId);

    /** Active users with the given role globally. */
    @Query("select distinct ur.userId from UserRole ur " +
           "join Role r on ur.roleId = r.roleId " +
           "join User u on u.userId = ur.userId " +
           "where r.roleName = :role and u.status = 'ACTIVE'")
    List<String> findActiveUserIdsByRole(@Param("role") String roleName);
}
