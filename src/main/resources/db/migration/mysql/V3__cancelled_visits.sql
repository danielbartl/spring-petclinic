-- A visit can be cancelled and stays in the list. None of the visits so far is.
ALTER TABLE visits ADD COLUMN cancelled BOOLEAN DEFAULT FALSE NOT NULL;
