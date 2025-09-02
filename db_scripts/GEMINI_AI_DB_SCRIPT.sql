CREATE DATABASE gemini_ai;

\c gemini_ai;

DROP TABLE IF EXISTS gemini_config;
CREATE TABLE gemini_config
(
    config_id    SERIAL PRIMARY KEY,
    config_key   VARCHAR(100)  NOT NULL,
    config_value VARCHAR(2000) NOT NULL
);

-- ----------------------------
-- Records of gemini_config
-- ----------------------------
INSERT INTO gemini_config (config_key, config_value)
VALUES ('API_KEY', 'insert your API KEY here');

COMMIT;