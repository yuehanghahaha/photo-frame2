ALTER TABLE follows
  ADD KEY idx_follows_follower_status (follower_id, status, updated_at);

ALTER TABLE posts
  ADD KEY idx_posts_public_user_published (status, feed_visibility, user_id, published_at);
