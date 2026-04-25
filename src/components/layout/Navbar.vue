<script setup>
import { ref, computed, onMounted, onUnmounted, watch, h, inject } from 'vue'
import { useRouter } from 'vue-router'
import { useThemeStore } from '../../stores/themeStore'
import { useNotesStore } from '../../stores/notesStore'
import { useAuthStore } from '../../stores/authStore'
import VisitorLogin from './VisitorLogin.vue'
import { ElMessage, ElDropdown, ElDropdownMenu, ElDropdownItem, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElButton } from 'element-plus'
import { 
  Search, 
  Plus, 
  Menu,
  Document,
  User
} from '@element-plus/icons-vue'

const router = useRouter()

const props = defineProps({
  collapsed: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['toggle-sidebar', 'search'])

const themeStore = useThemeStore()
const notesStore = useNotesStore()
const authStore = useAuthStore()

const searchQuery = ref('')
const scrollTop = ref(0)
const isCreateDialogVisible = ref(false)
const isLoginDialogVisible = ref(false)

const newNote = ref({
  title: '',
  content: '',
  tags: []
})

const SunIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M12 18a6 6 0 1 1 0-12 6 6 0 0 1 0 12Z', opacity: '0.5' }),
  h('path', { d: 'M12 2a1 1 0 0 1 1 1v2a1 1 0 1 1-2 0V3a1 1 0 0 1 1-1ZM12 19a1 1 0 0 1 1 1v2a1 1 0 1 1-2 0v-2a1 1 0 0 1 1-1ZM4.22 4.22a1 1 0 0 1 1.42 0l1.41 1.41a1 1 0 1 1-1.41 1.42L4.22 5.64a1 1 0 0 1 0-1.42ZM16.95 16.95a1 1 0 0 1 1.41 0l1.42 1.42a1 1 0 1 1-1.42 1.41l-1.41-1.41a1 1 0 0 1 0-1.42ZM2 12a1 1 0 0 1 1-1h2a1 1 0 1 1 0 2H3a1 1 0 0 1-1-1ZM19 12a1 1 0 0 1 1-1h2a1 1 0 1 1 0 2h-2a1 1 0 0 1-1-1ZM4.22 19.78a1 1 0 0 1 0-1.41l1.41-1.42a1 1 0 1 1 1.42 1.41l-1.41 1.42a1 1 0 0 1-1.42 0ZM16.95 7.05a1 1 0 0 1 0-1.41l1.42-1.42a1 1 0 1 1 1.41 1.42l-1.42 1.41a1 1 0 0 1-1.41 0Z' })
])

const MoonIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M21.158 14.153A8.5 8.5 0 1 1 9.847 2.842a6.5 6.5 0 1 0 11.311 11.31Z' })
])

const MonitorIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M20 3H4a1 1 0 0 0-1 1v11a1 1 0 0 0 1 1h7v2H9a1 1 0 1 0 0 2h6a1 1 0 1 0 0-2h-2v-2h7a1 1 0 0 0 1-1V4a1 1 0 0 0-1-1Zm-1 11H5V5h14v9Z' })
])

const availableTags = computed(() => {
  return [
    { value: 'light', label: '亮色', icon: SunIcon },
    { value: 'dark', label: '暗色', icon: MoonIcon },
    { value: 'system', label: '跟随系统', icon: MonitorIcon }
  ]
})

const tags = computed(() => {
  const tagsStore = inject('tagsStore')
  return tagsStore ? tagsStore.getTags : []
})

const isScrolled = computed(() => scrollTop.value > 50)

const isLoggedIn = computed(() => authStore.isLoggedIn || authStore.isVisitorLoggedIn)
const displayName = computed(() => authStore.displayName)
const userType = computed(() => authStore.userType)

const navbarStyle = computed(() => ({
  background: isScrolled.value ? 'var(--navbar-bg-blur)' : 'var(--navbar-bg)',
  boxShadow: isScrolled.value ? 'var(--navbar-shadow)' : 'none'
}))

const handleScroll = () => {
  const mainContent = document.querySelector('.main-content')
  if (mainContent) {
    scrollTop.value = mainContent.scrollTop
  }
}

const toggleTheme = (theme) => {
  themeStore.setTheme(theme)
  ElMessage.success(`已切换到${getThemeLabel(theme)}主题`)
}

const getThemeLabel = (theme) => {
  const labels = {
    light: '亮色',
    dark: '暗色',
    system: '跟随系统'
  }
  return labels[theme] || '亮色'
}

