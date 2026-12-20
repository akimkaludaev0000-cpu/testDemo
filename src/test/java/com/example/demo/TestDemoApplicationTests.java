package com.example.demo;

import com.example.demo.dto.BookingForm;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.TestDrive;
import com.example.demo.model.TestDriveStatus;
import com.example.demo.service.CarService;
import com.example.demo.service.ShowroomService;
import com.example.demo.service.TestDriveService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TestDemoApplicationTests {

    @Autowired
    private CarService carService;

    @Autowired
    private ShowroomService showroomService;

    @Autowired
    private TestDriveService testDriveService;

    @Test
    void contextLoadsWithSeedData() {
        assertFalse(carService.findAll().isEmpty());
        assertEquals(2, showroomService.findAll().size());
    }

    @Test
    void bookingCreatesPendingTestDrive() {
        TestDrive td = testDriveService.book(2, form(LocalDate.now().plusDays(2)));
        assertEquals(TestDriveStatus.PENDING, td.getStatus());
    }

    @Test
    void cannotBookInThePast() {
        assertThrows(BusinessException.class,
                () -> testDriveService.book(2, form(LocalDate.now().minusDays(1))));
    }

    @Test
    void cannotBookUnavailableCar() {
        // car 6 (Kia K5) is not available in data.sql
        assertThrows(BusinessException.class,
                () -> testDriveService.book(6, form(LocalDate.now().plusDays(2))));
    }

    @Test
    void cannotDeleteShowroomWithCars() {
        assertThrows(BusinessException.class, () -> showroomService.delete(1));
    }

    @Test
    void unknownCarThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> carService.findById(999));
    }

    @Test
    void invalidStatusTransitionIsRejected() {
        // test drive 2 is APPROVED in data.sql -> cannot go back to REJECTED
        assertThrows(BusinessException.class,
                () -> testDriveService.changeStatus(2, TestDriveStatus.REJECTED));
    }

    private BookingForm form(LocalDate date) {
        BookingForm form = new BookingForm();
        form.setFullName("Test Driver");
        form.setPhone("+996000000000");
        form.setLicenseNumber("TEST00001");
        form.setDriveDate(date);
        return form;
    }
}
