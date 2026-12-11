# LaServer 接口清单与实机测试报告

- **服务器地址**：`https://192.168.1.99:8443`（默认端口亦支持 `443`）
- **实机测试设备**：`24129PN74C`（小米 15 / Android / 客户端版本 `Sky-Live 0.13.4.170388`）
- **接口总计**：190 个接口方法（累计实机 HTTP 200：56 个，尚无实机成功记录：134 个）
- **标记说明**：`✅` 表示已在实机联机过程中真实请求并返回 `HTTP 200`；`⬜` 表示尚无实机 HTTP 200 记录。

2026-12-11 核对：本次访问日志覆盖 51 个返回 HTTP 200 的游戏接口方法，其中 48 个已有记录，新增购买烛火（buy_candle_wax）、赠送蜡烛（give_candle）和设置好友昵称（set_friend_name）。同一方法的路由别名合并计数。好友修复后的双端界面显示仍待实机确认。

**17:26 实机复核**：持久化访问日志截至 17:11:02，可核对累计统计中的 51 个接口方法。随后在面板最近请求中，17:26:40 来自局域网客户端的 `POST /account/set_achievement_stats` 返回 HTTP 200，该接口此前已打勾。本轮新增 0 个，累计仍为 56 个。17:25 的版本查询来自开服电脑。LaRoom 的进图记录单独用于验证 UDP 联机，好友树解锁后的双端显示与聊天正文仍待确认。

## AccountAchievementController（账号成就）
> 成就列表、成就定义与成就统计接口

| 请求                                             | 传入参数                                   | 返回参数                                                                      | 功能        | 实机测试 |
| ---------------------------------------------- | -------------------------------------- | ------------------------------------------------------------------------- | --------- | :--: |
| `POST /account/get_achievement_stats_tracking` | `user`, `user_id`, `session`           | `type`, `value`, `update`, `achievement_stats`                            | 获取成就统计追踪  |  ⬜   |
| `POST /account/set_achievement_stats`          | `user`, `session`, `achievement_stats` | `achievement_stats`                                                       | 上报并更新成就统计 |  ✅   |
| `POST /account/get_achievements`               | `user`, `user_id`, `session`           | `id`, `name`, `description`, `unlocked_at`, `progress`, `completed` 等 7 项 | 获取账号成就列表  |  ✅   |
| `POST /account/get_achievement_stats`          | `user`, `user_id`, `session`           | `achievement_stats`                                                       | 获取账号成就统计  |  ✅   |
| `POST /account/get_achievement_defs`           | `user`, `user_id`, `session`           | `id`, `name`, `description`, `icon_url`, `category`, `points` 等 11 项      | 获取成就定义    |  ⬜   |

## AccountAuthController（账号认证）
> 账号创建与登录鉴权接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/auth/create` | `type`, `device_name`, `device_token`, `production`, `tos_version`, `device_key` 等 9 项 | `authinfo`, `session`, `resource_list`, `authorization_required` | 创建账号（新版客户端） | ✅ |
| `POST /account/create` | `device_name`, `language`, `tos_version`, `link_external`, `device_key`, `sig_ts` 等 8 项 | `user`, `device`, `key`, `session`, `resource_list` | 创建账号（兼容旧版客户端） | ⬜ |
| `POST /account/auth/login` | `user`, `device`, `key`, `type`, `device_name`, `request_recovery_token` | `result`, `message`, `user_id`, `authinfo`, `session`, `websocket_url` 等 9 项 | 账号登录（新版客户端） | ✅ |
| `POST /account/login` | `user`, `device`, `key`, `type`, `device_name`, `request_recovery_token` | `user`, `device`, `key`, `session`, `resource_list`, `user_id` 等 11 项 | 账号登录（兼容旧版客户端） | ⬜ |

## AccountClientConfigController（客户端配置与状态）
> MOTD、设备能力、版本、活动日程、地图与视频定义等接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/get_motd` | 无 | `motd_timestamp`, `motd_season_start`, `motd_season_end`, `url`, `motd`, `motd_title` 等 8 项 | 获取每日消息 (MOTD) | ✅ |
| `POST /account/device_capabilities/lookup` | `user`, `device_desc` | `device_capabilities` | 查询设备能力与授权状态 | ✅ |
| `POST /account/get_latest_build_version` | `HTTP 请求体/头` | `version`, `tos_url`, `pp_url`, `latest_build_version`, `min_gpu_rating`, `maintenance_mode` 等 12 项 | 获取最新构建版本 | ✅ |
| `POST /account/get_vars` | 无 | `vars` | 获取服务端全局开关变量 | ✅ |
| `POST /account/support/has_reply` | `user`, `user_id`, `session` | `result` | 检查客服回复状态 | ✅ |
| `POST /account/get_questionnaires` | `user`, `user_id`, `session` | `result` | 获取问卷列表 | ⬜ |
| `POST /account/get_surveys` | `user`, `user_id`, `session` | `id`, `title`, `description`, `type`, `start_date`, `end_date` 等 7 项 | 获取调查问卷 | ✅ |
| `POST /account/star/get` | `user`, `user_id`, `session` | `get_star_tag_defs`, `star_tag_links` | 获取星标标签定义与用户链接 | ✅ |
| `POST /account/get_event_schedule` | `HTTP 请求体/头` | `base_time`, `events`, `server_time`, `valid_until`, `event_schedule` | 获取活动日程 | ✅ |
| `POST /account/get_questionnaire_groups` | 无 | `get_questionnaire_groups` | 获取问卷分组 | ⬜ |
| `POST /account/get_map_defs` | 无 | JSON 响应 | 获取地图定义 | ⬜ |
| `POST /account/get_video_defs` | `user`, `user_id`, `session` | `video_defs`, `video_schedule` | 获取视频定义与排期 | ⬜ |
| `POST /account/get_radiance_spawn_defs` | 无 | JSON 响应 | 获取光辉刷新点定义 | ⬜ |
| `POST /account/remote_config/upload` | `user`, `user_id`, `session` | `result` | 上传远程配置 | ⬜ |
| `POST /account/translate` | 无 | `result`, `user_id`, `end_date`, `type`, `remaining_seconds`, `remaining_days` 等 127 项 | 翻译接口占位 | ⬜ |

