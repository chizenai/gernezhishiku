<script setup>
import { onMounted, provide, ref } from 'vue'
import { useThemeStore } from './stores/themeStore'
import { useTagsStore } from './stores/tagsStore'
import { useNotesStore } from './stores/notesStore'
import { useAuthStore } from './stores/authStore'
import Sidebar from './components/layout/Sidebar.vue'
import Navbar from './components/layout/Navbar.vue'
import ContextMenu from './components/common/ContextMenu.vue'

const themeStore = useThemeStore()
const tagsStore = useTagsStore()
const notesStore = useNotesStore()
const authStore = useAuthStore()

const isSidebarCollapsed = ref(false)
const searchQuery = ref('')
const selectedTagId = ref(null)

const isLoading = ref(true)
const loadingProgress = ref(0)

const toggleSidebar = () => {
  isSidebarCollapsed.value = !isSidebarCollapsed.value
}

const handleSearch = (query) => {
  searchQuery.value = query
}

const handleTagSelect = (tagId) => {
  selectedTagId.value = tagId
  searchQuery.value = ''
}

const handleAllNotes = () => {
  selectedTagId.value = null
  searchQuery.value = ''
}

onMounted(async () => {
  themeStore.initTheme()
  
  // 检查认证状态
  await authStore.checkAuth()
  
  // 获取标签和笔记数据
  await tagsStore.fetchTags()
  await notesStore.fetchNotes()
  
  let progress = 0
  const interval = setInterval(() => {
    progress += Math.random() * 20
    if (progress >= 100) {
      progress = 100
      clearInterval(interval)
      setTimeout(() => {
        isLoading.value = false
      }, 300)
    }
    loadingProgress.value = progress
  }, 100)
})

provide('searchQuery', searchQuery)
provide('selectedTagId', selectedTagId)
provide('themeStore', themeStore)
</script>

<template>
  <div class="app-container" :class="{ 'sidebar-collapsed': isSidebarCollapsed, 'dark': themeStore.isDark }">
    <transition name="loading">
      <div v-if="isLoading" class="loading-overlay">
        <div class="loading-content">
          <div class="loading-spinner"></div>
          <div class="loading-text">加载中...</div>
          <div class="loading-bar">
            <div class="loading-progress" :style="{ width: loadingProgress + '%' }"></div>
          </div>
        </div>
      </div>
    </transition>

    <Transition name="sidebar">
      <Sidebar 
        v-if="!isLoading"
        :collapsed="isSidebarCollapsed" 
        :selected-tag-id="selectedTagId"
        @toggle="toggleSidebar"
        @tag-select="handleTagSelect"
        @all-notes="handleAllNotes"
      />
    </Transition>

    <div class="main-content">
      <Navbar 
        :collapsed="isSidebarCollapsed"
        @toggle-sidebar="toggleSidebar"
        @search="handleSearch"
      />

      <div class="content-wrapper">
        <router-view v-slot="{ Component }">
          <Transition name="fade" mode="out-in">
            <component :is="Component" />
          </Transition>
        </router-view>
      </div>
    </div>

    <ContextMenu />
  </div>
</template>

<style>
.app-container {
  display: flex;
  min-height: 100vh;
  background: var(--bg-color);
  color: var(--text-color);
}

.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: var(--bg-color);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.loading-content {
  text-align: center;
}

.loading-spinner {
  width: 60px;
  height: 60px;
  border: 4px solid var(--border-color);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

.loading-text {
  font-size: 18px;
  color: var(--text-color);
  margin-bottom: 20px;
}

.loading-bar {
  width: 200px;
  height: 4px;
  background: var(--border-color);
  border-radius: 2px;
  overflow: hidden;
}

.loading-progress {
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color), var(--accent-color));
  border-radius: 2px;
  transition: width 0.3s ease;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-enter-active,
.loading-leave-active {
  transition: opacity 0.5s ease;
}

.loading-enter-from,
.loading-leave-to {
  opacity: 0;
}

.sidebar-enter-active,
.sidebar-leave-active {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.sidebar-enter-from,
.sidebar-leave-to {
  transform: translateX(-100%);
  opacity: 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: var(--bg-color);
}

.app-container.sidebar-collapsed .main-content {
  margin-left: 0;
}

@media (max-width: 768px) {
  .app-container {
    flex-direction: column;
  }
  
  .content-wrapper {
    padding: 15px;
  }
}
</style>
