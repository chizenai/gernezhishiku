<script setup>
import { onMounted, onUnmounted, provide, ref } from 'vue'
import { useThemeStore } from './stores/themeStore'
import { useTagsStore } from './stores/tagsStore'
import { useNotesStore } from './stores/notesStore'
import { useAuthStore } from './stores/authStore'
import Sidebar from './components/layout/Sidebar.vue'
import Navbar from './components/layout/Navbar.vue'
import ContextMenu from './components/common/ContextMenu.vue'
import CommandPalette from './components/common/CommandPalette.vue'
import NoteEditor from './components/notes/NoteEditor.vue'
import { ElMessage } from 'element-plus'

const themeStore = useThemeStore()
const tagsStore = useTagsStore()
const notesStore = useNotesStore()
const authStore = useAuthStore()

const isSidebarCollapsed = ref(false)
const searchQuery = ref('')
const selectedTagId = ref(null)
const isCommandPaletteVisible = ref(false)
const isNoteEditorVisible = ref(false)
const editingNote = ref(null)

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

const openCommandPalette = () => {
  isCommandPaletteVisible.value = true
}

const closeCommandPalette = () => {
  isCommandPaletteVisible.value = false
}

const handleCreateNote = () => {
  closeCommandPalette()
  editingNote.value = null
  isNoteEditorVisible.value = true
}

const handleEditNote = (note) => {
  closeCommandPalette()
  editingNote.value = { ...note }
  isNoteEditorVisible.value = true
}

const handleCommandSearch = (query) => {
  searchQuery.value = query
}

const handleCommandSelectTag = (tagId) => {
  selectedTagId.value = tagId
  searchQuery.value = ''
}

const switchTagByIndex = (index) => {
  const tags = tagsStore.getTags
  if (index < tags.length) {
    handleCommandSelectTag(tags[index].id)
  } else if (index === 0 && tags.length === 0) {
    handleAllNotes()
  }
}

const handleGlobalKeydown = (event) => {
  const isMac = navigator.platform.toUpperCase().indexOf('MAC') >= 0
  const ctrlKey = isMac ? event.metaKey : event.ctrlKey
  
  if (ctrlKey && event.key.toLowerCase() === 'n') {
    event.preventDefault()
    event.stopPropagation()
    event.stopImmediatePropagation()
    handleCreateNote()
    return false
  }
  
  if (ctrlKey && event.key.toLowerCase() === 'f') {
    event.preventDefault()
    event.stopPropagation()
    event.stopImmediatePropagation()
    document.querySelector('.search-input input')?.focus()
    return false
  }
  
  if (ctrlKey && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    event.stopPropagation()
    event.stopImmediatePropagation()
    openCommandPalette()
    return false
  }
  
  if (ctrlKey && event.shiftKey && event.key.toLowerCase() === 'p') {
    event.preventDefault()
    event.stopPropagation()
    event.stopImmediatePropagation()
    openCommandPalette()
    return false
  }
  
  if (ctrlKey && event.key >= '1' && event.key <= '9') {
    event.preventDefault()
    event.stopPropagation()
    event.stopImmediatePropagation()
    const index = parseInt(event.key) - 1
    switchTagByIndex(index)
    return false
  }
}

const handleNoteEditorSave = async (noteData) => {
  try {
    if (editingNote.value && editingNote.value.id) {
      await notesStore.updateNote(editingNote.value.id, noteData)
      ElMessage.success('笔记已更新')
    } else {
      await notesStore.addNote(noteData)
      ElMessage.success('笔记已创建')
    }
    isNoteEditorVisible.value = false
    editingNote.value = null
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  }
}

const handleNoteEditorCancel = () => {
  isNoteEditorVisible.value = false
  editingNote.value = null
}

onMounted(async () => {
  themeStore.initTheme()
  
  // 检查认证状态
  await authStore.checkAuth()
  
  // 获取标签和笔记数据
  await tagsStore.fetchTags()
  await notesStore.fetchNotes()
  
  // 添加全局键盘快捷键
  window.addEventListener('keydown', handleGlobalKeydown)
  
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

onUnmounted(() => {
  window.removeEventListener('keydown', handleGlobalKeydown)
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
    
    <CommandPalette
      v-model:visible="isCommandPaletteVisible"
      @create-note="handleCreateNote"
      @edit-note="handleEditNote"
      @search="handleCommandSearch"
      @select-tag="handleCommandSelectTag"
    />
    
    <NoteEditor
      v-model:visible="isNoteEditorVisible"
      :note="editingNote"
      :tags="tagsStore.getTags"
      @save="handleNoteEditorSave"
      @cancel="handleNoteEditorCancel"
    />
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
