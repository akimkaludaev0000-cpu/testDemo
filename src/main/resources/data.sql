INSERT INTO showroom (name, address) VALUES ('Premium Motors', 'Bishkek, Chui Ave 120');
INSERT INTO showroom (name, address) VALUES ('City Cars', 'Bishkek, Manas Ave 45');

INSERT INTO car (brand, model, release_year, price, horsepower, available, showroom_id) VALUES ('BMW', 'X5', 2023, 65000, 340, TRUE, 1);
INSERT INTO car (brand, model, release_year, price, horsepower, available, showroom_id) VALUES ('Lexus', 'RX 350', 2022, 58000, 295, TRUE, 1);
INSERT INTO car (brand, model, release_year, price, horsepower, available, showroom_id) VALUES ('Mercedes-Benz', 'E 300', 2024, 72000, 258, TRUE, 1);
INSERT INTO car (brand, model, release_year, price, horsepower, available, showroom_id) VALUES ('Toyota', 'Camry', 2023, 32000, 203, TRUE, 2);
INSERT INTO car (brand, model, release_year, price, horsepower, available, showroom_id) VALUES ('Hyundai', 'Tucson', 2022, 28000, 187, TRUE, 2);
INSERT INTO car (brand, model, release_year, price, horsepower, available, showroom_id) VALUES ('Kia', 'K5', 2021, 24000, 180, FALSE, 2);

INSERT INTO driver (full_name, phone, license_number) VALUES ('Timur Asanov', '+996555111222', 'KG1234567');
INSERT INTO driver (full_name, phone, license_number) VALUES ('Diana Bekova', '+996700333444', 'KG7654321');

INSERT INTO test_drive (driver_id, car_id, drive_date, status) VALUES (1, 1, DATEADD('DAY', 3, CURRENT_DATE), 'PENDING');
INSERT INTO test_drive (driver_id, car_id, drive_date, status) VALUES (1, 4, DATEADD('DAY', 5, CURRENT_DATE), 'APPROVED');
INSERT INTO test_drive (driver_id, car_id, drive_date, status) VALUES (2, 1, DATEADD('DAY', 4, CURRENT_DATE), 'PENDING');
