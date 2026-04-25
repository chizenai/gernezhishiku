<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useBlogStore } from '../stores/blogStore'
import { useCommentStore } from '../stores/commentStore'
import { useAuthStore } from '../stores/authStore'
import { ElMessage } from 'element-plus'
import { ArrowLeft, View, ChatDotRound, Star, ChatLineRound } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const blogStore = useBlogStore()
const commentStore = useCommentStore()
const authStore = useAuthStore()

const blog = computed(() => blogStore.getCurrentBlog)
const comments = computed(() => commentStore.getComments)
const isLoading = computed(() => blogStore.isLoading || commentStore.isLoading)
const isVisitorLoggedIn = computed(() => authStore.isVisitorLoggedIn)
const isLoggedIn = computed(() => authStore.isLoggedIn)
const displayName = computed(() => authStore.displayName)

const getAvatarColor = (name) => {
  const colors = [
    '#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399',
    '#00BFFF', '#32CD32', '#FF6347', '#9370DB', '#20B2AA'
  ]
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }
  return colors[Math.abs(hash) % colors.length]
}

const replyTo = ref(null)
const newComment = ref('')
const guestNickname = ref('')
const guestEmail = ref('')
const guestWebsite = ref('')

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const goBack = () => {
  router.back()
}

const fetchBlog = async () => {
  const blogId = route.params.id
  if (!blogId) return
  
  await blogStore.fetchBlogById(blogId)
  await commentStore.fetchCommentsByBlog(blogId)
}

const submitComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  const blogId = route.params.id
  const data = {
    content: newComment.value.trim(),
    blogId: Number(blogId),
    parentId: replyTo.value?.id || null
  }
  
  if (!isLoggedIn.value && !isVisitorLoggedIn.value) {
    if (!guestNickname.value.trim()) {
      ElMessage.warning('请输入昵称')
      return
    }
    data.nickname = guestNickname.value.trim()
    data.email = guestEmail.value.trim()
    data.website = guestWebsite.value.trim()
  }
  
  try {
    await commentStore.createComment(data)
    newComment.value = ''
    replyTo.value = null
    guestNickname.value = ''
    guestEmail.value = ''
    guestWebsite.value = ''
    ElMessage.success('评论发表成功')
  } catch (e) {
    ElMessage.error('评论发表失败：' + e.message)
  }
}

const startReply = (comment) => {
  replyTo.value = comment
  newComment.value = `@${comment.commenterName} `
}

const cancelReply = () => {
  replyTo.value = null
  newComment.value = ''
}

const likeBlog = async () => {
  if (!blog.value) return
  await blogStore.likeBlog(blog.value.id)
  ElMessage.success('点赞成功')
}

const likeComment = async (comment) => {
  await commentStore.likeComment(comment.id)
  ElMessage.success('点赞成功')
}

onMounted(async () => {
  await fetchBlog()
})

watch(
  () => route.params.id,
  () => {
    fetchBlog()
  }
)
</script>