## AccountEconomyController（账号经济）
> 货币查询、活动代币、锻造率与蜡烛锻造接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/get_currency` | `user`, `user_id`, `session` | `currency` | 获取用户货币余额 | ✅ |
| `POST /account/get_event_currency_defs` | `user`, `user_id`, `session` | `event_currency_defs` | 获取活动货币定义 | ⬜ |
| `POST /account/get_forge_rates` | `user`, `user_id`, `session` | `forge_rates` | 获取玩家锻造档位 | ✅ |
| `POST /account/redeem_reward` | `user`, `session`, `id` | `result` | 兑换奖励（新手礼物等） | ⬜ |
| `POST /account/get_currency_defs` | 无 | `currency_defs` | 获取货币定义（旧版兼容） | ⬜ |
| `POST /account/get_event_currency` | 无 | `event_currency` | 获取活动货币（旧版兼容） | ⬜ |
| `POST /account/ack_forge_rate_reset` | 无 | `result`, `update_forge_rates` | 确认锻造率重置 | ✅ |
| `POST /account/buy_candle_wax` | `user`, `user_id`, `session`, `cost`, `count`, `forge_currency` 等 8 项 | `result`, `currency`, `update_forge_rates`, `code`, `source_type`, `current` 等 17 项 | 锻造蜡烛 / 熔炼烛火 | ✅ |

## AccountGeonoteController（账号留言（Geonote））
> 神龛/任务点留言与 Bug 反馈留言接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/get_user_geonotes`<br>`POST /account/geonote/get_user_geonotes` | `user`, `session`, `level_id`, `level`, `limit`, `n` | JSON 响应 | 获取用户留言 | ✅ |
| `POST /account/geonote/request_geonotes_for_n_friends` | `user`, `session`, `level_id`, `level`, `limit`, `n` | JSON 响应 | 请求 N 位好友的留言 | ✅ |
| `POST /account/geonote/create_geonote2`<br>`POST /account/create_geonote2` | `user`, `session`, `message`, `msg`, `content`, `text` 等 22 项 | JSON 响应 | 创建任务/神龛留言 | ⬜ |
| `POST /account/geonote/create_bug_report_geonote`<br>`POST /account/create_bug_report_geonote` | `user`, `session`, `message`, `msg`, `content`, `text` 等 22 项 | JSON 响应 | 创建 Bug 反馈留言 | ⬜ |
| `POST /account/geonote/social_geonote2`<br>`POST /account/social_geonote2` | `user`, `session`, `geonote_id`, `id`, `message`, `msg` 等 11 项 | `result` | 留言互动（点赞/隐藏/举报/表情） | ⬜ |
| `POST /account/geonote/delete_geonote`<br>`POST /account/delete_geonote` | `user`, `session`, `geonote_id`, `id`, `message`, `msg` 等 11 项 | `result` | 删除留言 | ⬜ |
| `POST /account/geonote/delete_bug_report_geonote`<br>`POST /account/delete_bug_report_geonote` | `user`, `session`, `geonote_id`, `id`, `message`, `msg` 等 11 项 | `result` | 删除 Bug 反馈留言 | ⬜ |
| `POST /account/geonote/edit_message_geonote`<br>`POST /account/edit_message_geonote` | `user`, `session`, `geonote_id`, `id`, `message`, `msg` 等 11 项 | `result`, `geonote` | 编辑留言内容 | ⬜ |
| `POST /account/geonote/request_n_bug_report_geonotes`<br>`POST /account/request_n_bug_report_geonotes` | `user`, `session`, `level_id`, `level`, `limit`, `n` | `result`, `geonote` | 获取 Bug 反馈留言列表 | ⬜ |

