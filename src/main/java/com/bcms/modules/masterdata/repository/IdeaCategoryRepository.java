package com.bcms.modules.masterdata.repository;

import com.bcms.modules.masterdata.entity.IdeaCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IdeaCategoryRepository extends JpaRepository<IdeaCategory, Long> {

    List<IdeaCategory> findByIsActiveTrueOrderByCategoryNameAsc();

    List<IdeaCategory> findAllByOrderByCategoryNameAsc();

    Optional<IdeaCategory> findByCategoryNameIgnoreCase(String name);

    Optional<IdeaCategory> findByCategoryCodeIgnoreCase(String code);

    boolean existsByCategoryNameIgnoreCase(String name);

    boolean existsByCategoryCodeIgnoreCase(String code);
}
