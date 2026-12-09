ALTER TABLE user_chat ADD COLUMN hidden_at timestamptz;
CREATE INDEX user_chat_visible_user_idx ON user_chat(user_id, chat_id) WHERE hidden_at IS NULL;
