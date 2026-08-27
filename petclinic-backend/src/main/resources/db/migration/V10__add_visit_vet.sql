-- Visits gain the vet who attended the consultation (nullable: legacy rows have no vet on record)
ALTER TABLE visits ADD COLUMN vet_id INT REFERENCES vets (id);
