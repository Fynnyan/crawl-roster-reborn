CREATE DOMAIN IF NOT EXISTS app_role AS ENUM ('PLAYER', 'GUILD_ADMIN', 'GAME_MASTER');
CREATE DOMAIN IF NOT EXISTS table_audience AS ENUM ('BEGINNER', 'REGULAR');
CREATE DOMAIN IF NOT EXISTS language AS ENUM ('GSW', 'DEU', 'ENG', 'FRA', 'ITA');
CREATE DOMAIN IF NOT EXISTS discord_snowflake AS VARCHAR(100);

CREATE TABLE IF NOT EXISTS guild
(
    guild_id   UUID PRIMARY KEY,
    name       VARCHAR(100)             NOT NULL,
    discord_id discord_snowflake UNIQUE,
    linked     boolean                  NOT NULL DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS player
(
    player_id         UUID PRIMARY KEY,
    player_name       VARCHAR(100)             NOT NULL,
    discord_id        discord_snowflake UNIQUE,
    discord_username  VARCHAR(100),
    discord_avatar_id VARCHAR(255),
    -- h2 at the moment doesn't support enum arrays. fallback on char.
    spoken_languages  char(3) ARRAY            NOT NULL,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS game_system
(
    id          UUID PRIMARY KEY,
    name        VARCHAR(100)             NOT NULL,
    description VARCHAR(2000)            NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS guild_role_mapping
(
    mapping_id         UUID PRIMARY KEY         NOT NULL,
    guild_id           UUID                     NOT NULL,
    app_role           app_role                 NOT NULL,
    external_role_name VARCHAR(100)             NOT NULL,
    external_role_id   discord_snowflake        NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    FOREIGN KEY (guild_id) REFERENCES guild (guild_id)
);

CREATE TABLE IF NOT EXISTS guild_event_category
(
    category_id           UUID PRIMARY KEY,
    guild_id              UUID                     NOT NULL,
    event_category        VARCHAR(50)              NOT NULL,
    external_channel_name VARCHAR(100)             NOT NULL,
    external_channel_id   discord_snowflake        NOT NULL UNIQUE,
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    FOREIGN KEY (guild_id) REFERENCES guild (guild_id)
);

CREATE TABLE IF NOT EXISTS guild_membership
(
    player_id      UUID                     NOT NULL,
    guild_id       UUID                     NOT NULL,
    is_admin       BOOLEAN                  NOT NULL,
    is_game_master BOOLEAN                  NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (player_id, guild_id),
    FOREIGN KEY (player_id) REFERENCES player (player_id),
    FOREIGN KEY (guild_id) REFERENCES guild (guild_id)
);

CREATE TABLE IF NOT EXISTS event
(
    event_id          UUID PRIMARY KEY,
    guild_id          UUID                     NOT NULL,
    event_category_id UUID                     NOT NULL,
    event_name        VARCHAR(100)             NOT NULL,
    event_description VARCHAR(2000)            NOT NULL,
    event_location    VARCHAR(100),
    event_start       TIMESTAMP WITH TIME ZONE NOT NULL,
    event_end         TIMESTAMP WITH TIME ZONE NOT NULL,
    event_closed      BOOLEAN                  NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    FOREIGN KEY (guild_id) REFERENCES guild (guild_id),
    FOREIGN KEY (event_category_id) REFERENCES guild_event_category (category_id)
);

CREATE INDEX IF NOT EXISTS idx_event_event_start ON event (event_start);
CREATE INDEX IF NOT EXISTS idx_event_event_end ON event (event_end);

CREATE TABLE IF NOT EXISTS event_table
(
    table_id            UUID PRIMARY KEY,
    event_id            UUID                     NOT NULL,
    table_name          VARCHAR(100)             NOT NULL,
    table_description   VARCHAR(2000)            NOT NULL,
    game_system         VARCHAR(100),
    table_language      language                 NOT NULL,
    min_players         INTEGER                  NOT NULL,
    max_players         INTEGER                  NOT NULL,
    min_character_level INTEGER                  NOT NULL,
    max_character_level INTEGER                  NOT NULL,
    audience            table_audience           NOT NULL DEFAULT 'REGULAR',
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    FOREIGN KEY (event_id) REFERENCES event (event_id)
);

CREATE TABLE IF NOT EXISTS event_registration
(
    registration_id          UUID PRIMARY KEY,
    event_id                 UUID                     NOT NULL,
    player_id                UUID,
    table_id                 UUID,
    is_game_master_for_table BOOLEAN                  NOT NULL,
    is_guest                 BOOLEAN                  NOT NULL,
    guest_name               VARCHAR(100)             NOT NULL,
    created_at               TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at               TIMESTAMP WITH TIME ZONE NOT NULL,
    UNIQUE (event_id, player_id),
    FOREIGN KEY (event_id) REFERENCES event (event_id),
    FOREIGN KEY (player_id) REFERENCES player (player_id),
    FOREIGN KEY (table_id) REFERENCES event_table (table_id)
);