package com.taskflow.taskservice.repository;

import com.taskflow.taskservice.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TacheRepository extends JpaRepository<Tache, Long> {
    List<Tache> findByUsername(String username);
    Optional<Tache> findByIdAndUsername(Long id, String username);
    void deleteByUsername(String username);
    @Modifying
    @Query("UPDATE Tache t SET t.username = :nouveauUsername WHERE t.username = :ancienUsername")
    int modifierUsername(
            @Param("ancienUsername") String ancienUsername,
            @Param("nouveauUsername") String nouveauUsername
    );
}