## AccountInventoryController（物品与装扮库存）
> 消耗品、魔法、Buff、光翼、动作、解锁、神坛、装扮与关卡拾取接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/consumable/get_consumable_defs` | 无 | `get_consumable_defs` | 获取魔法（消耗品）定义 | ✅ |
| `POST /account/consumable/get_consumables` | `user`, `user_id`, `session` | JSON 响应 | 获取用户消耗品背包 | ⬜ |
| `POST /account/consumable/get_consumables1` | `user`, `user_id`, `session` | JSON 响应 | 获取用户消耗品背包（v1） | ✅ |
| `POST /account/consumable/consume_item1` | `user`, `session`, `consumable_id`, `consumable_name`, `item_name`, `name` 等 7 项 | `consume_item`, `get_buffs`, `get_buffs_sign`, `get_consumables`, `shared_results`, `new_height` | 使用魔法（消耗品） | ⬜ |
| `POST /account/get_unlocks` | `user`, `user_id`, `session` | `name`, `type`, `ack`, `created_at`, `upgrade_dye`, `unlocks` 等 7 项 | 获取用户解锁物品列表 | ✅ |
| `POST /account/ack_unlock` | `user`, `session`, `name` | `result`, `type`, `name`, `created_at`, `ack`, `update_unlocks` | 确认解锁物品 | ⬜ |
| `POST /account/get_collectibles` | `user`, `user_id`, `session` | `collectibles` | 获取收藏品（动作）列表 | ✅ |
| `POST /account/collect_collectible` | `user`, `session`, `name`, `carrying` | `collectibles` | 收集/升级收藏品（动作） | ⬜ |
| `POST /account/ack_collectible` | 无 | JSON 响应 | 确认收藏品 | ⬜ |
| `POST /account/wing_buffs/get` | `user`, `user_id`, `session` | `result`, `wing_buffs` | 获取光翼列表 | ✅ |
| `POST /account/wing_buffs/collect` | `user`, `session`, `name`, `names` | `collected`, `result` | 收集光翼 | ⬜ |
| `POST /account/wing_buffs/drop` | `user`, `session`, `name`, `names` | `collected`, `result` | 掉落光翼 | ⬜ |
| `POST /account/wing_buffs/deposit` | `user`, `session`, `name_deposit_id_pairs` | `collected`, `deposit_id`, `deposited`, `name` | 献祭光翼 | ⬜ |
| `POST /account/wing_buffs/convert` | `user`, `user_id`, `session` | `result`, `currency`, `wing_buffs`, `converted` | 光翼折算升华蜡烛 | ⬜ |
| `POST /account/buff/get_buff_defs` | 无 | `get_buff_defs` | 获取 Buff 定义 | ✅ |
| `POST /account/buff/get_buffs1` | `user`, `user_id`, `session` | JSON 响应 | 获取当前生效 Buff（v1） | ✅ |
| `POST /account/buff/get_buffs` | `user`, `user_id`, `session` | JSON 响应 | 获取当前生效 Buff | ⬜ |
| `POST /account/buff/remove_buff1`<br>`POST /account/buff/remove_buff` | `user`, `session`, `buff_id`, `id`, `buff_name` | `remove_buff` | 移除 Buff | ⬜ |
| `POST /account/get_checkpoints` | `user`, `user_id`, `session` | `checkpoints` | 获取神坛检查点 | ✅ |
| `POST /account/set_checkpoint` | `user`, `session`, `level_id`, `level_hash`, `bst_id`, `states` | `user`, `level_hash`, `bst_id`, `states`, `is_furthest`, `level_id` 等 8 项 | 更新神坛检查点 | ✅ |
| `POST /account/get_outfit` | `user`, `user_id`, `session` | `result`, `set_outfit` | 获取当前装扮 | ✅ |
| `POST /account/set_outfit` | `user`, `session`, `outfit` | `result` | 保存当前装扮 | ⬜ |
| `POST /account/get_remote_outfit` | `user`, `session`, `target`, `target_user`, `remote_user` | `result`, `get_remote_outfit`, `serendipity_types` | 获取目标玩家外观装扮 | ✅ |
| `POST /account/get_level_pickups` | `user`, `session`, `level` | `emitter_name`, `events`, `preactive_duration`, `pool_name`, `pool_amount`, `last_chunk_seq` 等 18 项 | 获取关卡拾取物与发射器 | ✅ |
| `POST /account/collect_pickup_batch` | `user`, `session`, `level_id`, `pickup_ids`, `global_pickup_ids` | `result`, `error`, `global_pickups`, `pickups`, `level`, `pickup_emitters` 等 53 项 | 批量收集关卡烛火 | ⬜ |

## AccountMessageController（账号消息与赠礼）
> 待收消息轮询、聊天指令、送蜡烛与领取礼物接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/get_pending_messages` | `user`, `session`, `wait` | `type`, `sender_id`, `msg_id`, `msg`, `ch`, `timestamp` | 获取待收消息（支持长轮询） | ✅ |
| `POST /account/chat/send` | `user`, `session`, `msg`, `chat_msg`, `message`, `ch` 等 12 项 | `result`, `type`, `sender_id`, `msg_id`, `ch`, `timestamp` | 发送聊天消息或GM指令 | ⬜ |
| `POST /account/send`<br>`POST /account/send_message` | `user`, `session`, `msg`, `chat_msg`, `message`, `ch` 等 12 项 | `result`, `timestamp`, `type`, `sender_id`, `msg_id`, `ch` 等 8 项 | 发送消息或好友赠礼 | ⬜ |
| `POST /account/give_candle` | `user`, `session`, `recv_user`, `receiver`, `to`, `ability_id` 等 9 项 | `result`, `applied`, `target_player`, `xp_delta`, `xp`, `tier` 等 14 项 | 送蜡烛（加好友/解锁好友树节点） | ✅ |
| `POST /account/claim_message_gift`<br>`POST /account/claim_message_gifts` | `user`, `session`, `from_id`, `gift_id`, `gift_ids`, `messages` 等 7 项 | `result`, `currency`, `set_recvd_messages`, `set_app_badge_number`, `get_buffs`, `get_buffs_sign` 等 35 项 | 领取好友赠礼 | ⬜ |