const getCurrentThemeIcon = () => {
  switch (themeStore.themeName) {
    case 'light':
      return SunIcon
    case 'dark':
      return MoonIcon
    default:
      return MonitorIcon
  }
}

const handleSearch = (value) => {
  emit('search', value)
}

const handleSearchInput = () => {
  handleSearch(searchQuery.value)
}

const clearSearch = () => {
  searchQuery.value = ''
  handleSearch('')
}

const openCreateDialog = () => {
  newNote.value = {
    title: '',
    content: '',
    tags: []
  }
  isCreateDialogVisible.value = true
}

const createNewNote = () => {
  if (!newNote.value.title.trim()) {
    ElMessage.warning('请输入笔记标题')
    return
  }
  
  notesStore.addNote({
    title: newNote.value.title,
    content: newNote.value.content,
    tags: newNote.value.tags
  })
  
  isCreateDialogVisible.value = false
  ElMessage.success('笔记创建成功')
}

const openLoginDialog = () => {
  isLoginDialogVisible.value = true
}

const handleLogin = () => {
  // 登录成功后会自动关闭对话框
  ElMessage.success('登录成功')
}

const handleLogout = () => {
  if (authStore.isLoggedIn) {
    authStore.logout()
  } else if (authStore.isVisitorLoggedIn) {
    authStore.visitorLogout()
  }
  ElMessage.success('已退出登录')
}

const handleKeydown = (event) => {
  if ((event.ctrlKey || event.metaKey) && event.key === 'n') {
    event.preventDefault()
    openCreateDialog()
  }
  
  if ((event.ctrlKey || event.metaKey) && event.key === 'k') {
    event.preventDefault()
    const searchInput = document.querySelector('.search-input input')
    if (searchInput) {
      searchInput.focus()
    }
  }
  
  if (event.key === 'Escape' && searchQuery.value) {
    clearSearch()
  }
}

onMounted(() => {
  const mainContent = document.querySelector('.main-content')
  if (mainContent) {
    mainContent.addEventListener('scroll', handleScroll)
  }
  
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  const mainContent = document.querySelector('.main-content')
  if (mainContent) {
    mainContent.removeEventListener('scroll', handleScroll)
  }
  
  window.removeEventListener('keydown', handleKeydown)
})

watch(() => themeStore.themeName, () => {
  console.log('Theme changed to:', themeStore.themeName)
})
</script>

<template>
  <div class="navbar" :style="navbarStyle">
    <div class="navbar-left">
      <button 
        v-if="collapsed" 
        class="sidebar-toggle-btn" 
        @click="emit('toggle-sidebar')"
      >
        <Menu />
      </button>
      
      <div class="search-container">
        <div class="search-wrapper">
          <Search class="search-icon" />
          <el-input
            v-model="searchQuery"
            class="search-input"
            placeholder="搜索笔记... (Ctrl+K)"
            @input="handleSearchInput"
            @clear="clearSearch"
            clearable
          />
          <span class="search-shortcut">
            <kbd>⌘K</kbd>
          </span>
        </div>
      </div>
    </div>

    <div class="navbar-right">
      <div class="action-buttons">
        <el-tooltip content="博客" placement="bottom">
          <el-button 
            class="blog-btn"
            @click="router.push('/blog')"
          >
            <Document />
            <span class="btn-text">博客</span>
          </el-button>
        </el-tooltip>

        <el-tooltip content="新建笔记 (Ctrl+N)" placement="bottom">
          <el-button 
            type="primary" 
            class="create-btn"
            @click="openCreateDialog"
          >
            <Plus />
            <span class="btn-text">新建笔记</span>
          </el-button>
        </el-tooltip>

        <el-dropdown v-if="isLoggedIn" trigger="click">
          <el-button class="user-btn">
            <User />
            <span class="btn-text">{{ displayName }}</span>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleLogout">
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <el-button v-else class="login-btn" @click="openLoginDialog">
          <User />
          <span class="btn-text">登录</span>
        </el-button>

        <el-dropdown trigger="click" @command="toggleTheme">
          <el-button class="theme-btn">
            <component :is="getCurrentThemeIcon()" />
            <span class="btn-text" v-if="!collapsed">{{ getThemeLabel(themeStore.themeName) }}</span>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item 
                v-for="theme in availableTags" 
                :key="theme.value"
                :command="theme.value"
                :class="{ active: themeStore.themeName === theme.value }"
              >
                <component :is="theme.icon" class="theme-option-icon" />
                <span>{{ theme.label }}</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>

  <el-dialog
    v-model="isCreateDialogVisible"
    title="新建笔记"
    width="600px"
    class="create-dialog"
    :close-on-click-modal="false"
  >
    <el-form :model="newNote" label-position="top">
      <el-form-item label="标题" required>
        <el-input 
          v-model="newNote.title" 
          placeholder="请输入笔记标题"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="内容">
        <el-input
          v-model="newNote.content"
          type="textarea"
          placeholder="请输入笔记内容"
          :rows="8"
          maxlength="5000"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="标签">
        <el-select
          v-model="newNote.tags"
          multiple
          filterable
          placeholder="选择标签"
          style="width: 100%"
        >
          <el-option
            v-for="tag in tags"
            :key="tag.id"
            :label="tag.name"
            :value="tag.id"
          >
            <div class="tag-option">
              <span class="tag-color" :style="{ backgroundColor: tag.color }"></span>
              <span>{{ tag.name }}</span>
            </div>
          </el-option>
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="isCreateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="createNewNote">创建</el-button>
      </span>
    </template>
  </el-dialog>

  <VisitorLogin
    v-model:visible="isLoginDialogVisible"
    @close="isLoginDialogVisible = false"
  />
