MERGE INTO "crawl_roster".player t USING (
    VALUES ('01a2707d-ab1c-774c-953f-f582c17a5204',
            'Blobbert',
            '100000000000000000',
            '.blobbert',
            '1b0ec9f039ff47ff93ebd8bb4b732618',
            array['ENG', 'DEU'],
            '2026-01-01T00:00:00Z',
            '2026-01-01T00:00:00Z')
    ) as s
ON t.player_id = s.C1
WHEN MATCHED THEN
    UPDATE
    SET t.player_name = s.c2,
        t.discord_id = s.c3,
        t.discord_username = s.c4,
        t.discord_avatar_id = s.c5,
        t.spoken_languages = s.c6,
        t.created_at = s.c7,
        t.updated_at = s.c8
WHEN NOT MATCHED THEN
    INSERT
    VALUES (s.c1, s.c2, s.c3, s.c4, s.c5, s.c6, s.c7, s.c8)