## AccountProfileController（账号资料与存档）
> 用户等级、存档读取同步、角标与设备 Token 接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/get_rank` | `user`, `user_id`, `session` | `social`, `is_shepherd`, `is_beginner`, `set_rank` | 获取用户社交等级 | ✅ |
| `POST /account/userdata` | `user`, `session`, `time`, `version`, `data` | JSON 响应 | 获取（并按需保存）用户存档 | ✅ |
| `POST /account/sync_user_data` | `user`, `session`, `time`, `version`, `data` | JSON 响应 | 同步用户存档 | ⬜ |
| `POST /account/get_app_badge_number` | `user`, `user_id`, `session` | `set_app_badge_number` | 获取应用角标数量 | ✅ |
| `POST /account/set_device_token` | 无 | `user_id`, `end_date`, `type`, `remaining_seconds`, `remaining_days`, `baninfo` 等 11 项 | 设置推送设备 Token | ⬜ |

## AccountQuestController（账号任务与季节）
> 季节开始/结算、季节任务与世界任务奖励接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/get_daily_quests` | 无 | `daily_quests` | 获取每日任务（旧版兼容） | ⬜ |
| `POST /account/get_weekly_quests` | 无 | `weekly_quests` | 获取每周任务（旧版兼容） | ⬜ |
| `POST /account/get_season_quests_v2` | 无 | `season_quests`, `has_season_quests_rewards` | 获取季节任务 v2（旧版兼容） | ⬜ |
| `POST /account/get_season_pass_defs` | 无 | `season_pass_defs` | 获取季卡定义（旧版兼容） | ⬜ |
| `POST /account/quest/get_quest_defs` | 无 | JSON 响应 | 获取任务定义表 | ⬜ |
| `POST /account/season_finalize` | `user`, `user_id`, `session` | `type`, `name`, `created_at`, `ack`, `currency`, `update_forge_rates` 等 7 项 | 季节结算与货币转换 | ⬜ |
| `POST /account/season_start` | `user`, `user_id`, `session` | `result` | 季节开启检查 | ⬜ |
| `POST /account/activate_season_quest` | `user`, `session`, `quest_id`, `in_season` | `activated`, `quest_id`, `start_value`, `season_quest_activated` | 激活季节/每日任务 | ⬜ |
| `POST /account/claim_season_quest_reward` | `user`, `session`, `quest_id`, `in_season` | `daily_quest_def_id`, `date`, `rewarded`, `currency`, `has_season_quests_rewards`, `season_quest_claim_result` | 领取季节/每日任务奖励 | ⬜ |
| `POST /account/get_season_quests` | `user`, `user_id`, `session` | `date`, `daily_quest_def_id`, `stat_type`, `start_value`, `activated`, `rewarded` 等 8 项 | 获取当日季节/每日任务列表 | ⬜ |
| `POST /account/get_account_world_quests` | `user`, `user_id`, `session` | `set_world_quests` | 获取账号世界任务状态 | ✅ |
| `POST /account/claim_quest_reward` | `user`, `session`, `name`, `bonus_percent`, `reward_event_name` | `cooldown_over_time`, `ever_completed`, `world_quest_def_id`, `bonus_amount`, `bonus_wax_amount`, `currency` 等 10 项 | 领取世界任务奖励 | ⬜ |

