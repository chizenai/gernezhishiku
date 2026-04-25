<script setup>
import { ref, computed, watch, h } from 'vue'
import { useRouter } from 'vue-router'
import { useTagsStore } from '../../stores/tagsStore'
import { useNotesStore } from '../../stores/notesStore'
import { ElMessage, ElInput, ElButton } from 'element-plus'
import { 
  Document, 
  Plus, 
  Folder, 
  Edit, 
  Delete, 
  Menu,
  Notebook
} from '@element-plus/icons-vue'

const router = useRouter()

const props = defineProps({
  collapsed: {
    type: Boolean,
    default: false
  },
  selectedTagId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['toggle', 'tag-select', 'all-notes'])

const tagsStore = useTagsStore()
const notesStore = useNotesStore()

const currentRoute = ref(router.currentRoute.value)

watch(
  () => router.currentRoute.value,
  (route) => {
    currentRoute.value = route
  }
)

const isBlogRoute = computed(() => {
  return currentRoute.value.path.startsWith('/blog')
})

const isNotesRoute = computed(() => {
  return !isBlogRoute.value
})

const isAddingTag = ref(false)
const newTagName = ref('')
const editingTagId = ref(null)
const editingTagName = ref('')

const sidebarWidth = computed(() => props.collapsed ? '64px' : '280px')

const tags = computed(() => tagsStore.getTags)

const getNoteCountByTag = (tagId) => {
  return notesStore.getNotesByTag(tagId).length
}

const getTotalNotes = computed(() => notesStore.getNotes.length)

const FoldIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M12.83 10H17c.55 0 1 .45 1 1s-.45 1-1 1h-4.17c-.45 0-.67.54-.35.85l2.49 2.49c.2.2.2.51 0 .71-.2.2-.51.2-.71 0L11 12.71a.996.996 0 0 1 0-1.41l3.26-3.26c.2-.2.51-.2.71 0 .2.2.2.51 0 .71l-2.49 2.49c-.32.31-.1.85.35.85Z' }),
  h('path', { d: 'M11.17 14H7c-.55 0-1-.45-1-1s.45-1 1-1h4.17c.45 0 .67-.54.35-.85l-2.49-2.49a.507.507 0 0 1 0-.71.507.507 0 0 1 .71 0l3.26 3.26c.39.39.39 1.02 0 1.41l-3.26 3.26a.507.507 0 0 1-.71 0 .507.507 0 0 1 0-.71l2.49-2.49c.32-.31.1-.85-.35-.85Z' })
])

const ExpandIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M11.17 10H7c-.55 0-1 .45-1 1s.45 1 1 1h4.17c.45 0 .67.54.35.85l-2.49 2.49a.507.507 0 0 1-.71 0 .507.507 0 0 1 0-.71l3.26-3.26c.39-.39.39-1.02 0-1.41l-3.26-3.26a.507.507 0 0 1 0-.71.507.507 0 0 1 .71 0l2.49 2.49c.32.31.54-.54.35-.85Z' }),
  h('path', { d: 'M12.83 14H17c.55 0 1-.45 1-1s-.45-1-1-1h-4.17c-.45 0-.67-.54-.35-.85l2.49-2.49c.2-.2.2-.51 0-.71-.2-.2-.51-.2-.71 0L14.29 11.3a.996.996 0 0 0 0 1.41l3.26 3.26c.2.2.51.2.71 0 .2-.2.2-.51 0-.71l-2.49-2.49c-.32-.31-.54.54-.35.85Z' })
])

const TagIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '12',
  height: '12'
}, [
  h('path', { d: 'M2 5.5A3.5 3.5 0 0 1 5.5 2h6a1.5 1.5 0 0 1 1.06.44l7.5 7.5a1.5 1.5 0 0 1 0 2.12l-6.5 6.5a1.5 1.5 0 0 1-2.12 0l-7.5-7.5A1.5 1.5 0 0 1 3.5 11.5v-6ZM5.5 4A1.5 1.5 0 0 0 4 5.5v6a.5.5 0 0 0 .15.35l7.5 7.5a.5.5 0 0 0 .7 0l6.5-6.5a.5.5 0 0 0 0-.7l-7.5-7.5A.5.5 0 0 0 11 5.5h-6A1.5 1.5 0 0 0 5.5 4Z' }),
  h('path', { d: 'M7 7a1 1 0 1 0 0 2 1 1 0 0 0 0-2Z' })
])

const goToBlogs = () => {
  router.push('/blog')
}

const toggleSidebar = () => {
  emit('toggle')
}

const selectTag = (tagId) => {
  emit('tag-select', tagId)
}

const selectAllNotes = () => {
  emit('all-notes')
}

const startAddTag = () => {
  isAddingTag.value = true
  newTagName.value = ''
}

const cancelAddTag = () => {
  isAddingTag.value = false
  newTagName.value = ''
}

const addNewTag = () => {
  if (newTagName.value.trim()) {
    tagsStore.addTag({ name: newTagName.value.trim() })
    ElMessage.success('标签创建成功')
    newTagName.value = ''
    isAddingTag.value = false
  }
}

const startEditTag = (tag) => {
  editingTagId.value = tag.id
  editingTagName.value = tag.name
}

const cancelEditTag = () => {
  editingTagId.value = null
  editingTagName.value = ''
}

const saveEditTag = (tagId) => {
  if (editingTagName.value.trim()) {
    tagsStore.updateTag(tagId, { name: editingTagName.value.trim() })
    ElMessage.success('标签更新成功')
    cancelEditTag()
  }
}

const deleteTag = (tagId) => {
  tagsStore.deleteTag(tagId)
  emit('all-notes')
  ElMessage.success('标签删除成功')
}

watch(() => props.collapsed, (newValue) => {
  if (newValue) {
    isAddingTag.value = false
    editingTagId.value = null
  }
})
</script>

<template>
  <div class="sidebar" :style="{ width: sidebarWidth }">
    <div class="sidebar-header">
      <div class="logo" v-if="!collapsed">
        <Document class="logo-icon" />
        <span class="logo-text">知识笔记</span>
      </div>
      <button class="toggle-btn" @click="toggleSidebar">
        <component :is="collapsed ? ExpandIcon : FoldIcon" />
      </button>
    </div>

    <div class="sidebar-content">
      <div class="nav-section">
        <div 
          class="nav-item all-notes"
          :class="{ active: isNotesRoute && selectedTagId === null }"
          @click="selectAllNotes"
        >
          <Folder class="nav-icon" />
          <span v-if="!collapsed" class="nav-text">全部笔记</span>
          <el-tag v-if="!collapsed" class="count-tag" size="small" type="info">{{ getTotalNotes }}</el-tag>
        </div>
        
        <div 
          class="nav-item blogs"
          :class="{ active: isBlogRoute }"
          @click="goToBlogs"
        >
          <Notebook class="nav-icon" />
          <span v-if="!collapsed" class="nav-text">博客文章</span>
        </div>
      </div>

      <div class="tags-section" v-if="!collapsed">
        <div class="section-header">
          <div class="section-title-wrapper">
            <component :is="TagIcon" class="section-icon" />
            <span class="section-title">标签分类</span>
          </div>
          <button class="add-btn" @click="startAddTag" title="添加标签">
            <Plus />
          </button>
        </div>

        <TransitionGroup name="list" tag="div" class="tags-list">
          <div 
            v-for="tag in tags" 
            :key="tag.id"
            class="tag-item"
            :class="{ active: selectedTagId === tag.id }"
            @click="selectTag(tag.id)"
          >
            <div class="tag-content">
              <div class="tag-color" :style="{ backgroundColor: tag.color }"></div>
              <span v-if="editingTagId !== tag.id" class="tag-name">{{ tag.name }}</span>
              <el-input
                v-else
                v-model="editingTagName"
                size="small"
                class="tag-edit-input"
                @keyup.enter="saveEditTag(tag.id)"
                @blur="cancelEditTag"
              />
              <el-tag v-if="editingTagId !== tag.id" class="count-tag" size="small" type="info">
                {{ getNoteCountByTag(tag.id) }}
              </el-tag>
            </div>
            <div class="tag-actions" v-if="editingTagId !== tag.id">
              <button class="action-btn edit" @click.stop="startEditTag(tag)" title="编辑">
                <Edit />
              </button>
              <button class="action-btn delete" @click.stop="deleteTag(tag.id)" title="删除">
                <Delete />
              </button>
            </div>
          </div>

          <div v-if="isAddingTag" class="tag-item add-tag-form">
            <el-input
              v-model="newTagName"
              placeholder="输入标签名称"
              size="small"
              @keyup.enter="addNewTag"
              @blur="cancelAddTag"
              ref="tagInput"
            />
            <div class="add-tag-actions">
              <el-button size="small" type="primary" @click="addNewTag">确定</el-button>
              <el-button size="small" @click="cancelAddTag">取消</el-button>
            </div>
          </div>
        </TransitionGroup>
      </div>
    </div>
  </div>