<template>
  <div class="blog-detail-view">
    <div class="back-btn" @click="goBack">
      <el-icon><ArrowLeft /></el-icon>
      <span>返回列表</span>
    </div>

    <el-skeleton :loading="isLoading" animated>
      <template #default>
        <div v-if="blog" class="blog-article">
          <header class="article-header">
            <div class="article-meta">
              <el-tag v-if="blog.category" size="small" type="primary">{{ blog.category }}</el-tag>
              <span class="publish-date">{{ formatDate(blog.publishedAt || blog.createdAt) }}</span>
            </div>
            <h1 class="article-title">{{ blog.title }}</h1>
            <div class="article-stats">
              <span class="stat">
                <el-icon><View /></el-icon>
                {{ blog.viewCount || 0 }} 阅读
              </span>
              <span class="stat">
                <el-icon><ChatDotRound /></el-icon>
                {{ blog.commentCount || 0 }} 评论
              </span>
              <span class="stat" @click="likeBlog">
                <el-icon><Star /></el-icon>
                {{ blog.likeCount || 0 }} 点赞
              </span>
            </div>
          </header>

          <div class="article-content" v-html="blog.content">
          </div>

          <div class="article-footer">
            <el-button type="primary" @click="likeBlog">
              <el-icon><Star /></el-icon>
              点赞 ({{ blog.likeCount || 0 }})
            </el-button>
          </div>
        </div>

        <div v-else class="not-found">
          <el-empty description="文章不存在或已被删除" />
          <el-button type="primary" @click="goBack">返回列表</el-button>
        </div>
      </template>
    </el-skeleton>

    <div class="comments-section" v-if="blog">
      <h3 class="comments-title">
        <el-icon><ChatDotRound /></el-icon>
        评论 ({{ comments.length }})
      </h3>

      <div class="comment-form">
        <div class="form-header" v-if="replyTo">
          <span class="reply-to">回复 @{{ replyTo.commenterName }}</span>
          <el-button type="text" @click="cancelReply">取消回复</el-button>
        </div>

        <div class="guest-info" v-if="!isLoggedIn && !isVisitorLoggedIn">
          <el-input
            v-model="guestNickname"
            placeholder="昵称 *"
            class="guest-input"
          />
          <el-input
            v-model="guestEmail"
            placeholder="邮箱（选填）"
            class="guest-input"
          />
          <el-input
            v-model="guestWebsite"
            placeholder="网站（选填）"
            class="guest-input"
          />
        </div>

        <div class="user-info" v-else>
          <span class="welcome-text">以 <strong>{{ displayName }}</strong> 身份评论</span>
        </div>

        <el-input
          v-model="newComment"
          type="textarea"
          :rows="4"
          placeholder="写下你的评论..."
          class="comment-textarea"
          maxlength="1000"
          show-word-limit
        />

        <div class="form-actions">
          <el-button type="primary" @click="submitComment" :loading="commentStore.isLoading">
            发表评论
          </el-button>
        </div>
      </div>

      <div class="comments-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-avatar">
            <el-avatar :size="40" v-if="comment.commenterAvatar">
              <img :src="comment.commenterAvatar" alt="avatar" />
            </el-avatar>
            <el-avatar v-else :size="40" :style="{ backgroundColor: getAvatarColor(comment.commenterName) }">
              {{ comment.commenterName.charAt(0).toUpperCase() }}
            </el-avatar>
          </div>
          <div class="comment-body">
            <div class="comment-header">
              <span class="comment-author">{{ comment.commenterName }}</span>
              <span v-if="comment.isVisitor" class="visitor-badge">游客</span>
              <span class="comment-date">{{ formatDate(comment.createdAt) }}</span>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
            <div class="comment-actions">
              <span class="action-btn" @click="startReply(comment)">
                <el-icon><ChatLineRound /></el-icon>
                回复
              </span>
              <span class="action-btn" @click="likeComment(comment)">
                <el-icon><Star /></el-icon>
                {{ comment.likeCount || 0 }}
              </span>
            </div>

            <div class="replies" v-if="comment.replies && comment.replies.length > 0">
              <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                <div class="comment-avatar">
                  <el-avatar :size="32" v-if="reply.commenterAvatar">
                    <img :src="reply.commenterAvatar" alt="avatar" />
                  </el-avatar>
                  <el-avatar v-else :size="32" :style="{ backgroundColor: getAvatarColor(reply.commenterName) }">
                    {{ reply.commenterName.charAt(0).toUpperCase() }}
                  </el-avatar>
                </div>
                <div class="reply-body">
                  <div class="comment-header">
                    <span class="comment-author">{{ reply.commenterName }}</span>
                    <span v-if="reply.isVisitor" class="visitor-badge">游客</span>
                    <span class="comment-date">{{ formatDate(reply.createdAt) }}</span>
                  </div>
                  <div class="comment-content">{{ reply.content }}</div>
                  <div class="comment-actions">
                    <span class="action-btn" @click="startReply(reply)">
                      <el-icon><ChatLineRound /></el-icon>
                      回复
                    </span>
                    <span class="action-btn" @click="likeComment(reply)">
                      <el-icon><Star /></el-icon>
                      {{ reply.likeCount || 0 }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发吧！" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.blog-detail-view {
  min-height: 100%;
  animation: fadeInUp 0.5s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  font-size: 14px;
  cursor: pointer;
  margin-bottom: 20px;
  padding: 8px 12px;
  border-radius: 6px;
  transition: all 0.2s;
}

