-- Backfill derived place rating aggregates from existing reviews.
-- Rollback/compensation (Flyway CE is forward-only): restore the pre-V2 dump,
-- or ship a V3 setting rating_avg = NULL and rating_count = 0.
UPDATE places p
SET rating_avg = r.average_rating,
    rating_count = r.review_count
FROM (
    SELECT place_id,
           ROUND(AVG(rating), 1) AS average_rating,
           COUNT(*)::int AS review_count
    FROM reviews
    GROUP BY place_id
) r
WHERE p.id = r.place_id;

UPDATE places p
SET rating_avg = NULL,
    rating_count = 0
WHERE NOT EXISTS (SELECT 1 FROM reviews r WHERE r.place_id = p.id)
  AND (p.rating_avg IS NOT NULL OR p.rating_count <> 0);
