<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useBlogStore } from '../stores/blogStore'
import { useAuthStore } from '../stores/authStore'
import { ElMessage } from 'element-plus'
import { Search, View, ChatDotRound, Star } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const blogStore = useBlogStore()
const authStore = useAuthStore()

const selectedCategory = ref('')
const searchKeyword = ref('')
const isSearching = ref(false)

const blogs = computed(() => blogStore.getBlogs)
const categories = computed(() => blogStore.getCategories)
const popularBlogs = computed(() => blogStore.getPopularBlogs)
const isLoading = computed(() => blogStore.isLoading)
const pagination = computed(() => blogStore.pagination)

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diffMs = now - date
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))
  
  if (diffDays === 0) {
    const diffHours = Math.floor(diffMs / (1000 * 60 * 60))
    if (diffHours === 0) {
      const diffMinutes = Math.floor(diffMs / (1000 * 60))
      return diffMinutes <= 1 ? '刚刚' : `${diffMinutes} 分钟前`
    }
    return `${diffHours} 小时前`
  } else if (diffDays === 1) {
    return '昨天'
  } else if (diffDays < 7) {
    return `${diffDays} 天前`
  } else {
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    })
  }
}

const fetchBlogs = async () => {
  const params = {}
  if (selectedCategory.value) {
    params.category = selectedCategory.value
  }
  if (searchKeyword.value && searchKeyword.value.trim()) {
    params.keyword = searchKeyword.value.trim()
  }
  await blogStore.fetchBlogs(params)
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) return
  isSearching.value = true
  await fetchBlogs()
  isSearching.value = false
}

const clearSearch = async () => {
  searchKeyword.value = ''
  await fetchBlogs()
}

const selectCategory = async (category) => {
  selectedCategory.value = selectedCategory.value === category ? '' : category
  await fetchBlogs()
}

const goToBlog = (blog) => {
  router.push(`/blog/${blog.id}`)
}

const handleLike = async (blog, e) => {
  e.stopPropagation()
  await blogStore.likeBlog(blog.id)
  ElMessage.success('已点赞')
}

const goToPage = (page) => {
  blogStore.setPage(page)
  fetchBlogs()
}

onMounted(async () => {
  await Promise.all([
    blogStore.fetchCategories(),
    blogStore.fetchPopularBlogs(5)
  ])
  await fetchBlogs()
})

watch([selectedCategory, searchKeyword], () => {
  fetchBlogs()
})
</script>

