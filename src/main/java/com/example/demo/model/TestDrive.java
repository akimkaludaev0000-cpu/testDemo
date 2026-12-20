package com.example.demo.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Join entity for the N:M relationship between {@link Driver} and {@link Car}:
 * a driver can test many cars, a car can be tested by many drivers.
 */
public class TestDrive {

    private Integer id;
    private Integer driverId;
    private Integer carId;
    private LocalDate driveDate;
    private TestDriveStatus status = TestDriveStatus.PENDING;

    /** Read-only, filled by a JOIN for display. */
    private String driverName;
    private String driverPhone;
    private String carTitle;

    public TestDrive() {
    }

    public TestDrive(Integer id, Integer driverId, Integer carId, LocalDate driveDate, TestDriveStatus status) {
        this.id = id;
        this.driverId = driverId;
        this.carId = carId;
        this.driveDate = driveDate;
        this.status = status;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getDriverId() { return driverId; }
    public void setDriverId(Integer driverId) { this.driverId = driverId; }

    public Integer getCarId() { return carId; }
    public void setCarId(Integer carId) { this.carId = carId; }

    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }

    public TestDriveStatus getStatus() { return status; }
    public void setStatus(TestDriveStatus status) { this.status = status; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }

    public String getCarTitle() { return carTitle; }
    public void setCarTitle(String carTitle) { this.carTitle = carTitle; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TestDrive other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "TestDrive{id=" + id + ", driverId=" + driverId + ", carId=" + carId
                + ", driveDate=" + driveDate + ", status=" + status + "}";
    }
}
