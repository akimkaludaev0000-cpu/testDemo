DROP TABLE IF EXISTS test_drive;
DROP TABLE IF EXISTS car;
DROP TABLE IF EXISTS driver;
DROP TABLE IF EXISTS showroom;

-- Showroom 1 : N Car
CREATE TABLE showroom (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL UNIQUE,
    address VARCHAR(255) NOT NULL
);

CREATE TABLE car (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    brand        VARCHAR(100) NOT NULL,
    model        VARCHAR(100) NOT NULL,
    release_year INT          NOT NULL,
    price        INT          NOT NULL,
    horsepower   INT          NOT NULL,
    available    BOOLEAN      NOT NULL DEFAULT TRUE,
    showroom_id  INT          NOT NULL,
    CONSTRAINT fk_car_showroom FOREIGN KEY (showroom_id) REFERENCES showroom (id)
);

CREATE TABLE driver (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(150) NOT NULL,
    phone          VARCHAR(30)  NOT NULL,
    license_number VARCHAR(30)  NOT NULL UNIQUE
);

-- Driver N : M Car (join table with extra columns)
CREATE TABLE test_drive (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    driver_id  INT         NOT NULL,
    car_id     INT         NOT NULL,
    drive_date DATE        NOT NULL,
    status     VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_td_driver FOREIGN KEY (driver_id) REFERENCES driver (id) ON DELETE CASCADE,
    CONSTRAINT fk_td_car    FOREIGN KEY (car_id)    REFERENCES car (id)    ON DELETE CASCADE
);
