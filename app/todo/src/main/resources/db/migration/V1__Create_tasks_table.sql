CREATE TABLE tasks (
    id          INT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title       VARCHAR(100) NOT NULL,
    description VARCHAR(200),
    deadline    TIMESTAMP    NOT NULL,
    status      INT          NOT NULL,
    user_id     INT,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    deleted_at  TIMESTAMP
);

CREATE FUNCTION auto_update_updated_at() RETURNS TRIGGER AS $$
    BEGIN
        IF NEW.updated_at = OLD.updated_at THEN
            NEW.updated_at = CURRENT_TIMESTAMP;
        END IF;
        RETURN NEW;
    END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER auto_update_updated_at
    BEFORE UPDATE ON tasks
    FOR EACH ROW
    EXECUTE FUNCTION auto_update_updated_at()
;