## AccountRelationshipController（好友与社交关系）
> 好友列表、星盘、屏蔽、邀请码与信任关系接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/get_blocked_friends` | `user`, `session`, `page_max`, `page_offset`, `players`, `max` 等 7 项 | `blocked`, `local_blocked`, `friends`, `page_next`, `page_prev`, `set_blocked_friends` | 获取黑名单好友列表 | ⬜ |
| `POST /account/set_friend_name` | `user`, `session`, `friend`, `name` | `result`, `update_friends` | 设置好友备注名 | ✅ |
| `POST /account/set_friend_block` | `user`, `session`, `friend`, `blocked` | `result`, `abilities`, `created_at`, `friend_id`, `hints`, `last_seen_outfit` 等 13 项 | 屏蔽或解除屏蔽好友 | ⬜ |
| `POST /account/get_external_friends` | `user`, `session`, `max_count` | `external_account_id`, `platform`, `nickname`, `is_connected`, `avatar`, `connected_at` 等 8 项 | 获取外部平台好友 | ✅ |
| `POST /account/serendipity/get` | `user`, `session`, `max_count` | `match_id`, `matched_user_id`, `matched_user_nickname`, `match_type`, `match_score`, `matched_at` 等 8 项 | 获取缘分匹配列表 | ✅ |
| `POST /account/get_relationship_abilities` | `user`, `user_id`, `session` | `relationship_defs` | 获取好友树关系能力定义 | ✅ |
| `POST /account/get_invites` | `user`, `user_id`, `session` | `inviter_user_id`, `token_id`, `nickname`, `friend_id`, `created`, `invites` | 获取好友邀请列表 | ✅ |
| `POST /account/get_online_friends` | `user`, `user_id`, `session` | `online_friends`, `refresh_online_friends`, `total_online`, `total_friends` | 获取在线好友列表 | ✅ |
| `POST/OPTIONS /account/get_friend_statues` | `user`, `session`, `page_max`, `page_offset`, `players`, `max` 等 7 项 | `name`, `page_index`, `friends`, `set_friend_statues`, `constellation_friend_pages` | 获取好友状态与星座分页 | ✅ |
| `POST /account/get_friends` | `user`, `session`, `page_max`, `page_offset`, `players`, `max` 等 7 项 | `set_friends`（数组）、`set_friend_count`、`result`、`user_id`、`total_friends`、`page_max`、`page_offset`、`timestamp` | 获取好友列表 | ✅ |
| `POST /account/trust/get_trust_tier_defs` | 无 | `get_trust_tier_defs` | 获取信任等级定义 | ⬜ |
| `POST /account/trust/get_trust_group_defs` | `user`, `user_id`, `session` | `group_id`, `group_name`, `description`, `min_trust_level`, `max_members`, `current_members` 等 10 项 | 获取信任群组定义 | ⬜ |
| `POST /account/trust/get_trust_activity_defs` | `user`, `user_id`, `session` | `activity_id`, `activity_name`, `description`, `activity_type`, `required_level`, `reward_points` 等 7 项 | 获取信任活动定义 | ⬜ |
| `POST /account/create_invite` | `user`, `session`, `invite_nickname` | `result`, `token_id`, `formatted_code`, `invite_nickname`, `created` | 创建好友邀请码 | ⬜ |
| `POST /account/code/verify` | `user`, `session`, `code` | `error`, `inviter_user_id`, `formatted_code`, `nickname`, `created_at`, `type` 等 8 项 | 校验好友邀请码 | ⬜ |
| `POST /account/check_invite` | `user`, `session`, `token_id`, `invite_nickname` | `inviter_user_id`, `formatted_code`, `nickname`, `created_at`, `is_available`, `invite_age_seconds` 等 10 项 | 检查邀请令牌是否存在 | ⬜ |
| `POST /account/accept_invite` | `user`, `session`, `token_id`, `invite_nickname` | `invite_result`, `result`, `token_id`, `inviter_user_id`, `friend_id` | 接受好友邀请 | ⬜ |
| `POST /account/delete_invite` | `user`, `session`, `token_id`, `invite_nickname` | `inviter_user_id`, `token_id`, `nickname`, `friend_id`, `created`, `deleted_invite` | 删除好友邀请 | ⬜ |
| `POST /account/remove_relationship_hint` | `user`, `session`, `friend`, `hint` | `result`, `update_friends`, `id`, `ability`, `pre_reqs`, `tier` 等 25 项 | 消除关系提示 (Hint) | ⬜ |

## AccountRoomController（账号房间与联机）
> 加入好友游戏、房间分配与可加入状态接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/join_friend_game` | `user`, `session`, `friend_id`, `client_changelist`, `public_ip`, `private_ip` 等 11 项 | `signature`, `sig`, `target_id`, `client_changelist`, `ps_only`, `platform_filter` 等 18 项 | 加入好友游戏 | ⬜ |
| `POST /account/find_previous_or_empty` | `user`, `session`, `server_version`, `client_version`, `force_empty`, `level_hash` | JSON 响应 | 查找上次或空闲房间 | ✅ |
| `POST /account/set_joinable` | `user`, `session`, `joinable` | `joinable`, `uri`, `move_ts`, `signature`, `sig`, `ps_only` 等 7 项 | 设置房间可加入状态 | ⬜ |

