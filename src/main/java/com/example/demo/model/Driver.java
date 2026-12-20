package com.example.demo.model;

import java.util.Objects;

/**
 * A customer who takes cars for test drives. Identified by a unique driver license number.
 */
public class Driver {

    private Integer id;
    private String fullName;
    private String phone;
    private String licenseNumber;

    public Driver() {
    }

    public Driver(Integer id, String fullName, String phone, String licenseNumber) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Driver other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Driver{id=" + id + ", fullName='" + fullName + "', phone='" + phone
                + "', licenseNumber='" + licenseNumber + "'}";
    }
}