</template>

<style scoped>
.sidebar {
  background: var(--sidebar-bg);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  position: relative;
  z-index: 100;
}

.sidebar-header {
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border-color);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 32px;
  height: 32px;
  color: var(--primary-color);
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-color);
}

.toggle-btn {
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
  transition: all 0.2s ease;
}

.toggle-btn:hover {
  background: var(--hover-bg);
  color: var(--primary-color);
}

.sidebar-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px 8px;
}

.nav-section {
  margin-bottom: 24px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin: 0 8px;
}

.nav-item:hover {
  background: var(--hover-bg);
}

.nav-item.active {
  background: var(--primary-bg);
  color: var(--primary-color);
}

.nav-icon {
  width: 20px;
  height: 20px;
}

.nav-text {
  flex: 1;
  font-size: 14px;
  font-weight: 500;
}

.tags-section {
  margin-top: 24px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px 8px;
  margin-bottom: 8px;
}

.section-title-wrapper {
  display: flex;
  align-items: center;
  gap: 6px;
}

.section-icon {
  color: var(--text-secondary);
}

.section-title {
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: var(--text-secondary);
}

.add-btn {
  width: 24px;
  height: 24px;
  border: none;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  color: var(--text-secondary);
  transition: all 0.2s ease;
}

.add-btn:hover {
  background: var(--hover-bg);
  color: var(--primary-color);
}

.tags-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.tag-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin: 0 8px;
}

.tag-item:hover {
  background: var(--hover-bg);
}

.tag-item:hover .tag-actions {
  opacity: 1;
}

.tag-item.active {
  background: var(--primary-bg);
}

.tag-content {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.tag-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  flex-shrink: 0;
}

.tag-name {
  font-size: 14px;
  color: var(--text-color);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tag-edit-input {
  flex: 1;
  min-width: 0;
}

.tag-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.action-btn {
  width: 20px;
  height: 20px;
  border: none;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  color: var(--text-secondary);
  transition: all 0.2s ease;
  font-size: 12px;
}

.action-btn.edit:hover {
  color: var(--primary-color);
  background: rgba(64, 158, 255, 0.1);
}

.action-btn.delete:hover {
  color: var(--danger-color);
  background: rgba(245, 108, 108, 0.1);
}

.add-tag-form {
  flex-direction: column;
  gap: 8px;
  padding: 12px 16px;
  background: var(--hover-bg);
}

.add-tag-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.list-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

.list-move {
  transition: transform 0.3s ease;
}

.count-tag {
  margin-left: auto;
}

@media (max-width: 768px) {
  .sidebar {
    position: fixed;
    left: 0;
    top: 0;
    bottom: 0;
    z-index: 1000;
    box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
  }
}
</style>
