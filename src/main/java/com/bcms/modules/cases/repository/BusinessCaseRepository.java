package com.bcms.modules.cases.repository;

import com.bcms.modules.cases.entity.BusinessCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BusinessCaseRepository extends JpaRepository<BusinessCase, String> {

    Optional<BusinessCase> findByCaseReferenceNo(String ref);

    @Query("select c from BusinessCase c where " +
           "(:requestor is null or c.requestorUserId = :requestor) and " +
           "(:status is null or c.statusCode = :status) and " +
           "(:q is null or lower(c.title) like lower(concat('%',:q,'%')) " +
           "  or lower(c.caseReferenceNo) like lower(concat('%',:q,'%')) " +
           "  or lower(c.summary) like lower(concat('%',:q,'%')))")
    Page<BusinessCase> search(@Param("requestor") String requestorUserId,
                              @Param("status") String status,
                              @Param("q") String q,
                              Pageable pageable);

    @Query("select c from BusinessCase c where c.statusCode in :statuses and " +
           "(c.currentOwnerUserId = :userId or c.currentOwnerUserId is null)")
    Page<BusinessCase> findQueueForUser(@Param("statuses") List<String> statuses,
                                        @Param("userId") String userId,
                                        Pageable pageable);

    @Query("select count(c) from BusinessCase c where c.statusCode = :status")
    long countByStatus(@Param("status") String status);

    @Query("select count(c) from BusinessCase c where c.requestorUserId = :uid")
    long countByRequestor(@Param("uid") String uid);

    @Query("select c from BusinessCase c where c.contentHash = :hash and c.requestorUserId = :uid")
    List<BusinessCase> findDuplicates(@Param("hash") String hash, @Param("uid") String uid);

    /** Active (non-terminal) cases with an SLA deadline — used by the SLA scheduler. */
    @Query("select c from BusinessCase c where c.slaDueOn is not null and " +
           "c.statusCode in ('UNDER_REVIEW','PENDING_APPROVAL','ESCALATED')")
    List<BusinessCase> findActiveWithSla();
}
