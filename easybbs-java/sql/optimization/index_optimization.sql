-- ============================================================
-- EasyBBS 数据库索引优化脚本
-- 版本: v1.0
-- 日期: 2026-04-05
-- 说明: 为论坛核心表添加高效索引
-- ============================================================

-- --------------------------------------------------
-- 1. forum_article (文章表) 索引优化
-- --------------------------------------------------

-- 索引1: 板块+状态 - 查询某板块已审核文章
CREATE INDEX idx_article_board_status ON forum_article(board_id, status);

-- 索引2: 父板块+状态 - 查询某父板块已审核文章
CREATE INDEX idx_article_pboard_status ON forum_article(p_board_id, status);

-- 索引3: 用户+状态 - 查询用户已审核文章
CREATE INDEX idx_article_user_status ON forum_article(user_id, status);

-- 索引4: 首页排序索引 - 支持 (status, top_type, post_time DESC) 排序
CREATE INDEX idx_article_home_sort ON forum_article(status, top_type, post_time DESC);

-- 索引5: 热门文章索引 - 按阅读数排序
CREATE INDEX idx_article_read_count ON forum_article(status, read_count DESC);

-- 索引6: 点赞数排序索引
CREATE INDEX idx_article_good_count ON forum_article(status, good_count DESC);

-- 索引7: 用户ID (用于批量查询用户文章)
CREATE INDEX idx_article_user_id ON forum_article(user_id);

-- 索引8: 发布时间 (用于时间范围查询)
CREATE INDEX idx_article_post_time ON forum_article(post_time);


-- --------------------------------------------------
-- 2. forum_comment (评论表) 索引优化
-- --------------------------------------------------

-- 索引1: 文章+状态 - 查询文章已审核评论
CREATE INDEX idx_comment_article_status ON forum_comment(article_id, status);

-- 索引2: 用户+状态 - 查询用户已审核评论
CREATE INDEX idx_comment_user_status ON forum_comment(user_id, status);

-- 索引3: 回复用户+状态
CREATE INDEX idx_comment_reply_user_status ON forum_comment(reply_user_id, status);

-- 索引4: 父评论ID - 楼层查询(0表示一级评论)
CREATE INDEX idx_comment_p_comment_id ON forum_comment(p_comment_id);

-- 索引5: 评论排序索引
CREATE INDEX idx_comment_post_time ON forum_comment(post_time DESC);

-- 索引6: 用户ID (用于批量查询用户评论)
CREATE INDEX idx_comment_user_id ON forum_comment(user_id);


-- --------------------------------------------------
-- 3. like_record (点赞记录表) 索引优化
-- --------------------------------------------------

-- 索引1: 联合唯一索引 - 防止用户重复点赞
-- 注意: op_type=0表示文章点赞, op_type=1表示评论点赞
CREATE UNIQUE INDEX uk_like_user_object_type ON like_record(user_id, object_id, op_type);

-- 索引2: 主体ID+类型 - 统计点赞数
CREATE INDEX idx_like_object_type ON like_record(object_id, op_type);

-- 索引3: 作者ID+类型 - 查询某作者收到的点赞
CREATE INDEX idx_like_author_type ON like_record(author_user_id, op_type);

-- 索引4: 用户ID - 查询用户点赞历史
CREATE INDEX idx_like_user_id ON like_record(user_id);

-- 索引5: 创建时间 - 按时序查询
CREATE INDEX idx_like_create_time ON like_record(create_time DESC);


-- --------------------------------------------------
-- 4. user_info (用户表) 索引优化
-- --------------------------------------------------

-- 索引1: 邮箱 (唯一索引)
CREATE UNIQUE INDEX uk_user_email ON user_info(email);

-- 索引2: 昵称 (唯一索引)
CREATE UNIQUE INDEX uk_user_nickname ON user_info(nick_name);

-- 索引3: 用户状态 (管理员查询)
CREATE INDEX idx_user_status ON user_info(status);