## AccountShopController（商店与兑换）
> 常规商店、先祖兑换树、宝箱、通用商店、内购与染色购买接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/get_shop` | `user`, `user_id`, `session` | `shop_items` | 获取常规商店列表 | ✅ |
| `POST /account/lootboxes/get` | `user`, `user_id`, `session` | `get_lootboxes` | 获取未开启宝箱列表 | ✅ |
| `POST /account/lootboxes/redeem_box` | `user`, `session`, `box_id`, `lootbox_id` | `result`, `currency`, `get_consumables`, `get_lootboxes` | 开启魔法宝箱 | ⬜ |
| `POST /account/get_generic_shops` | 无 | `generic_shop_defs` | 获取通用商店定义 | ✅ |
| `POST /account/iaplist` | 无 | JSON 响应 | 获取内购商品列表 | ✅ |
| `POST /account/commerce/receipt` | `user`, `session`, `target_uid`, `target_user`, `target_pid`, `target_product_id` 等 13 项 | `product_id`, `transaction_id`, `result`, `status`, `duplicate`, `granted` 等 10 项 | 校验内购凭据并发货 | ⬜ |
| `POST /account/commerce/fulfill` | `user`, `session`, `target_uid`, `target_user`, `target_pid`, `target_product_id` 等 13 项 | `errorcode`, `result`, `status`, `transaction_id`, `product_id`, `fulfilled` 等 7 项 | 确认内购订单已发货 | ⬜ |
| `POST /account/commerce/update` | `user`, `session`, `target_uid`, `target_user`, `target_pid`, `target_product_id` 等 13 项 | `errorcode`, `result`, `status`, `gifter` | 更新内购受赠方信息 | ⬜ |
| `POST/GET /account/commerce/product_info` | 无 | JSON 响应 | 获取内购商品详情 | ⬜ |
| `POST /account/get_spirit_shops` | `HTTP 请求体/头` | `spirit_shops`, `spirit_shops_total_count`, `spirit_shops_version` | 获取先祖兑换树 | ✅ |
| `POST /account/purchase_spirit_shop_item` | `user`, `session`, `unlock_id`, `item_name`, `spirit_id`, `cs_end` | `result`, `code`, `error`, `currency_type`, `required`, `available` 等 9 项 | 购买先祖兑换树物品 | ⬜ |
| `POST /account/purchase_event_buff` | `user`, `session`, `buff_id`, `event_buff_id`, `buff_name`, `item_name` 等 7 项 | `result`, `update_buffs`, `get_buffs`, `get_buffs_sign` | 购买活动 Buff | ⬜ |
| `POST /account/purchase_generic_shop_item` | `user`, `session`, `id`, `item_id`, `shop_item_id`, `generic_shop_item_id` 等 13 项 | `code`, `currency_type`, `required`, `available`, `count`, `generic_shop_purchase` 等 9 项 | 购买通用商店物品 | ⬜ |
| `POST /account/purchase_unlock` | `user`, `session`, `name`, `type`, `ack`, `cost` 等 7 项 | `result`, `currency`, `update_unlocks` | 购买解锁物品 | ⬜ |
| `POST /account/get_generic_shop_item_tracking_info` | `user`, `session`, `shop_name` | `id`, `count`, `ttl`, `generic_shop_item_tracking_info` | 获取通用商店购买追踪信息 | ⬜ |
| `POST /account/purchase_dye` | `user`, `session`, `unlock_name`, `primary_slot`, `secondary_slot` | `upgrades`, `types`, `type`, `name`, `created_at`, `ack` 等 24 项 | 购买物品染色 | ⬜ |

## AccountSocialFeedController（账号社交动态）
> 纸船/留影/留言的账号层创建、查询、点赞与删除接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /account/social_feed/create` | `user`, `session`, `pool_type`, `pool_name`, `message`, `extra_data` 等 9 项 | `result` | 创建社交动态 | ⬜ |
| `POST /account/social_feed/get_user_feeds` | `user`, `session`, `pool_type`, `pool_types`, `pool_name`, `pool_names` 等 14 项 | `feeds` | 获取用户/池子社交动态 | ⬜ |
| `POST /account/social_feed/get_curated_feeds` | `user`, `session`, `pool_type`, `pool_types`, `pool_name`, `pool_names` 等 14 项 | `followed`, `friends`, `local`, `public`, `total_available_results`, `total_followed` 等 11 项 | 获取精选社交动态 | ⬜ |
| `POST /account/social_feed/get_reactions` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `score`, `is_poisoned`, `total_hide_count`, `total_like_count`, `total_report_count`, `total_attempt_count` 等 11 项 | 获取社交动态互动统计 | ⬜ |
| `POST /account/social_feed/like` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `result` | 点赞或取消点赞社交动态 | ⬜ |
| `POST /account/social_feed/delete` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `result`, `is_poisoned`, `total_comment_count`, `total_hide_count`, `total_like_count`, `total_like_reward_message_id` 等 38 项 | 删除社交动态 | ⬜ |

## AdminFriendController（后台好友管理）
> 主控面板好友列表查询、双向增删与清空接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST/GET /admin/api/friends_list` | `user`, `keyword` | `ok`, `friend_id`, `status`, `reverse_status`, `two_way`, `nickname` 等 10 项 | 查询账号好友列表 | ⬜ |
| `POST/GET /admin/api/friends_set` | `user`, `friend`, `friend_id`, `action`, `state` | `ok`, `detail`, `action`, `user`, `friend`, `pushed` | 双向添加/删除/恢复好友 | ⬜ |
| `POST/GET /admin/api/friends_clear` | `user` | `ok`, `user`, `removed`, `removed_count`, `failed`, `type` 等 10 项 | 清空账号全部好友 | ⬜ |

## AuthController（服务认证）
> 资源服务 Token 接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/auth/api/v1/token` | 无 | JSON 响应 | 获取资源 CDN 认证 Token | ⬜ |

## InfractionController（违规状态服务）
> 账号违规处罚状态查询接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/infraction/api/v1/get_infractions_status_decorated` | `user`, `user_id`, `session` | `restricted`, `reason`, `infractions_count`, `severity`, `access_status` | 查询账号违规状态 | ⬜ |

## InventoryController（库存服务）
> 物品染色等库存扩展接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/inventory/api/v1/unlocks/remove_dye` | `user`, `session`, `unlock_name`, `upgrade_dye` | `status` | 移除物品染色方案 | ⬜ |

