<script setup>
import { inject, computed, ref, onMounted } from 'vue'
import { useNotesStore } from '../stores/notesStore'
import { useTagsStore } from '../stores/tagsStore'
import NoteList from '../components/notes/NoteList.vue'
import NoteEditor from '../components/notes/NoteEditor.vue'
import { ElMessage } from 'element-plus'

const notesStore = useNotesStore()
const tagsStore = useTagsStore()

const searchQuery = inject('searchQuery', ref(''))
const selectedTagId = inject('selectedTagId', ref(null))

const isEditorVisible = ref(false)
const editingNote = ref(null)

const filteredNotes = computed(() => {
  let notes = notesStore.getNotes
  
  if (selectedTagId.value) {
    notes = notes.filter(note => note.tags && note.tags.some(tag => tag.id === selectedTagId.value))
  }
  
  if (searchQuery.value && searchQuery.value.trim()) {
    const query = searchQuery.value.toLowerCase().trim()
    notes = notes.filter(note => 
      note.title.toLowerCase().includes(query) ||
      (note.content && note.content.toLowerCase().includes(query))
    )
  }
  
  return notes
})

const currentTitle = computed(() => {
  if (searchQuery.value) {
    return `搜索: "${searchQuery.value}"`
  }
  
  if (selectedTagId.value) {
    const tag = tagsStore.getTagById(selectedTagId.value)
    return tag ? `标签: ${tag.name}` : '全部笔记'
  }
  
  return '全部笔记'
})

const getTagById = (tagId) => {
  return tagsStore.getTagById(tagId)
}

const openEditor = (note = null) => {
  if (note) {
    editingNote.value = { ...note }
  } else {
    editingNote.value = {
      title: '',
      content: '',
      tags: []
    }
  }
  isEditorVisible.value = true
}

const closeEditor = () => {
  isEditorVisible.value = false
  editingNote.value = null
}

const saveNote = async (noteData) => {
  try {
    if (editingNote.value && editingNote.value.id) {
      await notesStore.updateNote(editingNote.value.id, noteData)
      ElMessage.success('笔记已更新')
    } else {
      await notesStore.addNote(noteData)
      ElMessage.success('笔记已创建')
    }
    closeEditor()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  }
}

const handleEditNote = (note) => {
  openEditor(note)
}

const handleDeleteNote = async (noteId) => {
  try {
    await notesStore.deleteNote(noteId)
    ElMessage.success('笔记已删除')
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

const handleTogglePin = async (noteId) => {
  try {
    await notesStore.togglePin(noteId)
    const note = notesStore.getNoteById(noteId)
    if (note) {
      ElMessage.success(note.isPinned ? '已置顶' : '已取消置顶')
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleDuplicateNote = async (note) => {
  try {
    await notesStore.duplicateNote(note)
    ElMessage.success('笔记已复制')
  } catch (e) {
    ElMessage.error(e.message || '复制失败')
  }
}

const formatDate = (timestamp) => {
  const date = new Date(timestamp)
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

const handleReorder = async (newOrder) => {
  try {
    await notesStore.updateNotesOrder(newOrder)
  } catch (e) {
    ElMessage.error(e.message || '重新排序失败')
  }
}

onMounted(() => {
  // 数据已经在 App.vue 中加载
})
</script>

<template>
  <div class="home-view">
    <div class="page-header">
      <h1 class="page-title">{{ currentTitle }}</h1>
      <div class="page-stats">
        <span class="notes-count">
          {{ filteredNotes.length }} 个笔记
        </span>
      </div>
    </div>

    <div class="empty-state" v-if="filteredNotes.length === 0">
      <div class="empty-icon">
        <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10" />
        </svg>
      </div>
      <h3 class="empty-title">暂无笔记</h3>
      <p class="empty-description">
        {{ searchQuery ? '尝试使用其他关键词搜索' : '创建你的第一个笔记开始吧' }}
      </p>
      <el-button type="primary" @click="openEditor" v-if="!searchQuery">
        新建笔记
      </el-button>
    </div>

    <NoteList 
      v-else
      :notes="filteredNotes"
      :get-tag-by-id="getTagById"
      :format-date="formatDate"
      @edit="handleEditNote"
      @delete="handleDeleteNote"
      @toggle-pin="handleTogglePin"
      @duplicate="handleDuplicateNote"
      @reorder="handleReorder"
    />

    <NoteEditor
      v-model:visible="isEditorVisible"
      :note="editingNote"
      :tags="tagsStore.getTags"
      @save="saveNote"
      @cancel="closeEditor"
    />
  </div>
</template>

<style scoped>
.home-view {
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
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0 0 8px 0;
  line-height: 1.3;
}

.page-stats {
  color: var(--text-secondary);
  font-size: 14px;
}

.notes-count {
  opacity: 0.7;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  text-align: center;
  animation: fadeIn 0.5s ease 0.3s both;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.empty-icon {
  width: 120px;
  height: 120px;
  margin-bottom: 24px;
  color: var(--text-secondary);
  opacity: 0.3;
}

.empty-icon svg {
  width: 100%;
  height: 100%;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0 0 8px 0;
}

.empty-description {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0 0 24px 0;
  max-width: 300px;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }
  
  .empty-state {
    padding: 40px 15px;
  }
  
  .empty-icon {
    width: 80px;
    height: 80px;
    margin-bottom: 16px;
  }
  
  .empty-title {
    font-size: 16px;
  }
  
  .empty-description {
    font-size: 13px;
  }
}
</style>
