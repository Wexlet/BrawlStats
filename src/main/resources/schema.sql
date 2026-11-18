CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(30) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_users_username_lower ON users (LOWER(username));

CREATE TABLE IF NOT EXISTS players (
    tag VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100),
    trophies INTEGER NOT NULL DEFAULT 0,
    highest_trophies INTEGER NOT NULL DEFAULT 0,
    exp_level INTEGER NOT NULL DEFAULT 0,
    icon_id INTEGER NOT NULL DEFAULT 0,
    club_name VARCHAR(100),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    last_battle_check TIMESTAMP,
    last_visit TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS player_battles (
    id BIGSERIAL PRIMARY KEY,
    player_tag VARCHAR(20) NOT NULL REFERENCES players(tag) ON DELETE CASCADE,
    battle_time TIMESTAMP NOT NULL,
    battle_type VARCHAR(40) NOT NULL DEFAULT 'unknown',
    mode VARCHAR(50) NOT NULL DEFAULT 'unknown',
    map_name VARCHAR(100),
    result VARCHAR(20),
    place INTEGER,
    trophy_change INTEGER,
    duration INTEGER,
    brawler_id INTEGER,
    brawler_name VARCHAR(50),
    star_player BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (player_tag, battle_time)
);

CREATE INDEX IF NOT EXISTS idx_battles_player_time ON player_battles (player_tag, battle_time DESC);

CREATE TABLE IF NOT EXISTS user_players (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    player_tag VARCHAR(20) NOT NULL REFERENCES players(tag) ON DELETE CASCADE,
    added_at TIMESTAMP NOT NULL DEFAULT NOW(),
    last_viewed TIMESTAMP NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, player_tag)
);
