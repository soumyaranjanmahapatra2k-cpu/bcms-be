package com.bcms.modules.masterdata.repository;

import com.bcms.modules.masterdata.entity.StatusMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StatusMasterRepository extends JpaRepository<StatusMaster, String> {
    Optional<StatusMaster> findByStatusCode(String code);
    List<StatusMaster> findAllByOrderByDisplayOrderAsc();
}
