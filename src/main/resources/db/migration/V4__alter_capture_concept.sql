-- change column concept of varchar 255 to Text
ALTER TABLE capture
    MODIFY COLUMN applicationConcept TEXT;