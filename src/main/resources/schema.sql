CREATE TABLE IF NOT EXISTS analyses (
    id BIGSERIAL PRIMARY KEY,
    original_text TEXT NOT NULL,
    fragment1 TEXT NOT NULL,
    fragment1_words INTEGER NOT NULL,
    fragment2 TEXT NOT NULL,
    fragment2_words INTEGER NOT NULL,
    total_words INTEGER NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
