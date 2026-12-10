package com.pedrorodrigo.financehub.category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUser_Id(Long userId);

    Optional<Category> findByUser_IdAndNameAndCategoryType(
            Long userId,
            String name,
            CategoryType categoryType
    );

    Optional<Category> findByUser_IdAndId(Long userId, Long categoryId);

    Optional<Category> findByUser_idAndNameAndCategoryType(
            Long userId,
            String name,
            CategoryType categoryType
    );

    List<Category> findByUser_IdAndActiveTrue(Long userId);
    Optional<Category> findByUser_IdAndIdAndActiveTrue(Long userId, Long id);

    boolean existsByUser_IdAndNameAndCategoryType(
            Long userId,
            String name,
            CategoryType categoryType
    );

    boolean existsByUser_IdAndNameAndCategoryTypeAndIdNot(
            Long userId,
            String name,
            CategoryType categoryType,
            Long categoryId
    );
}
