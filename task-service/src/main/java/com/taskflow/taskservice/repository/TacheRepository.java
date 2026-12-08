package com.taskflow.taskservice.repository;

import com.taskflow.taskservice.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TacheRepository extends JpaRepository<Tache, Long> {
    List<Tache> findByUsername(String username);
    Optional<Tache> findByIdAndUsername(Long id, String username);
}