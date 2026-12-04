-- =====================================================================
-- Private discussions: several people can contact the author of the same
-- listing, each in their own discussion (was: one discussion per listing).
-- A discussion = one listing + the person who contacted its author.
-- The participants are always the listing author and that person,
-- so the discussion_participant table is no longer needed.
-- =====================================================================

ALTER TABLE discussion ADD COLUMN requester_id BIGINT REFERENCES users (id) ON DELETE CASCADE;

-- Existing discussions: the requester is the participant who is not the listing author
UPDATE discussion d
SET requester_id = (
    SELECT dp.user_id
    FROM discussion_participant dp
    JOIN listing l ON l.id = d.listing_id
    WHERE dp.discussion_id = d.id
      AND dp.user_id <> l.author_id
    LIMIT 1
);

-- Discussions that cannot be repaired (no listing or no requester) are removed
DELETE FROM discussion WHERE listing_id IS NULL OR requester_id IS NULL;

ALTER TABLE discussion ALTER COLUMN listing_id   SET NOT NULL;
ALTER TABLE discussion ALTER COLUMN requester_id SET NOT NULL;

-- One discussion per listing AND per person (instead of one per listing)
ALTER TABLE discussion DROP CONSTRAINT discussion_listing_id_key;
ALTER TABLE discussion ADD CONSTRAINT discussion_listing_requester_key UNIQUE (listing_id, requester_id);
CREATE INDEX idx_discussion_requester ON discussion (requester_id);

DROP TABLE discussion_participant;
