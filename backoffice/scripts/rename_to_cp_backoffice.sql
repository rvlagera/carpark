-- Moves the backoffice menu modules and role permissions to the new
-- application name "cp_backoffice".
--
-- Run it ONCE on each database that will be used by backoffice 3.2.0 or later:
--   * from 3.1 (BLOC 50, car_park32) the old name is cp31_backoffice
--   * from 3.0 (Seda) the old name is cp3_backoffice
-- The script finds the old name by itself.
--
-- BEFORE RUNNING:
--   1. Back up the database.
--   2. Stop the backoffice.
--
-- Do NOT run it on a database still used by backoffice 3.0 or 3.1.
--
-- If anything fails, nothing is changed. Running it again does nothing.
-- IF BOTH OLD NAMES EXIST, the script stops and changes nothing. The first
-- result lists the permissions of each name. Pick the name with the correct
-- permissions, put it in chosen_name below and run the script again. The
-- permissions of the other name are then DELETED.
-- If backoffice 3.2.0 was already started, the old settings replace the
-- default ones it created.

-- Permissions before the change
SELECT modules_application AS application, roles_name AS role, count(*) AS modules
  FROM oxroles_oxmodules
 GROUP BY modules_application, roles_name
 ORDER BY modules_application, roles_name;

DO $$
DECLARE
    new_name CONSTANT varchar := 'cp_backoffice';
    -- Leave empty unless the script stops and asks for it:
    -- 'cp3_backoffice' or 'cp31_backoffice'
    chosen_name CONSTANT varchar := '';
    old_name varchar;
    other_name varchar;
    has_cp3 boolean;
    has_cp31 boolean;
    module_count integer;
    role_count integer;
BEGIN
    IF chosen_name NOT IN ('', 'cp3_backoffice', 'cp31_backoffice') THEN
        RAISE EXCEPTION 'chosen_name is not valid: %', chosen_name;
    END IF;

    has_cp3 := EXISTS (SELECT 1 FROM oxmodules WHERE application = 'cp3_backoffice');
    has_cp31 := EXISTS (SELECT 1 FROM oxmodules WHERE application = 'cp31_backoffice');

    IF has_cp3 AND has_cp31 THEN
        IF chosen_name = '' THEN
            RAISE EXCEPTION 'Both cp3_backoffice and cp31_backoffice exist. Nothing was changed. Set chosen_name in the script and run it again.';
        END IF;
        old_name := chosen_name;
        other_name := CASE chosen_name WHEN 'cp3_backoffice' THEN 'cp31_backoffice' ELSE 'cp3_backoffice' END;
        DELETE FROM oxroles_oxmodules WHERE modules_application = other_name;
        DELETE FROM oxmodules WHERE application = other_name;
    ELSIF has_cp31 THEN
        old_name := 'cp31_backoffice';
    ELSIF has_cp3 THEN
        old_name := 'cp3_backoffice';
    ELSE
        RAISE NOTICE 'Nothing to move.';
        RETURN;
    END IF;

    -- 1. Copy the modules (menu entries) to the new name
    INSERT INTO oxmodules (name, application, desktop, hidden, mobile, orderinfolder, unrestricted, folder_id)
    SELECT name, new_name, desktop, hidden, mobile, orderinfolder, unrestricted, folder_id
      FROM oxmodules
     WHERE application = old_name
    ON CONFLICT (name, application) DO UPDATE
       SET desktop = EXCLUDED.desktop,
           hidden = EXCLUDED.hidden,
           mobile = EXCLUDED.mobile,
           orderinfolder = EXCLUDED.orderinfolder,
           unrestricted = EXCLUDED.unrestricted,
           folder_id = EXCLUDED.folder_id;
    GET DIAGNOSTICS module_count = ROW_COUNT;

    -- 2. Point the role permissions to the new name
    DELETE FROM oxroles_oxmodules n
     USING oxroles_oxmodules o
     WHERE n.modules_application = new_name
       AND o.modules_application = old_name
       AND o.roles_name = n.roles_name
       AND o.modules_name = n.modules_name;

    UPDATE oxroles_oxmodules
       SET modules_application = new_name
     WHERE modules_application = old_name;
    GET DIAGNOSTICS role_count = ROW_COUNT;

    -- 3. Remove the modules of the old name
    DELETE FROM oxmodules WHERE application = old_name;

    RAISE NOTICE 'Moved from % to %: % modules, % role permissions.',
        old_name, new_name, module_count, role_count;
END
$$;

-- Result: cp_backoffice should have all the modules and role permissions
SELECT m.application,
       count(*) AS modules,
       (SELECT count(*) FROM oxroles_oxmodules r
         WHERE r.modules_application = m.application) AS role_permissions
  FROM oxmodules m
 GROUP BY m.application
 ORDER BY m.application;