</template>

<style scoped>
.navbar {
  height: 64px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: box-shadow 0.2s ease, background 0.2s ease;
  position: sticky;
  top: 0;
  z-index: 50;
  border-bottom: 1px solid transparent;
}

.navbar-left,
.navbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.sidebar-toggle-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: var(--text-secondary);
  transition: background 0.15s ease, color 0.15s ease;
}

.sidebar-toggle-btn:hover {
  background: var(--hover-bg);
  color: var(--primary-color);
}

.search-container {
  width: 100%;
  max-width: 500px;
}

.search-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 12px;
  width: 18px;
  height: 18px;
  color: var(--text-secondary);
  pointer-events: none;
  z-index: 1;
}

.search-input {
  width: 100%;
  padding-left: 40px;
  padding-right: 60px;
}

.search-input :deep(.el-input__wrapper) {
  background: var(--search-bg);
  border: 1px solid var(--border-color);
  box-shadow: none;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.search-input :deep(.el-input__wrapper:hover) {
  border-color: var(--primary-color);
}

.search-input :deep(.el-input__wrapper.is-focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

.search-shortcut {
  position: absolute;
  right: 12px;
  pointer-events: none;
}

.search-shortcut kbd {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 12px;
  padding: 2px 6px;
  background: var(--code-bg);
  border: 1px solid var(--border-color);
  border-radius: 4px;
  color: var(--text-secondary);
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 12px;
}

.create-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 8px;
  padding: 8px 16px;
  font-weight: 500;
}

.create-btn .btn-text {
  font-size: 14px;
}

.theme-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 8px;
  padding: 8px 12px;
  background: var(--hover-bg);
  border: none;
}

.theme-btn .btn-text {
  font-size: 14px;
}

.theme-btn:hover {
  background: var(--primary-bg);
  color: var(--primary-color);
}

.user-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 8px;
  padding: 8px 12px;
  background: var(--hover-bg);
  border: none;
}

.user-btn .btn-text {
  font-size: 14px;
}

.user-btn:hover {
  background: var(--primary-bg);
  color: var(--primary-color);
}

.login-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 8px;
  padding: 8px 12px;
  background: var(--hover-bg);
  border: none;
}

.login-btn .btn-text {
  font-size: 14px;
}

.login-btn:hover {
  background: var(--primary-bg);
  color: var(--primary-color);
}

.blog-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 8px;
  padding: 8px 12px;
  background: var(--hover-bg);
  border: none;
}

.blog-btn .btn-text {
  font-size: 14px;
}

.blog-btn:hover {
  background: var(--primary-bg);
  color: var(--primary-color);
}

.theme-option-icon {
  width: 16px;
  height: 16px;
  margin-right: 8px;
}

:deep(.el-dropdown-item) {
  display: flex;
  align-items: center;
  gap: 8px;
}

:deep(.el-dropdown-item.active) {
  color: var(--primary-color);
}

.create-dialog :deep(.el-dialog__body) {
  padding: 20px 24px;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.tag-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tag-option .tag-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

@media (max-width: 768px) {
  .navbar {
    padding: 0 16px;
    height: 56px;
  }
  
  .search-container {
    max-width: none;
    flex: 1;
  }
  
  .search-shortcut {
    display: none;
  }
  
  .create-btn .btn-text,
  .theme-btn .btn-text,
  .blog-btn .btn-text {
    display: none;
  }
  
  .create-btn,
  .theme-btn,
  .blog-btn {
    padding: 8px;
  }
}
</style>
