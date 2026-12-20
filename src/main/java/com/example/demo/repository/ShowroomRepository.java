package com.example.demo.repository;

import com.example.demo.model.Showroom;

import java.util.List;
import java.util.Optional;

public interface ShowroomRepository {

    List<Showroom> findAll();

    Optional<Showroom> findById(int id);

    boolean existsByName(String name, Integer excludeId);

    Showroom save(Showroom showroom);

    void deleteById(int id);
}
