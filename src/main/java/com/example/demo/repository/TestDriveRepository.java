package com.example.demo.repository;

import com.example.demo.model.TestDrive;
import com.example.demo.model.TestDriveStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TestDriveRepository {

    List<TestDrive> findAll();

    List<TestDrive> findByDriverPhone(String phone);

    Optional<TestDrive> findById(int id);

    boolean existsActive(int driverId, int carId, LocalDate date);

    int countByStatus(TestDriveStatus status);

    TestDrive save(TestDrive testDrive);

    void updateStatus(int id, TestDriveStatus status);
}
