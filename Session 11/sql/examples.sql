-- SELECT screen in slides 21-22; use double quotes because User is reserved in PostgreSQL.
SELECT * FROM "User";

-- INSERT screen: run only once for this email.
INSERT INTO "User" (Email, FirstName, LastName)
VALUES ('mike@murach.com', 'Mike', 'Murach');

UPDATE "User" SET FirstName = 'Michael' WHERE Email = 'mike@murach.com';
DELETE FROM "User" WHERE Email = 'mike@murach.com';