<template>
  <div class="blog-list-view">
    <div class="page-header">
      <h1 class="page-title">博客文章</h1>
      <p class="page-subtitle">分享技术与生活</p>
    </div>

    <div class="blog-layout">
      <div class="blog-main">
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索博客文章..."
            :loading="isSearching"
            clearable
            @clear="clearSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <div class="category-tags" v-if="categories.length > 0">
          <el-tag
            :type="!selectedCategory ? 'primary' : ''"
            effect="plain"
            class="category-tag"
            @click="selectCategory('')"
          >
            全部
          </el-tag>
          <el-tag
            v-for="category in categories"
            :key="category"
            :type="selectedCategory === category ? 'primary' : ''"
            effect="plain"
            class="category-tag"
            @click="selectCategory(category)"
          >
            {{ category }}
          </el-tag>
        </div>

        <div class="blog-list">
          <el-skeleton :loading="isLoading" animated :rows="5" v-if="isLoading">
            <template #default>
              <div v-for="blog in blogs" :key="blog.id" class="blog-card" @click="goToBlog(blog)">
                <div class="blog-card-header">
                  <div class="blog-meta">
                    <span class="blog-category" v-if="blog.category">
                      <el-tag size="small" type="info">{{ blog.category }}</el-tag>
                    </span>
                    <span class="blog-date">{{ formatDate(blog.createdAt) }}</span>
                  </div>
                  <h3 class="blog-title">{{ blog.title }}</h3>
                </div>
                <div class="blog-card-body">
                  <p class="blog-summary">{{ blog.summary || (blog.content && blog.content.substring(0, 200) + '...') }}</p>
                </div>
                <div class="blog-card-footer">
                  <div class="blog-stats">
                    <span class="stat-item">
                      <el-icon><View /></el-icon>
                      {{ blog.viewCount || 0 }}
                    </span>
                    <span class="stat-item" @click="handleLike(blog, $event)">
                      <el-icon><ChatDotRound /></el-icon>
                      {{ blog.commentCount || 0 }}
                    </span>
                    <span class="stat-item" @click="handleLike(blog, $event)">
                      <el-icon><Star /></el-icon>
                      {{ blog.likeCount || 0 }}
                    </span>
                  </div>
                  <span class="read-more">阅读更多 →</span>
                </div>
              </div>
            </template>
          </el-skeleton>

          <div class="empty-state" v-else-if="blogs.length === 0 && !isLoading">
            <el-empty description="暂无博客文章" />
          </div>
        </div>

        <div class="pagination-wrapper" v-if="pagination.totalPages > 1">
          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.size"
            :page-sizes="[10, 20, 50]"
            :total="pagination.totalElements"
            layout="prev, pager, next"
            @current-change="goToPage"
          />
        </div>
      </div>

      <div class="blog-sidebar">
        <div class="sidebar-section">
          <h4 class="section-title">热门文章</h4>
          <div class="popular-list">
            <div
              v-for="(blog, index) in popularBlogs"
              :key="blog.id"
              class="popular-item"
              @click="goToBlog(blog)"
            >
              <span class="popular-rank" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
              <span class="popular-title">{{ blog.title }}</span>
            </div>
          </div>
        </div>

        <div class="sidebar-section" v-if="categories.length > 0">
          <h4 class="section-title">文章分类</h4>
          <div class="category-list">
            <div
              class="category-item"
              :class="{ active: !selectedCategory }"
              @click="selectCategory('')"
            >
              全部文章
            </div>
            <div
              v-for="category in categories"
              :key="category"
              class="category-item"
              :class="{ active: selectedCategory === category }"
              @click="selectCategory(category)"
            >
              {{ category }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.blog-list-view {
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

.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0 0 8px 0;
}

.page-subtitle {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.blog-layout {
  display: flex;
  gap: 32px;
}

.blog-main {
  flex: 1;
  min-width: 0;
}

.blog-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.sidebar-section {
  background: var(--bg-secondary);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.popular-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.popular-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px;
  border-radius: 6px;
  transition: background 0.2s;
}

.popular-item:hover {
  background: var(--bg-hover);
}

.popular-rank {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  background: var(--border-color);
  color: var(--text-secondary);
}

.popular-rank.rank-1 {
  background: #f56c6c;
  color: #fff;
}

.popular-rank.rank-2 {
  background: #e6a23c;
  color: #fff;
}

.popular-rank.rank-3 {
  background: #409eff;
  color: #fff;
}

.popular-title {
  flex: 1;
  font-size: 14px;
  color: var(--text-color);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.category-item {
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  color: var(--text-color);
  transition: all 0.2s;
}

.category-item:hover {
  background: var(--bg-hover);
}

.category-item.active {
  background: var(--primary-color);
  color: #fff;
}

.search-bar {
  margin-bottom: 20px;
}

.category-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
}

.category-tag {
  cursor: pointer;
  transition: all 0.2s;
}

.blog-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.blog-card {
  background: var(--bg-secondary);
  border-radius: 12px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.blog-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  border-color: var(--primary-color);
}

.blog-card-header {
  margin-bottom: 12px;
}

.blog-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.blog-date {
  font-size: 13px;
  color: var(--text-secondary);
}

.blog-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0;
  line-height: 1.4;
}

.blog-card-body {
  margin-bottom: 16px;
}

.blog-summary {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
}

.blog-card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.blog-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: color 0.2s;
}

.stat-item:hover {
  color: var(--primary-color);
}

.stat-item .el-icon {
  font-size: 16px;
}

.read-more {
  font-size: 14px;
  color: var(--primary-color);
  font-weight: 500;
}

.empty-state {
  padding: 60px 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 768px) {
  .blog-layout {
    flex-direction: column;
  }
  
  .blog-sidebar {
    width: 100%;
  }
  
  .page-title {
    font-size: 22px;
  }
  
  .blog-card {
    padding: 16px;
  }
  
  .blog-title {
    font-size: 16px;
  }
}
</style>
