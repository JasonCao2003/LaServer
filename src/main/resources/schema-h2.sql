-- H2 schema for automatic initialization in MySQL compatibility mode.
-- Based on the Python ORM, SQLite migration indexes, and direct-SQL helper tables.

CREATE TABLE IF NOT EXISTS `achievement_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `achievement_id` VARCHAR(100) NOT NULL,
    `name` VARCHAR(255) NOT NULL,
    `description` LONGTEXT NULL,
    `icon_url` VARCHAR(500) NULL,
    `category` VARCHAR(100) NULL,
    `points` BIGINT NULL DEFAULT 0,
    `is_secret` BOOLEAN NULL DEFAULT 0,
    `is_active` BOOLEAN NULL DEFAULT 1,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `achievement_def__uq_achievement_id` (`achievement_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `boat_follow` (
    `user_id` VARCHAR(36) NOT NULL,
    `creator` VARCHAR(255) NOT NULL,
    `nickname` LONGTEXT NOT NULL DEFAULT (''),
    `last_modified` LONGTEXT NOT NULL DEFAULT (''),
    PRIMARY KEY (`user_id`, `creator`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `color_dye_currency` (
    `user_id` VARCHAR(36) NOT NULL,
    `color_name` VARCHAR(255) NOT NULL,
    `value` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`, `color_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `consumable_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `consumable_id` BIGINT NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `buff_id` BIGINT NULL DEFAULT 0,
    `cooldown` DOUBLE NULL DEFAULT 0.0,
    `icon` VARCHAR(100) NOT NULL,
    `event` VARCHAR(50) NULL DEFAULT 'none',
    `is_toy` BOOLEAN NULL DEFAULT 0,
    `type` VARCHAR(100) NULL DEFAULT '',
    `param` VARCHAR(100) NULL DEFAULT '',
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `consumable_def__uq_consumable_id` (`consumable_id`),
    UNIQUE KEY `consumable_def__unique_consumable_id` (`consumable_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `default_unlock_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `unlock_type` VARCHAR(50) NOT NULL DEFAULT 'level',
    `default_ack` BOOLEAN NULL DEFAULT 0,
    `default_unlocked_at` BIGINT NOT NULL,
    `description` VARCHAR(255) NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `default_unlock_config__uq_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `event_currency_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `currency_id` VARCHAR(50) NOT NULL,
    `event_name` VARCHAR(100) NOT NULL,
    `name_string_key` VARCHAR(100) NOT NULL,
    `hud_icon` VARCHAR(100) NOT NULL,
    `client_currency` VARCHAR(100) NOT NULL,
    `forge_cost` BIGINT NULL,
    `forge_rate_reset_event` VARCHAR(100) NOT NULL DEFAULT '',
    `purchasable` BOOLEAN NOT NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `event_currency_def__uq_currency_id` (`currency_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `event_schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `duration` VARCHAR(50) NOT NULL,
    `when` LONGTEXT NOT NULL,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `event_schedule__unique_event_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `game_server` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `server_uri` VARCHAR(255) NOT NULL,
    `region` VARCHAR(50) NOT NULL,
    `capacity` BIGINT NULL DEFAULT 100,
    `current_players` BIGINT NULL DEFAULT 0,
    `is_active` BOOLEAN NULL DEFAULT 1,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `game_server__uq_server_uri` (`server_uri`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `generic_shop_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `shop_name` VARCHAR(100) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `icon` VARCHAR(255) NULL DEFAULT '',
    `localized_name` VARCHAR(255) NULL DEFAULT '',
    `order_index` BIGINT NULL,
    `cost` BIGINT NOT NULL,
    `currency_type` VARCHAR(50) NOT NULL,
    `event_name` VARCHAR(100) NULL DEFAULT '',
    `max_per_cycle` BIGINT NULL DEFAULT 1,
    `reset_event` VARCHAR(100) NULL DEFAULT '',
    `item_type` VARCHAR(50) NOT NULL,
    `item_name` VARCHAR(100) NOT NULL,
    `item_count` BIGINT NULL DEFAULT 1,
    `is_active` BOOLEAN NULL DEFAULT 1,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `iap_product` (
    `id` VARCHAR(50) NOT NULL,
    `product_type` VARCHAR(50) NOT NULL,
    `tier` BIGINT NOT NULL,
    `name` VARCHAR(255) NOT NULL,
    `description` LONGTEXT NULL,
    `icon` VARCHAR(255) NULL,
    `sound_id` BIGINT NULL,
    `currency_type` VARCHAR(50) NULL,
    `currency_count` BIGINT NULL,
    `currency_type2` VARCHAR(50) NULL,
    `currency_count2` BIGINT NULL,
    `unlocks` LONGTEXT NULL,
    `platforms` VARCHAR(255) NULL,
    `giftable` BOOLEAN NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `item_dye` (
    `user_id` VARCHAR(36) NOT NULL,
    `unlock_name` VARCHAR(255) NOT NULL,
    `upgrade_dye` LONGTEXT NOT NULL DEFAULT (''),
    `created_at` BIGINT NOT NULL DEFAULT 0,
    `updated_at` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`, `unlock_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `map_definition` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `def_type` VARCHAR(50) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `level` VARCHAR(100) NOT NULL,
    `landmark` VARCHAR(100) NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `map_definition__unique_map_definition` (`def_type`, `name`, `level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `request_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL DEFAULT '',
    `path` VARCHAR(512) NOT NULL,
    `method` LONGTEXT NULL,
    `status_code` BIGINT NULL,
    `body_resp` LONGTEXT NULL,
    `updated_at` LONGTEXT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `request_log__uq_request_log` (`user_id`, `path`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `response_override` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL DEFAULT '',
    `path` VARCHAR(512) NOT NULL,
    `body` LONGTEXT NOT NULL DEFAULT (''),
    `enabled` BIGINT NOT NULL DEFAULT 1,
    `updated_at` LONGTEXT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `response_override__uq_response_override` (`user_id`, `path`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `shop_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `unlockid` BIGINT NOT NULL,
    `unlock_cost` BIGINT NOT NULL,
    `currency_type` VARCHAR(50) NOT NULL,
    `listed` BOOLEAN NULL DEFAULT 1,
    `unlock_dep` BIGINT NULL DEFAULT 0,
    `visual_dep` BIGINT NULL DEFAULT 0,
    `x` BIGINT NULL DEFAULT 0,
    `y` BIGINT NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `shop_item__unique_unlockid` (`unlockid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `stage` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `stage_id` VARCHAR(100) NOT NULL,
    `level_id` VARCHAR(100) NOT NULL,
    `name` VARCHAR(200) NULL,
    `description` LONGTEXT NULL,
    `status` VARCHAR(50) NULL DEFAULT 'active',
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `stage__unique_stage_level` (`stage_id`, `level_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `star_tag_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `sku` VARCHAR(100) NOT NULL,
    `part` VARCHAR(100) NULL DEFAULT '',
    `consumable_name` VARCHAR(100) NOT NULL,
    `group_name` VARCHAR(100) NULL DEFAULT '',
    `batches` VARCHAR(500) NULL DEFAULT '',
    `can_link_with` VARCHAR(100) NULL DEFAULT '',
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `star_tag_def__uq_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `status_unlock_deleted` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `deleted_at` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `status_unlock_deleted__uq_status_unlock_deleted` (`user_id`, `name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `survey` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL,
    `description` LONGTEXT NULL,
    `survey_type` VARCHAR(50) NOT NULL,
    `start_date` DATETIME(6) NOT NULL,
    `end_date` DATETIME(6) NOT NULL,
    `is_active` BOOLEAN NULL DEFAULT 1,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `trust_activity_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `activity_id` VARCHAR(100) NOT NULL,
    `activity_name` VARCHAR(200) NOT NULL,
    `description` LONGTEXT NULL,
    `activity_type` VARCHAR(50) NOT NULL,
    `required_level` BIGINT NULL DEFAULT 1,
    `reward_points` BIGINT NULL DEFAULT 0,
    `is_active` BOOLEAN NULL DEFAULT 1,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `trust_activity_def__uq_activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `trust_group_def` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `group_id` VARCHAR(100) NOT NULL,
    `group_name` VARCHAR(255) NOT NULL,
    `description` LONGTEXT NULL,
    `min_trust_level` BIGINT NULL DEFAULT 0,
    `max_members` BIGINT NULL DEFAULT 50,
    `is_active` BOOLEAN NULL DEFAULT 1,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `trust_group_def__uq_group_id` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user` (
    `id` VARCHAR(36) NOT NULL,
    `device` VARCHAR(255) NULL DEFAULT '',
    `device_identifier` VARCHAR(36) NULL,
    `session` VARCHAR(32) NULL,
    `recovery_token` VARCHAR(64) NULL,
    `version` BIGINT NULL,
    `platform` VARCHAR(255) NULL DEFAULT '',
    `is_banned` BIGINT NULL DEFAULT 0,
    `ban_duration` BIGINT NULL DEFAULT 0,
    `ban_start_time` BIGINT NULL DEFAULT 0,
    `ban_end_time` BIGINT NULL DEFAULT 0,
    `is_authorized` BIGINT NULL DEFAULT 0,
    `ip_address` VARCHAR(50) NULL DEFAULT '0.0.0.0',
    `created_at` BIGINT NULL,
    `remark` LONGTEXT NULL DEFAULT (''),
    `device_name` VARCHAR(255) NULL DEFAULT '',
    `device_type` VARCHAR(50) NULL DEFAULT '',
    `device_model` VARCHAR(100) NULL DEFAULT '',
    `device_os` VARCHAR(50) NULL DEFAULT '',
    `user_agent` LONGTEXT NULL DEFAULT (''),
    PRIMARY KEY (`id`),
    UNIQUE KEY `user__uq_session` (`session`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_activity` (
    `user_id` VARCHAR(36) NOT NULL,
    `last_seen` BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `version` BIGINT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `video_definition` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `duration` BIGINT NOT NULL,
    `location` LONGTEXT NOT NULL,
    `subtitle_base` LONGTEXT NULL DEFAULT (''),
    `has_translations` BOOLEAN NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `video_definition__uq_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `video_schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `channel` VARCHAR(100) NOT NULL,
    `event` VARCHAR(100) NOT NULL,
    `preshow_seconds` BIGINT NULL DEFAULT 0,
    `playlist` LONGTEXT NOT NULL,
    `loop` BOOLEAN NULL DEFAULT 0,
    `gap_seconds` BIGINT NULL DEFAULT 0,
    `postshow_seconds` BIGINT NULL DEFAULT 0,
    `silence_please` BOOLEAN NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `achievement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `achievement_id` VARCHAR(100) NOT NULL,
    `achievement_name` VARCHAR(255) NOT NULL,
    `achievement_description` LONGTEXT NULL,
    `unlocked_at` BIGINT NOT NULL,
    `progress` BIGINT NULL DEFAULT 0,
    `completed` BOOLEAN NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `achievement__unique_user_achievement` (`user_id`, `achievement_id`),
    CONSTRAINT `achievement__fk_achievement_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `achievement_stat` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `stat_type` VARCHAR(100) NOT NULL,
    `value` BIGINT NOT NULL,
    `updated_at` BIGINT NOT NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `achievement_stat__unique_user_stat_type_stat` (`user_id`, `stat_type`),
    CONSTRAINT `achievement_stat__fk_achievement_stat_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `achievement_stats` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `stat_type` VARCHAR(100) NOT NULL,
    `value` DOUBLE NOT NULL,
    `update_time` BIGINT NOT NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `achievement_stats__unique_user_stat_type_track` (`user_id`, `stat_type`),
    CONSTRAINT `achievement_stats__fk_achievement_stats_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `app_badge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `badge_number` BIGINT NULL DEFAULT 0,
    `badge_type` VARCHAR(50) NULL DEFAULT 'general',
    `updated_at` DATETIME(6) NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `app_badge__unique_user_badge_type` (`user_id`, `badge_type`),
    CONSTRAINT `app_badge__fk_app_badge_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `collectible` (
    `row_id` BIGINT NOT NULL AUTO_INCREMENT,
    `id` VARCHAR(100) NOT NULL,
    `user_id` VARCHAR(36) NOT NULL,
    `used` BOOLEAN NULL DEFAULT 0,
    `candle_space` BOOLEAN NULL DEFAULT 0,
    `carrying` BOOLEAN NULL DEFAULT 0,
    `level` BIGINT NULL DEFAULT 1,
    `permanent_level` BIGINT NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`row_id`),
    UNIQUE KEY `collectible__unique_user_collectible` (`user_id`, `id`),
    CONSTRAINT `collectible__fk_collectible_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `constellation_friend_page` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `page_index` BIGINT NOT NULL,
    `friend_id` VARCHAR(36) NOT NULL,
    `constellation_node_index` BIGINT NOT NULL,
    `created_at` BIGINT NULL,
    `updated_at` BIGINT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `constellation_friend_page__unique_constellation_friend` (`user_id`, `page_index`, `friend_id`),
    KEY `idx_constellation_user_id` (`user_id`),
    KEY `idx_constellation_friend_id` (`friend_id`),
    KEY `idx_constellation_page_index` (`page_index`),
    KEY `idx_constellation_user_page` (`user_id`, `page_index`),
    CONSTRAINT `constellation_friend_page__fk_constellation_friend_page_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `constellation_friend_page__fk_constellation_friend_page_2` FOREIGN KEY (`friend_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `external_account_friend` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `external_account_id` VARCHAR(100) NOT NULL,
    `external_platform` VARCHAR(50) NOT NULL,
    `friend_user_id` VARCHAR(36) NULL,
    `friend_nickname` VARCHAR(100) NOT NULL,
    `friend_avatar` VARCHAR(255) NULL,
    `is_connected` BOOLEAN NULL DEFAULT 0,
    `connected_at` BIGINT NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `external_account_friend__fk_external_account_friend_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `external_account_friend__fk_external_account_friend_2` FOREIGN KEY (`friend_user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `follow_relationship` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `follower_id` VARCHAR(36) NOT NULL,
    `following_id` VARCHAR(36) NOT NULL,
    `status` VARCHAR(20) NULL DEFAULT 'active',
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `follow_relationship__unique_follow_relationship` (`follower_id`, `following_id`),
    CONSTRAINT `follow_relationship__fk_follow_relationship_1` FOREIGN KEY (`follower_id`) REFERENCES `user` (`id`),
    CONSTRAINT `follow_relationship__fk_follow_relationship_2` FOREIGN KEY (`following_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `forge_rate` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `source_type` VARCHAR(50) NOT NULL,
    `current_tier` BIGINT NULL DEFAULT 1,
    `current_level` BIGINT NULL DEFAULT 1,
    `tier_completion` DOUBLE NULL DEFAULT 0.0,
    `level_completion` DOUBLE NULL DEFAULT 0.0,
    `level_tier_index` BIGINT NULL DEFAULT 0,
    `level_tier_count` BIGINT NULL DEFAULT 5,
    `reset_acknowledged` BOOLEAN NULL DEFAULT 0,
    `enabled` BOOLEAN NULL DEFAULT 1,
    `last_updated` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `forge_rate__unique_user_currency` (`user_id`, `source_type`),
    CONSTRAINT `forge_rate__fk_forge_rate_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `free_gift` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `sender_id` VARCHAR(36) NOT NULL,
    `receiver_id` VARCHAR(36) NOT NULL,
    `gift_type` VARCHAR(50) NOT NULL,
    `gift_id` VARCHAR(100) NOT NULL,
    `sent_at` BIGINT NOT NULL,
    `received` BOOLEAN NULL DEFAULT 0,
    `received_at` BIGINT NULL,
    `expires_at` BIGINT NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `free_gift__fk_free_gift_1` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`),
    CONSTRAINT `free_gift__fk_free_gift_2` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `friend_status` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `friend_id` VARCHAR(36) NOT NULL,
    `given` BIGINT NULL DEFAULT 0,
    `recvd` BIGINT NULL DEFAULT 0,
    `nickname` VARCHAR(100) NOT NULL,
    `when_created` BIGINT NOT NULL,
    `level` BIGINT NULL DEFAULT 1,
    `abilities` LONGTEXT NULL,
    `hints` LONGTEXT NULL,
    `outfit` LONGTEXT NULL,
    `player_badge_type` BIGINT NULL DEFAULT 0,
    `local_soft_deleted` BOOLEAN NULL DEFAULT 0,
    `attitude` VARCHAR(10) NULL DEFAULT '0',
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `friend_status__unique_friend_status` (`user_id`, `friend_id`),
    CONSTRAINT `friend_status__fk_friend_status_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `friend_status__fk_friend_status_2` FOREIGN KEY (`friend_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `friendship` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `friend_id` VARCHAR(36) NOT NULL,
    `status` VARCHAR(20) NULL DEFAULT 'active',
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `friendship__unique_friendship` (`user_id`, `friend_id`),
    CONSTRAINT `friendship__fk_friendship_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `friendship__fk_friendship_2` FOREIGN KEY (`friend_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `infraction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `infraction_type` VARCHAR(50) NOT NULL,
    `reason` LONGTEXT NULL,
    `severity` VARCHAR(20) NULL DEFAULT 'low',
    `status` VARCHAR(20) NULL DEFAULT 'active',
    `start_time` DATETIME(6) NULL,
    `end_time` DATETIME(6) NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `infraction__fk_infraction_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `invite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `inviter_user_id` VARCHAR(36) NOT NULL,
    `token_id` VARCHAR(36) NOT NULL,
    `formatted_code` VARCHAR(14) NULL,
    `nickname` VARCHAR(100) NOT NULL,
    `friend_id` VARCHAR(36) NULL,
    `created` BIGINT NOT NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `invite__unique_token_id` (`token_id`),
    KEY `idx_inviter_user_id` (`inviter_user_id`),
    KEY `idx_friend_id` (`friend_id`),
    KEY `idx_token_id` (`token_id`),
    KEY `idx_formatted_code` (`formatted_code`),
    UNIQUE KEY `invite__unique_formatted_code` (`formatted_code`),
    CONSTRAINT `invite__fk_invite_1` FOREIGN KEY (`inviter_user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `invite__fk_invite_2` FOREIGN KEY (`friend_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `level_pickup` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `level` BIGINT NOT NULL,
    `emitter_name` VARCHAR(100) NOT NULL,
    `event_name` VARCHAR(100) NOT NULL,
    `preactive_duration` BIGINT NULL DEFAULT 0,
    `pool_name` VARCHAR(100) NOT NULL,
    `pool_amount` BIGINT NULL DEFAULT 0,
    `last_chunk_seq` BIGINT NULL,
    `emit_interval` BIGINT NULL DEFAULT 0,
    `currency_type` VARCHAR(50) NULL DEFAULT 'wax',
    `collected` BIGINT NULL DEFAULT 0,
    `chunks_per_emit` BIGINT NULL DEFAULT 1,
    `chunk_size_likelihood` LONGTEXT NULL,
    `chunk_size_amount` LONGTEXT NULL,
    `active_duration` BIGINT NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `level_pickup__unique_user_level_pickup` (`user_id`, `level`, `emitter_name`, `event_name`),
    CONSTRAINT `level_pickup__fk_level_pickup_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `lootbox` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `lootbox_id` VARCHAR(100) NOT NULL,
    `lootbox_type` VARCHAR(50) NOT NULL,
    `quantity` BIGINT NULL DEFAULT 1,
    `acquired_at` BIGINT NOT NULL,
    `expires_at` BIGINT NULL,
    `opened` BOOLEAN NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `lootbox__fk_lootbox_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `message` (
    `id` VARCHAR(255) NOT NULL,
    `user_id` VARCHAR(36) NOT NULL,
    `received_at` BIGINT NULL,
    `created_at` BIGINT NULL,
    `updated_at` BIGINT NULL,
    PRIMARY KEY (`id`, `user_id`),
    KEY `idx_message_user_id` (`user_id`),
    KEY `idx_message_received_at` (`received_at`),
    CONSTRAINT `message__fk_message_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `player_quest` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `quest_name` VARCHAR(100) NOT NULL,
    `quest_id` VARCHAR(36) NOT NULL,
    `quest_status` VARCHAR(20) NOT NULL,
    `start_time` BIGINT NOT NULL,
    `expiry_time` BIGINT NOT NULL,
    `status` VARCHAR(50) NULL DEFAULT '',
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `player_quest__uq_quest_id` (`quest_id`),
    CONSTRAINT `player_quest__fk_player_quest_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `resource_token` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `token` LONGTEXT NOT NULL,
    `host` VARCHAR(255) NOT NULL DEFAULT 'sky.resources.cdn.thatgamecompany.com',
    `prefix` VARCHAR(255) NULL DEFAULT '',
    `status` VARCHAR(50) NULL DEFAULT 'OK',
    `created_at` DATETIME(6) NULL,
    `expires_at` DATETIME(6) NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `resource_token__fk_resource_token_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `season_quest` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `date` VARCHAR(10) NOT NULL,
    `daily_quest_def_id` VARCHAR(50) NOT NULL,
    `stat_type` VARCHAR(50) NOT NULL,
    `start_value` DOUBLE NULL,
    `activated` BOOLEAN NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `season_quest__unique_user_daily_quest` (`user_id`, `date`, `daily_quest_def_id`),
    CONSTRAINT `season_quest__fk_season_quest_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `season_quest_reward` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `date` VARCHAR(10) NOT NULL,
    `daily_quest_def_id` VARCHAR(50) NOT NULL,
    `rewarded` BOOLEAN NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `season_quest_reward__unique_user_daily_quest_reward` (`user_id`, `date`, `daily_quest_def_id`),
    CONSTRAINT `season_quest_reward__fk_season_quest_reward_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `season_unlock` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `unlock_type` VARCHAR(50) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `created_at` BIGINT NULL DEFAULT 0,
    `ack` BOOLEAN NULL DEFAULT 0,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `season_unlock__unique_user_season_unlock` (`user_id`, `name`),
    CONSTRAINT `season_unlock__fk_season_unlock_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `serendipity_match` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `matched_user_id` VARCHAR(36) NOT NULL,
    `match_type` VARCHAR(50) NOT NULL,
    `match_score` DOUBLE NULL DEFAULT 0.0,
    `matched_at` BIGINT NOT NULL,
    `expires_at` BIGINT NULL,
    `status` VARCHAR(20) NULL DEFAULT 'active',
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `serendipity_match__fk_serendipity_match_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `serendipity_match__fk_serendipity_match_2` FOREIGN KEY (`matched_user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `server_assignment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `server_uri` VARCHAR(255) NOT NULL,
    `move_ts` BIGINT NOT NULL,
    `signature` VARCHAR(64) NOT NULL,
    `sig` VARCHAR(64) NOT NULL,
    `ps_only` BOOLEAN NULL DEFAULT 0,
    `platform_filter` BIGINT NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `server_assignment__fk_server_assignment_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `shop_cost_currency` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `shop_id` BIGINT NOT NULL,
    `cost` BIGINT NOT NULL,
    `currency_type` VARCHAR(50) NOT NULL,
    `index` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `shop_cost_currency__fk_shop_cost_currency_1` FOREIGN KEY (`shop_id`) REFERENCES `generic_shop_def` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `shop_unlock_requirement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `shop_id` BIGINT NOT NULL,
    `requirement` VARCHAR(100) NOT NULL,
    `index` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `shop_unlock_requirement__fk_shop_unlock_requirement_1` FOREIGN KEY (`shop_id`) REFERENCES `generic_shop_def` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `social_feed_post` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `social_feed_id` VARCHAR(36) NOT NULL,
    `pool_type` VARCHAR(50) NOT NULL,
    `pool_name` VARCHAR(100) NOT NULL,
    `message` LONGTEXT NOT NULL,
    `created_at` BIGINT NOT NULL,
    `expire_at` BIGINT NOT NULL,
    `likes_count` BIGINT NULL DEFAULT 0,
    `comments_count` BIGINT NULL DEFAULT 0,
    `report_count` BIGINT NULL DEFAULT 0,
    `hide_count` BIGINT NULL DEFAULT 0,
    `attempt_count` BIGINT NULL DEFAULT 0,
    `succeed_count` BIGINT NULL DEFAULT 0,
    `is_poisoned` BOOLEAN NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `social_feed_post__uq_social_feed_id` (`social_feed_id`),
    KEY `idx_social_feed_user_id` (`user_id`),
    KEY `idx_social_feed_pool` (`pool_type`, `pool_name`),
    KEY `idx_social_feed_expire` (`expire_at`),
    KEY `idx_social_feed_pool_expire` (`pool_type`, `pool_name`, `expire_at`, `created_at` DESC),
    CONSTRAINT `social_feed_post__fk_social_feed_post_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `star_tag_link` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `tag_name` VARCHAR(100) NOT NULL,
    `linked_item` VARCHAR(100) NOT NULL,
    `linked_at` BIGINT NOT NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `star_tag_link__fk_star_tag_link_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `status_unlock` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `unlock_type` VARCHAR(50) NOT NULL DEFAULT 'level',
    `ack` BOOLEAN NULL DEFAULT 0,
    `unlocked_at` BIGINT NOT NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `status_unlock__unique_user_unlock` (`user_id`, `name`),
    CONSTRAINT `status_unlock__fk_status_unlock_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `unlock_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `unlock_type` VARCHAR(50) NOT NULL,
    `ack` BOOLEAN NULL DEFAULT 0,
    `created_at` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `unlock_item__unique_user_unlock_item` (`user_id`, `name`),
    CONSTRAINT `unlock_item__fk_unlock_item_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_buff` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `buff_id` VARCHAR(50) NOT NULL,
    `buff_type` VARCHAR(50) NOT NULL,
    `value` DOUBLE NULL DEFAULT 0.0,
    `duration` BIGINT NULL DEFAULT 0,
    `expires_at` DATETIME(6) NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `user_buff__unique_user_buff` (`user_id`, `buff_id`),
    CONSTRAINT `user_buff__fk_user_buff_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_checkpoint` (
    `user_id` VARCHAR(36) NOT NULL,
    `checkpoints` LONGTEXT NULL DEFAULT ('[]'),
    PRIMARY KEY (`user_id`),
    CONSTRAINT `user_checkpoint__fk_user_checkpoint_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_consumable` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `consumable_id` BIGINT NOT NULL,
    `cooldown_until` BIGINT NULL DEFAULT 0,
    `quantity` BIGINT NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `user_consumable__unique_user_consumable` (`user_id`, `consumable_id`),
    CONSTRAINT `user_consumable__fk_user_consumable_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_currency` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `candles` BIGINT NULL DEFAULT 0,
    `heart` BIGINT NULL DEFAULT 0,
    `heart_wax` BIGINT NULL DEFAULT 0,
    `prestige` BIGINT NULL DEFAULT 0,
    `prestige_vip` BIGINT NULL DEFAULT 0,
    `prestige_wax` BIGINT NULL DEFAULT 0,
    `season_candle` BIGINT NULL DEFAULT 0,
    `season_wax` BIGINT NULL DEFAULT 0,
    `season_wax_14` BIGINT NULL DEFAULT 0,
    `season_heart` BIGINT NULL DEFAULT 0,
    `season_pass_token` BIGINT NULL DEFAULT 0,
    `vip` BIGINT NULL DEFAULT 0,
    `wax` BIGINT NULL DEFAULT 3,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `user_currency__fk_user_currency_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_data` (
    `user_id` VARCHAR(36) NOT NULL,
    `data` LONGTEXT NOT NULL DEFAULT (''),
    `data_time` BIGINT NULL DEFAULT 0,
    `data_version` BIGINT NULL DEFAULT 3,
    `updated_at` BIGINT NULL,
    PRIMARY KEY (`user_id`),
    CONSTRAINT `user_data__fk_user_data_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_initialization` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `is_initialized` BOOLEAN NULL DEFAULT 0,
    `created_at` BIGINT NULL,
    `updated_at` BIGINT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `user_initialization__uq_user_id` (`user_id`),
    KEY `idx_user_initialization_user_id` (`user_id`),
    CONSTRAINT `user_initialization__fk_user_initialization_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_online_status` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `friend_id` VARCHAR(36) NOT NULL,
    `is_online` BOOLEAN NULL DEFAULT 0,
    `last_seen` DATETIME(6) NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `user_online_status__fk_user_online_status_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `user_online_status__fk_user_online_status_2` FOREIGN KEY (`friend_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_outfit` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `wing_tex` BIGINT NULL DEFAULT 0,
    `wing_pat` BIGINT NULL DEFAULT 0,
    `wing_mask` BIGINT NULL DEFAULT 0,
    `wing_id` BIGINT NULL DEFAULT 2245279351,
    `voice` BIGINT NULL DEFAULT 9,
    `seed` BIGINT NULL DEFAULT 16515,
    `scale` DOUBLE NULL,
    `refreshversion` BIGINT NULL DEFAULT 0,
    `prop_tex` BIGINT NULL DEFAULT 0,
    `prop_pat` BIGINT NULL DEFAULT 0,
    `prop_mask` BIGINT NULL DEFAULT 0,
    `prop_id` BIGINT NULL DEFAULT 2035109393,
    `neck_tex` BIGINT NULL DEFAULT 0,
    `neck_pat` BIGINT NULL DEFAULT 0,
    `neck_mask` BIGINT NULL DEFAULT 0,
    `neck_id` BIGINT NULL DEFAULT 3800884691,
    `mask_tex` BIGINT NULL DEFAULT 0,
    `mask_pat` BIGINT NULL DEFAULT 0,
    `mask_mask` BIGINT NULL DEFAULT 0,
    `mask_id` BIGINT NULL DEFAULT 3663390882,
    `horn_tex` BIGINT NULL DEFAULT 0,
    `horn_pat` BIGINT NULL DEFAULT 0,
    `horn_mask` BIGINT NULL DEFAULT 0,
    `horn_id` BIGINT NULL DEFAULT 3680499229,
    `height` DOUBLE NULL DEFAULT 1.9818411339409865,
    `hat_tex` BIGINT NULL DEFAULT 0,
    `hat_pat` BIGINT NULL DEFAULT 0,
    `hat_mask` BIGINT NULL DEFAULT 0,
    `hat_id` BIGINT NULL DEFAULT 1470462579,
    `hair_tex` BIGINT NULL DEFAULT 0,
    `hair_pat` BIGINT NULL DEFAULT 0,
    `hair_mask` BIGINT NULL DEFAULT 0,
    `hair_id` BIGINT NULL DEFAULT 1229053584,
    `feet_tex` BIGINT NULL DEFAULT 0,
    `feet_pat` BIGINT NULL DEFAULT 0,
    `feet_mask` BIGINT NULL DEFAULT 0,
    `feet_id` BIGINT NULL DEFAULT 1532093990,
    `face_tex` BIGINT NULL DEFAULT 0,
    `face_pat` BIGINT NULL DEFAULT 0,
    `face_mask` BIGINT NULL DEFAULT 0,
    `face_id` BIGINT NULL DEFAULT 4267756678,
    `body_tex` BIGINT NULL DEFAULT 0,
    `body_pat` BIGINT NULL DEFAULT 0,
    `body_mask` BIGINT NULL DEFAULT 0,
    `body_id` BIGINT NULL DEFAULT 3691343236,
    `attitude` VARCHAR(10) NULL DEFAULT '0',
    `arms_id` BIGINT NULL DEFAULT 0,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `user_outfit__uq_user_id` (`user_id`),
    CONSTRAINT `user_outfit__fk_user_outfit_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_pickup` (
    `user_id` VARCHAR(36) NOT NULL,
    `pickups` LONGTEXT NULL DEFAULT ('[]'),
    PRIMARY KEY (`user_id`),
    CONSTRAINT `user_pickup__fk_user_pickup_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_rank` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `social_rank` DOUBLE NULL DEFAULT 0.0,
    `is_shepherd` BOOLEAN NULL DEFAULT 0,
    `is_beginner` BOOLEAN NULL DEFAULT 0,
    `created_at` DATETIME(6) NULL,
    `updated_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `user_rank__uq_user_id` (`user_id`),
    CONSTRAINT `user_rank__fk_user_rank_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_survey` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `survey_id` BIGINT NOT NULL,
    `completed` BOOLEAN NULL DEFAULT 0,
    `completed_at` DATETIME(6) NULL,
    `created_at` DATETIME(6) NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `user_survey__unique_user_survey` (`user_id`, `survey_id`),
    CONSTRAINT `user_survey__fk_user_survey_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `user_survey__fk_user_survey_2` FOREIGN KEY (`survey_id`) REFERENCES `survey` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_trust_group` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `group_id` VARCHAR(100) NOT NULL,
    `trust_level` BIGINT NULL DEFAULT 1,
    `joined_at` DATETIME(6) NULL,
    `is_active` BOOLEAN NULL DEFAULT 1,
    PRIMARY KEY (`id`),
    UNIQUE KEY `user_trust_group__unique_user_trust_group` (`user_id`, `group_id`),
    CONSTRAINT `user_trust_group__fk_user_trust_group_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `user_trust_group__fk_user_trust_group_2` FOREIGN KEY (`group_id`) REFERENCES `trust_group_def` (`group_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_unlocks` (
    `user_id` VARCHAR(36) NOT NULL,
    `unlocks` LONGTEXT NULL DEFAULT ('[]'),
    PRIMARY KEY (`user_id`),
    CONSTRAINT `user_unlocks__fk_user_unlocks_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `user_wing_buff` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `name` VARCHAR(255) NOT NULL,
    `collected` BOOLEAN NULL DEFAULT 0,
    `deposited` BOOLEAN NULL DEFAULT 0,
    `last_conversion` BIGINT NULL DEFAULT 0,
    `deposit_id` BIGINT NULL DEFAULT 0,
    `created_at` BIGINT NULL,
    `updated_at` BIGINT NULL,
    PRIMARY KEY (`id`),
    KEY `ix_user_id` (`user_id`),
    UNIQUE KEY `user_wing_buff__uq_user_wing_buff` (`user_id`, `name`),
    KEY `idx_user_wing_buff_user_id` (`user_id`),
    CONSTRAINT `user_wing_buff__fk_user_wing_buff_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `quest_stat` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `quest_id` VARCHAR(36) NOT NULL,
    `stat_type` VARCHAR(100) NOT NULL,
    `stat_category` VARCHAR(50) NOT NULL,
    `value` BIGINT NOT NULL,
    `updated` VARCHAR(50) NULL,
    `updated_epoch` BIGINT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `quest_stat__fk_quest_stat_1` FOREIGN KEY (`quest_id`) REFERENCES `player_quest` (`quest_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS `social_feed_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` VARCHAR(36) NOT NULL,
    `social_feed_id` VARCHAR(36) NOT NULL,
    `created_at` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `social_feed_like__unique_user_feed_like` (`user_id`, `social_feed_id`),
    KEY `idx_social_feed_like_user` (`user_id`),
    KEY `idx_social_feed_like_feed` (`social_feed_id`),
    CONSTRAINT `social_feed_like__fk_social_feed_like_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `social_feed_like__fk_social_feed_like_2` FOREIGN KEY (`social_feed_id`) REFERENCES `social_feed_post` (`social_feed_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

-- Restore the missing side of previously established friendships.
INSERT INTO friendship (user_id, friend_id, status, created_at, updated_at)
SELECT f.friend_id, f.user_id, 'active', f.created_at, f.updated_at
FROM friendship f
WHERE f.status = 'active' AND NOT EXISTS (
    SELECT 1 FROM friendship r WHERE r.user_id = f.friend_id AND r.friend_id = f.user_id
);
