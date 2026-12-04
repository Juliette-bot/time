-- =====================================================================
-- Listing moderation: an admin approves or rejects every new listing.
-- Keeps who moderated, when, and why (for a rejection).
-- =====================================================================

-- New status "rejected"
ALTER TABLE listing DROP CONSTRAINT listing_status_check;
ALTER TABLE listing ADD CONSTRAINT listing_status_check
    CHECK (status IN ('pending', 'active', 'rejected', 'closed'));

-- Last moderation decision
ALTER TABLE listing
    ADD COLUMN moderation_reason TEXT,
    ADD COLUMN moderated_by      BIGINT REFERENCES users (id) ON DELETE SET NULL,
    ADD COLUMN moderated_at      TIMESTAMPTZ;

-- A rejected listing always says why, so its author can fix it
ALTER TABLE listing ADD CONSTRAINT listing_rejection_has_reason_check
    CHECK (status <> 'rejected' OR moderation_reason IS NOT NULL);

CREATE INDEX idx_listing_moderated_by ON listing (moderated_by);
