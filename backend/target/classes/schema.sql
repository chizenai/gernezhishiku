-- 个人知识库数据库初始化脚本

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_username ON users(username);

-- 标签表
CREATE TABLE IF NOT EXISTS tags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    color VARCHAR(20) DEFAULT '#409EFF',
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, name),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_user_id ON tags(user_id);

-- 笔记表
CREATE TABLE IF NOT EXISTS notes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    is_pinned BOOLEAN DEFAULT FALSE,
    sort_order INT DEFAULT 0,
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_notes_user_id ON notes(user_id);
CREATE INDEX IF NOT EXISTS idx_is_pinned ON notes(is_pinned);
CREATE INDEX IF NOT EXISTS idx_sort_order ON notes(sort_order);

-- 笔记标签关联表
CREATE TABLE IF NOT EXISTS note_tags (
    note_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (note_id, tag_id),
    FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_note_tags_tag_id ON note_tags(tag_id);

-- 笔记版本历史表
CREATE TABLE IF NOT EXISTS note_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    note_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    version_number INT NOT NULL,
    is_draft BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (note_id) REFERENCES notes(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_note_versions_note_id ON note_versions(note_id);
CREATE INDEX IF NOT EXISTS idx_note_versions_version ON note_versions(note_id, version_number DESC);
CREATE INDEX IF NOT EXISTS idx_note_versions_draft ON note_versions(note_id, is_draft);
CREATE INDEX IF NOT EXISTS idx_note_versions_created ON note_versions(note_id, created_at DESC);

-- 游客表
CREATE TABLE IF NOT EXISTS visitors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nickname VARCHAR(50) UNIQUE,
    email VARCHAR(100),
    avatar VARCHAR(500),
    website VARCHAR(200),
    password VARCHAR(255),
    session_id VARCHAR(100),
    last_ip VARCHAR(45),
    is_banned BOOLEAN DEFAULT FALSE,
    last_login_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_nickname ON visitors(nickname);
CREATE INDEX IF NOT EXISTS idx_session_id ON visitors(session_id);
CREATE INDEX IF NOT EXISTS idx_email ON visitors(email);

-- 博客表
CREATE TABLE IF NOT EXISTS blogs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    summary VARCHAR(500),
    cover_image VARCHAR(200),
    is_published BOOLEAN DEFAULT FALSE,
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    category VARCHAR(100),
    author_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    published_at DATETIME,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_is_published ON blogs(is_published);
CREATE INDEX IF NOT EXISTS idx_author_id ON blogs(author_id);
CREATE INDEX IF NOT EXISTS idx_category ON blogs(category);
CREATE INDEX IF NOT EXISTS idx_created_at ON blogs(created_at);

-- 评论表
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    blog_id BIGINT NOT NULL,
    visitor_id BIGINT,
    user_id BIGINT,
    parent_id BIGINT,
    is_approved BOOLEAN DEFAULT TRUE,
    like_count INT DEFAULT 0,
    ip_address VARCHAR(45),
    user_agent VARCHAR(200),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (blog_id) REFERENCES blogs(id) ON DELETE CASCADE,
    FOREIGN KEY (visitor_id) REFERENCES visitors(id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (parent_id) REFERENCES comments(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_blog_id ON comments(blog_id);
CREATE INDEX IF NOT EXISTS idx_parent_id ON comments(parent_id);
CREATE INDEX IF NOT EXISTS idx_visitor_id ON comments(visitor_id);
CREATE INDEX IF NOT EXISTS idx_user_id ON comments(user_id);
CREATE INDEX IF NOT EXISTS idx_is_approved ON comments(is_approved);
CREATE INDEX IF NOT EXISTS idx_comments_created_at ON comments(created_at);

-- 插入默认用户（密码：123456，使用 BCrypt 加密）
-- 注意：密码需要在应用中生成，这里先插入一个测试用户
INSERT INTO users (username, password, email) VALUES 
('admin', '$2a$10$.fZ1j5XJmXyOvQ9a3z2y3uFgHjKlMnOpQrStUvWxYzAbCdEf', 'admin@example.com');

-- 插入默认标签
INSERT INTO tags (name, color, user_id) VALUES 
('工作', '#409EFF', 1),
('学习', '#67C23A', 1),
('生活', '#E6A23C', 1),
('重要', '#F56C6C', 1);

-- 插入示例博客
INSERT INTO blogs (title, content, summary, is_published, category, author_id, published_at) VALUES 
('欢迎来到我的个人知识库', '这是我的个人知识库博客，在这里我会分享技术学习笔记、生活感悟和一些有趣的项目。欢迎大家留言交流！', '欢迎来到我的个人知识库博客', TRUE, '公告', 1, CURRENT_TIMESTAMP),
('Vue 3 入门指南', 'Vue 3 是一个渐进式 JavaScript 框架，用于构建用户界面。它具有出色的性能和灵活的架构，适合各种规模的项目。Vue 3 引入了 Composition API，提供了更灵活的代码组织方式和更好的 TypeScript 支持。', 'Vue 3 入门学习笔记', TRUE, '技术', 1, CURRENT_TIMESTAMP),
('Spring Boot 最佳实践', 'Spring Boot 是一个用于构建企业级应用的框架。它提供了自动配置、起步依赖等特性，让开发者可以快速搭建生产级别的应用。本文将介绍一些 Spring Boot 的最佳实践。', 'Spring Boot 开发最佳实践总结', TRUE, '技术', 1, CURRENT_TIMESTAMP);