-- 索引4: 加入时间 (按注册时间排序)
CREATE INDEX idx_user_join_time ON user_info(join_time DESC);


-- --------------------------------------------------
-- 5. user_message (消息表) 索引优化
-- --------------------------------------------------

-- 索引1: 接收用户+状态 - 查询用户未读消息
CREATE INDEX idx_message_received_status ON user_message(received_user_id, status);

-- 索引2: 接收用户+类型 - 按类型查询用户消息
CREATE INDEX idx_message_received_type ON user_message(received_user_id, message_type);

-- 索引3: 创建时间 - 按时序查询
CREATE INDEX idx_message_create_time ON user_message(create_time DESC);

-- 索引4: 用户ID (用于批量查询)
CREATE INDEX idx_message_received_user_id ON user_message(received_user_id);


-- --------------------------------------------------
-- 6. forum_board (板块表) 索引优化
-- --------------------------------------------------

-- 索引1: 父板块ID - 查询子板块
CREATE INDEX idx_board_p_board_id ON forum_board(p_board_id);

-- 索引2: 排序字段
CREATE INDEX idx_board_sort ON forum_board(sort);

-- 索引3: 发帖类型
CREATE INDEX idx_board_post_type ON forum_board(post_type);


-- --------------------------------------------------
-- 7. user_integral_record (积分记录表) 索引优化
-- --------------------------------------------------

-- 索引1: 用户ID - 查询用户积分变动
CREATE INDEX idx_integral_user_id ON user_integral_record(user_id);

-- 索引2: 操作类型 - 按类型统计
CREATE INDEX idx_integral_oper_type ON user_integral_record(oper_type);

-- 索引3: 创建时间 - 按时序查询
CREATE INDEX idx_integral_create_time ON user_integral_record(create_time DESC);


-- --------------------------------------------------
-- 8. email_code (邮箱验证码表) 索引优化
-- --------------------------------------------------

-- 索引1: 邮箱+状态 - 查询有效验证码
CREATE INDEX idx_email_code ON email_code(email, status);

-- 索引2: 过期时间 - 清理过期验证码
CREATE INDEX idx_email_code_create_time ON email_code(create_time);


-- --------------------------------------------------
-- 9. forum_article_attachment (附件表) 索引优化
-- --------------------------------------------------

-- 索引1: 文章ID - 查询文章附件
CREATE INDEX idx_attachment_article_id ON forum_article_attachment(article_id);

-- 索引2: 用户ID - 查询用户上传附件
CREATE INDEX idx_attachment_user_id ON forum_article_attachment(user_id);


-- --------------------------------------------------
-- 10. forum_article_attachment_download (下载记录表) 索引优化
-- --------------------------------------------------

-- 索引1: 联合索引 - 防止重复下载记录
CREATE INDEX idx_download_file_user ON forum_article_attachment_download(file_id, user_id);

-- 索引2: 文件ID - 统计下载次数
CREATE INDEX idx_download_file_id ON forum_article_attachment_download(file_id);

-- 索引3: 用户ID - 查询用户下载历史
CREATE INDEX idx_download_user_id ON forum_article_attachment_download(user_id);


-- --------------------------------------------------
-- 索引创建完成提示
-- --------------------------------------------------

-- 查看所有索引
-- SHOW INDEX FROM forum_article;
-- SHOW INDEX FROM forum_comment;
-- SHOW INDEX FROM like_record;
-- SHOW INDEX FROM user_info;
-- SHOW INDEX FROM user_message;

-- 删除不再需要的索引 (如果存在)
-- DROP INDEX index_name ON table_name;

-- 分析表以更新统计信息
-- ANALYZE TABLE forum_article;
-- ANALYZE TABLE forum_comment;
-- ANALYZE TABLE like_record;
-- ANALYZE TABLE user_info;
-- ANALYZE TABLE user_message;
