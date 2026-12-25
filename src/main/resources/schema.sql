BEGIN
    EXECUTE IMMEDIATE
        'ALTER TABLE app_users ADD (
            role VARCHAR2(20) DEFAULT ''USER'' NOT NULL
        )';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -01430 THEN
            RAISE;
        END IF;
END;
/