## MessageController（系统邮箱消息）
> 邮件列表、详情拉取、已接收与已读状态接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/message/api/v2/get_all` | `user`, `session`, `max_count` | JSON 响应 | 获取全部邮件（v2，支持按客户端版本过滤） | ⬜ |
| `POST /service/message/api/v1/get_all` | `user`, `session`, `max_count` | JSON 响应 | 获取全部邮件（v1） | ✅ |
| `POST /service/message/api/v1/get` | `user`, `session`, `messages` | JSON 响应 | 获取邮件详情 | ⬜ |
| `POST /service/message/api/v1/mark_received` | `user`, `session`, `messages` | `id`, `status` | 标记邮件已接收 | ⬜ |
| `POST /service/message/api/v1/mark_seen` | `user`, `session`, `messages` | `payload`, `headers`, `id`, `status`, `subject`, `properties` 等 18 项 | 标记邮件已读 | ✅ |

## QuestController（任务服务）
> 每日/季节任务排期、创建、进度查询与领奖接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/quest/api/v1/check_for_previous_completion` | `user`, `session`, `quest_names` | `completed_today`, `previously_completed`, `quest_name`, `results` | 检查任务是否已完成过 | ⬜ |
| `POST /service/quest/api/v1/get_player_quests` | `user`, `user_id`, `session` | `inactive`, `active`, `failed`, `succeeded`, `collected`, `canceled` 等 7 项 | 按状态分组获取玩家任务 | ⬜ |
| `POST /service/quest/api/v1/get_player_quests_by_name` | `user`, `session`, `quest_names` | `quest_id`, `quest_name`, `start_time`, `stats`, `results` | 按名称批量查询玩家任务 | ⬜ |
| `POST /service/quest/api/v1/get_quest_schedule` | 无 | `epoch`, `quest_id`, `quest_schedule` | 获取每日任务排期 | ⬜ |
| `POST /service/quest/api/v1/create` | `user`, `session`, `quest_name`, `current_time` | `success`, `stat_type`, `completion_requirements`, `init_stats`, `target_values` | 接取并创建任务 | ⬜ |
| `POST /service/quest/api/v1/update_quest` | `user`, `session`, `quest_id`, `collect`, `status` | `success`, `status`, `rewards`, `season_candle`, `quest_season_reward`, `fulfillment` 等 25 项 | 更新任务状态或领取奖励 | ⬜ |

## RecordingController（留影录制服务）
> 留影蜡烛 v1/v2 上传、查询与分块下载接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/recording/api/v1/create` | `user`, `session`, `recording_id`, `level_id`, `pool_type`, `name` 等 9 项 | `status` | 创建留影（v1） | ⬜ |
| `POST /service/recording/api/v1/get` | `user`, `session`, `recording_id`, `resource_id`, `id`, `recording` 等 7 项 | `status`, `level_id`, `recording_data`, `recording_id`, `user_id` | 获取留影（v1） | ⬜ |
| `POST /service/recording/api/v2/create` | `user`, `session`, `recording_id`, `level_id`, `pool_type`, `name` 等 9 项 | `0`, `start` | 创建留影（v2 分块首块） | ⬜ |
| `POST /service/recording/api/v2/update` | `user`, `session`, `recording_id`, `chunk`, `recording_data` | `start` | 追加留影分块（v2） | ⬜ |
| `POST /service/recording/api/v2/get` | `user`, `session`, `recording_id`, `resource_id`, `id`, `recording` 等 7 项 | `status`, `MongoID`, `recording_id`, `seek_table`, `link`, `user_id` 等 7 项 | 获取留影索引与链接（v2） | ⬜ |
| `GET /ugc/{*subpath}` | `subpath` | `status`, `recording_id`, `link`, `seek_table` | 下载留影分块文件（支持 Range） | ⬜ |

## RelationshipController（关系服务）
> 星盘分页、赠礼（心火/爱心）与关注作者接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/relationship/api/v1/get_all_friend_gist` | 无 | `get_all_friend_gist` | 获取全部好友摘要 | ⬜ |
| `POST /service/relationship/api/v1/get_follower_count` | `user`, `user_id`, `session` | `count` | 获取粉丝关注数 | ⬜ |
| `POST/OPTIONS /service/relationship/api/v1/update_friend_constellation_pages` | `user`, `session`, `pages` | JSON 响应 | 更新星盘好友分页布局 | ⬜ |
| `POST /service/relationship/api/v1/free_gifts/get_pending` | `user`, `user_id`, `session` | `set_sent_free_gifts`, `set_recvd_free_gifts` | 获取待处理赠礼列表 | ⬜ |
| `POST/OPTIONS /service/relationship/api/v1/free_gifts/send` | `user`, `session`, `target`, `recv_user`, `to`, `gift_type` | `result`, `sent_free_gift` | 赠送心火或爱心 | ⬜ |
| `POST /service/relationship/api/v1/free_gifts/claim` | `user`, `session`, `from_id`, `gift_id` | `result`, `update_currency`, `delete_claimed_free_gift`, `get_buffs`, `get_buffs_sign`, `set_app_badge_number` | 领取好友赠礼 | ⬜ |
| `POST /service/relationship/api/v1/add_follow` | `user`, `session`, `creator`, `nickname` | `result` | 关注纸船作者 | ⬜ |
| `POST /service/relationship/api/v1/set_follow_name` | `user`, `session`, `creator`, `nickname` | `result` | 修改关注者昵称 | ⬜ |
| `POST /service/relationship/api/v1/delete_follow` | `user`, `session`, `creator`, `nickname` | `number_deleted`, `name`, `page_index`, `friends`, `constellation_friend_pages`, `pages` 等 22 项 | 取消关注纸船作者 | ⬜ |

