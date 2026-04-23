package com.bcms.modules.user.repository;

import com.bcms.modules.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmailIgnoreCase(String email);

    @Query("select u from User u where (:q is null or lower(u.fullName) like lower(concat('%',:q,'%')) " +
           "or lower(u.email) like lower(concat('%',:q,'%'))) " +
           "and (:status is null or u.status = :status)")
    Page<User> search(@Param("q") String q, @Param("status") String status, Pageable pageable);

    @Query("select u from User u where u.userId in :ids")
    List<User> findAllByIdIn(@Param("ids") List<String> ids);

    /** Manager user id for a given user (nullable). */
    @Query("select u.managerUserId from User u where u.userId = :uid")
    Optional<String> findManagerUserIdByUserId(@Param("uid") String userId);

    /** Active users flagged as department head in the given department. */
    @Query("select u.userId from User u where u.departmentId = :deptId and u.departmentHead = true and u.status = 'ACTIVE'")
    List<String> findDepartmentHeadUserIds(@Param("deptId") Long departmentId);
}
