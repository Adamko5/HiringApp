INSERT INTO roles (code, display_name, description)
VALUES ('ADMINISTRATOR', 'Administrator', 'Administrative role for internal platform management.')
ON CONFLICT (code) DO UPDATE
SET
    display_name = EXCLUDED.display_name,
    description = EXCLUDED.description;