## ReservationController（座位预约服务）
> 长椅/音乐会等活动座位预约接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/reservation/api/v1/reserve` | 无 | `status`, `msg`, `timestamp`, `hmac`, `bench_id`, `seat_id` 等 12 项 | 预约座位 | ⬜ |

## SocialFeedController（社交动态服务）
> 纸船/留影蜡烛/共享空间留言服务接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/social-feed/api/v2/get_curated_feeds` | `user`, `session`, `pool_type`, `pool_types`, `pool_name`, `pool_names` 等 14 项 | `followed`, `friends`, `local`, `public`, `total_available_results`, `total_followed` 等 9 项 | 获取精选社交动态（v2） | ⬜ |
| `POST /service/social-feed/api/v1/get_user_feeds` | `user`, `session`, `pool_type`, `pool_types`, `pool_name`, `pool_names` 等 14 项 | `feeds` | 获取用户/池子社交动态（v1） | ⬜ |
| `POST /service/social-feed/api/v1/get_by_ids` | `user`, `session`, `social_feed_ids`, `feed_ids`, `ids`, `social_feed_id` 等 7 项 | `feeds` | 按 ID 批量获取社交动态详情 | ⬜ |
| `POST /service/social-feed/api/v1/create` | `user`, `session`, `pool_type`, `pool_name`, `message`, `extra_data` 等 9 项 | `result` | 创建社交动态 | ⬜ |
| `POST /service/social-feed/api/v1/hide` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `result` | 隐藏社交动态 | ⬜ |
| `POST /service/social-feed/api/v1/like` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `result` | 点赞或取消点赞 | ⬜ |
| `POST /service/social-feed/api/v1/super_like` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `candles` | 超级点赞（送心，消耗蜡烛） | ⬜ |
| `POST /service/social-feed/api/v1/delete` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `result` | 删除社交动态 | ⬜ |
| `POST /service/social-feed/api/v1/edit` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `result` | 编辑或替换社交动态 | ⬜ |
| `POST /service/social-feed/api/v1/get_reactions` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `reactions`, `user_reactions` | 获取社交动态互动统计 | ⬜ |
| `POST /service/social-feed/api/v2/comments` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `comments` | 获取评论列表 | ⬜ |
| `POST /service/social-feed/api/v1/report` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `result` | 举报社交动态 | ⬜ |
| `POST /service/social-feed/api/v2/get_penpals` | 无 | `penpals` | 获取笔友列表 | ⬜ |
| `POST /service/social-feed/api/v2/get_penpal_by_id` | `user`, `session`, `social_feed_id`, `feed_id`, `id`, `social_feed_ids` 等 19 项 | `feeds`, `comments_enabled`, `create_at`, `expire_at`, `extra_data`, `pool_name` 等 23 项 | 按 ID 获取笔友来信 | ⬜ |

## StageController（共享空间与公寓）
> 共享空间道具摆放存取与公寓状态接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/stage/api/v1/get` | `user`, `session`, `stage_id`, `level_id` | `level_id`, `props`, `sequence`, `stage_id`, `user_id`, `updated_at` | 获取共享空间摆放物品 | ⬜ |
| `POST /service/stage/api/v1/set` | `user`, `session`, `stage_id`, `level_id`, `sequence`, `props` 等 13 项 | `status` | 保存共享空间摆放物品 | ⬜ |
| `POST /service/stage/api/v1/friends_in_apartments` | 无 | `friends` | 获取公寓内的好友列表 | ⬜ |
| `POST /service/stage/api/v1/leave_apartment` | 无 | `result` | 离开公寓 | ⬜ |
| `POST /service/stage/api/v1/update_apartment_status` | 无 | `result` | 更新公寓状态 | ⬜ |

## StarwatchAuthController（Starwatch 认证）
> MQTT 遥测认证与权限下发接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /starwatch/auth/api/v1/auth` | `session_token`, `device_id` | `clientId`, `username`, `password`, `brokerUrl`, `enableEventPublishing`, `blockedEvents` 等 28 项 | Starwatch MQTT 认证 | ⬜ |

## StatusController（状态解锁）
> 开门/开图状态解锁读写接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/status/api/v1/add_unlock` | `user`, `session`, `name`, `ack` | `result`, `error`, `update_status_unlocks` | 新增状态解锁 | ✅ |
| `POST /service/status/api/v1/delete_unlock` | `user`, `user_id`, `session`, `name` | `result`, `delete_status_unlocks` | 删除状态解锁 | ⬜ |
| `POST /service/status/api/v1/get_unlocks` | `user`, `user_id`, `session` | `error`, `name`, `type`, `ack`, `unlocked_at`, `status_unlocks` 等 7 项 | 查询状态解锁列表 | ✅ |

## TrustController（信任与风控服务）
> 信任上限与 NPC/玩家羁绊查询接口

| 请求 | 传入参数 | 返回参数 | 功能 | 实机测试 |
| --- | --- | --- | --- | :---: |
| `POST /service/trust/api/v1/get_capped` | `user`, `user_id`, `session` | `capped_activities` | 获取受限行为上限（不存在时自动建号） | ⬜ |
| `POST /service/trust/api/v1/get` | 无 | `npcs` | 获取信任/羁绊状态 | ✅ |

