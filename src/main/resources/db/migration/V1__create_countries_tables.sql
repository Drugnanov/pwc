-- Create countries table
CREATE TABLE countries (
    cca3 VARCHAR(3) PRIMARY KEY,
    common_name VARCHAR(255) NOT NULL
);

-- Create country borders table
CREATE TABLE country_borders (
    country_code VARCHAR(3) NOT NULL,
    border_code VARCHAR(3) NOT NULL,
    CONSTRAINT fk_country_borders_country FOREIGN KEY (country_code) REFERENCES countries(cca3),
    PRIMARY KEY (country_code, border_code)
);

-- Create index for faster lookups
CREATE INDEX idx_country_borders_country ON country_borders(country_code);
CREATE INDEX idx_country_borders_border ON country_borders(border_code);

