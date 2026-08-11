package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import model.Ocena;
import model.Aranzman;

public interface OcenaRepository extends JpaRepository<Ocena, Long> {
    List<Ocena> findByAranzman(Aranzman aranzman);
}