.back-btn:hover {
  color: var(--primary-color);
  background: var(--bg-hover);
}

.blog-article {
  background: var(--bg-secondary);
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 32px;
}

.article-header {
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border-color);
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.publish-date {
  font-size: 14px;
  color: var(--text-secondary);
}

.article-title {
  font-size: 28px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0 0 16px 0;
  line-height: 1.4;
}

.article-stats {
  display: flex;
  align-items: center;
  gap: 24px;
  font-size: 14px;
  color: var(--text-secondary);
}

.article-stats .stat {
  display: flex;
  align-items: center;
  gap: 6px;
}

.article-stats .stat .el-icon {
  font-size: 16px;
}

.article-content {
  font-size: 16px;
  line-height: 1.8;
  color: var(--text-color);
}

.article-content :deep(h1),
.article-content :deep(h2),
.article-content :deep(h3) {
  margin-top: 24px;
  margin-bottom: 12px;
  font-weight: 600;
  color: var(--text-color);
}

.article-content :deep(p) {
  margin-bottom: 16px;
}

.article-content :deep(pre) {
  background: var(--bg-color);
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin-bottom: 16px;
}

.article-content :deep(code) {
  background: var(--bg-color);
  padding: 2px 6px;
  border-radius: 4px;
  font-family: monospace;
}

.article-footer {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: center;
}

.not-found {
  text-align: center;
  padding: 60px 20px;
}

.comments-section {
  background: var(--bg-secondary);
  border-radius: 12px;
  padding: 32px;
}

.comments-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0 0 24px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-form {
  margin-bottom: 32px;
  padding: 24px;
  background: var(--bg-color);
  border-radius: 8px;
}

.form-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.reply-to {
  color: var(--primary-color);
  font-weight: 500;
}

.guest-info {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.guest-input {
  flex: 1;
}

.user-info {
  margin-bottom: 16px;
}

.welcome-text {
  font-size: 14px;
  color: var(--text-secondary);
}

.welcome-text strong {
  color: var(--primary-color);
}

.comment-textarea {
  margin-bottom: 16px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.comment-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: var(--bg-color);
  border-radius: 8px;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: 500;
  color: var(--text-color);
}

.visitor-badge {
  font-size: 12px;
  padding: 2px 6px;
  background: var(--primary-color);
  color: #fff;
  border-radius: 4px;
}

.comment-date {
  font-size: 12px;
  color: var(--text-secondary);
}

.comment-content {
  font-size: 14px;
  color: var(--text-color);
  line-height: 1.6;
  margin-bottom: 8px;
  white-space: pre-wrap;
}

.comment-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: color 0.2s;
}

.action-btn:hover {
  color: var(--primary-color);
}

.action-btn .el-icon {
  font-size: 14px;
}

.replies {
  margin-top: 16px;
  padding-left: 56px;
  border-left: 2px solid var(--border-color);
}

.reply-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
}

.reply-body {
  flex: 1;
  min-width: 0;
}

@media (max-width: 768px) {
  .blog-article {
    padding: 20px;
  }
  
  .article-title {
    font-size: 22px;
  }
  
  .comments-section {
    padding: 20px;
  }
  
  .guest-info {
    flex-direction: column;
  }
  
  .comment-item {
    flex-direction: column;
  }
  
  .replies {
    padding-left: 0;
    border-left: none;
  }
}
</style>
