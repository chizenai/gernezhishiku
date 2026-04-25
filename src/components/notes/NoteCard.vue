<script setup>
import { ref, computed, onMounted, onUnmounted, h } from 'vue'
import { ElMessage, ElMessageBox, ElPopconfirm } from 'element-plus'
import { 
  Edit, 
  Delete, 
  Star, 
  More,
  Calendar,
  Menu
} from '@element-plus/icons-vue'

const CopyIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M7 7V3a1 1 0 0 1 1-1h9a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1h-4', opacity: '0.5' }),
  h('path', { d: 'M20.001 7H16.001V3.001L20.001 7ZM3 20.998V9.00199C3 8.4497 3.44772 8.00199 4 8.00199H15C15.5523 8.00199 16 8.4497 16 9.00199V20.998C16 21.5503 15.5523 21.998 15 21.998H4C3.44772 21.998 3 21.5503 3 20.998Z' })
])

const StarOffIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: 'currentColor',
  'stroke-width': '2',
  'stroke-linecap': 'round',
  'stroke-linejoin': 'round',
  width: '16',
  height: '16'
}, [
  h('polygon', { 
    points: '12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2' 
  })
])

const props = defineProps({
  note: {
    type: Object,
    required: true
  },
  index: {
    type: Number,
    default: 0
  },
  getTagById: {
    type: Function,
    required: true
  },
  formatDate: {
    type: Function,
    required: true
  }
})

const emit = defineEmits(['edit', 'delete', 'toggle-pin', 'duplicate'])

const isHovered = ref(false)
const isContextMenuOpen = ref(false)
const contextMenuPosition = ref({ x: 0, y: 0 })
const cardRef = ref(null)

const noteTags = computed(() => {
  return props.note.tags
    .map(tagId => props.getTagById(tagId))
    .filter(tag => tag)
})

const contentPreview = computed(() => {
  const content = props.note.content || ''
  if (content.length > 150) {
    return content.substring(0, 150) + '...'
  }
  return content
})

const animationDelay = computed(() => {
  return `${props.index * 50}ms`
})

const handleClick = () => {
  emit('edit', props.note)
}

const handleDoubleClick = () => {
  emit('edit', props.note)
}

const handleMouseEnter = () => {
  isHovered.value = true
}

const handleMouseLeave = () => {
  isHovered.value = false
  if (isContextMenuOpen.value) {
    closeContextMenu()
  }
}

const handleContextMenu = (event) => {
  event.preventDefault()
  event.stopPropagation()
  
  contextMenuPosition.value = {
    x: event.clientX,
    y: event.clientY
  }
  isContextMenuOpen.value = true
}

const closeContextMenu = () => {
  isContextMenuOpen.value = false
}

const handleEdit = (event) => {
  event.stopPropagation()
  emit('edit', props.note)
}

const handleDelete = (event) => {
  event.stopPropagation()
  ElMessageBox.confirm(
    '确定要删除这个笔记吗？此操作无法撤销。',
    '确认删除',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    emit('delete', props.note.id)
    ElMessage.success('笔记已删除')
  }).catch(() => {
    // User cancelled
  })
}

const handleTogglePin = (event) => {
  event.stopPropagation()
  emit('toggle-pin', props.note.id)
}

const handleDuplicate = (event) => {
  event.stopPropagation()
  emit('duplicate', props.note)
  ElMessage.success('笔记已复制')
}

const handleGlobalClick = (event) => {
  if (isContextMenuOpen.value && !event.target.closest('.note-card')) {
    closeContextMenu()
  }
}

const handleEscapeKey = (event) => {
  if (event.key === 'Escape' && isContextMenuOpen.value) {
    closeContextMenu()
  }
}

onMounted(() => {
  document.addEventListener('click', handleGlobalClick)
  document.addEventListener('keydown', handleEscapeKey)
})

onUnmounted(() => {
  document.removeEventListener('click', handleGlobalClick)
  document.removeEventListener('keydown', handleEscapeKey)
})
</script>

<template>
  <div
    ref="cardRef"
    class="note-card"
    :class="{ 
      'is-hovered': isHovered, 
      'is-pinned': note.isPinned,
      'has-context-menu': isContextMenuOpen
    }"
    :data-note-id="note.id"
    :style="{ animationDelay: animationDelay }"
    @click="handleClick"
    @dblclick="handleDoubleClick"
    @mouseenter="handleMouseEnter"
    @mouseleave="handleMouseLeave"
    @contextmenu="handleContextMenu"
  >
    <div class="card-inner">
      <div class="card-header">
        <div class="drag-handle" @click.stop>
          <Menu />
        </div>
        <div class="header-actions" v-show="isHovered || isContextMenuOpen">
          <button 
            class="action-btn pin-btn"
            :class="{ active: note.isPinned }"
            @click.stop="handleTogglePin"
            :title="note.isPinned ? '取消置顶' : '置顶'"
          >
            <component :is="note.isPinned ? StarOffIcon : Star" />
          </button>
          <button 
            class="action-btn edit-btn"
            @click.stop="handleEdit"
            title="编辑"
          >
            <Edit />
          </button>
          <el-dropdown 
            trigger="click" 
            placement="bottom-end"
            @visible-change="(val) => isContextMenuOpen = val"
          >
            <button class="action-btn more-btn" @click.stop title="更多">
              <More />
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleDuplicate">
                  <component :is="CopyIcon" class="menu-icon" />
                  <span>复制笔记</span>
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleDelete" class="danger-item">
                  <Delete class="menu-icon" />
                  <span>删除笔记</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <div class="card-content">
        <h3 class="note-title" :class="{ 'is-pinned': note.isPinned }">
          <Star v-if="note.isPinned" class="pin-icon" />
          {{ note.title }}
        </h3>
        <p class="note-preview" v-if="contentPreview">
          {{ contentPreview }}
        </p>
      </div>

      <div class="card-footer">
        <div class="note-tags" v-if="noteTags.length > 0">
          <el-tag
            v-for="tag in noteTags.slice(0, 3)"
            :key="tag.id"
            size="small"
            class="tag-item"
            :style="{ 
              backgroundColor: tag.color + '20',
              borderColor: tag.color + '40',
              color: tag.color
            }"
            effect="dark"
          >
            {{ tag.name }}
          </el-tag>
          <span v-if="noteTags.length > 3" class="more-tags">
            +{{ noteTags.length - 3 }}
          </span>
        </div>
        <div class="note-meta">
          <Calendar class="meta-icon" />
          <span class="meta-text">{{ formatDate(note.updatedAt) }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.note-card {
  position: relative;
  cursor: pointer;
  animation: cardEnter 0.6s cubic-bezier(0.4, 0, 0.2, 1) both;
  transform-style: preserve-3d;
  perspective: 1000px;
}

@keyframes cardEnter {
  from {
    opacity: 0;
    transform: translateY(30px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.card-inner {
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 20px;
  height: 100%;
  min-height: 200px;
  display: flex;
  flex-direction: column;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.card-inner::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, var(--primary-color), var(--accent-color));
  opacity: 0;
  transition: opacity 0.3s ease;
  transform: scaleX(0);
  transform-origin: left;
}

.is-hovered .card-inner::before {
  opacity: 1;
  transform: scaleX(1);
}

.is-hovered .card-inner {
  border-color: var(--primary-color);
  box-shadow: var(--card-shadow);
  transform: translateY(-4px) scale(1.02);
}

.is-pinned .card-inner {
  border-color: var(--primary-color);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.1);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.drag-handle {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  color: var(--text-secondary);
  opacity: 0;
  transition: all 0.2s ease;
  border-radius: 4px;
}

.is-hovered .drag-handle {
  opacity: 0.6;
}

.drag-handle:hover {
  opacity: 1;
  color: var(--primary-color);
  background: var(--hover-bg);
}

.drag-handle:active {
  cursor: grabbing;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  transition: opacity 0.2s ease;
}

.action-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  color: var(--text-secondary);
  transition: all 0.2s ease;
  opacity: 0.8;
}

.action-btn:hover {
  opacity: 1;
  background: var(--hover-bg);
}

.action-btn.pin-btn:hover {
  color: var(--warning-color);
  background: rgba(230, 162, 60, 0.1);
}

.action-btn.pin-btn.active {
  color: var(--warning-color);
  opacity: 1;
}

.action-btn.edit-btn:hover {
  color: var(--primary-color);
  background: rgba(64, 158, 255, 0.1);
}

.action-btn.more-btn:hover {
  color: var(--text-color);
  background: var(--hover-bg);
}

.card-content {
  flex: 1;
  margin-bottom: 16px;
}

.note-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: color 0.2s ease;
}

.is-hovered .note-title {
  color: var(--primary-color);
}

.pin-icon {
  width: 14px;
  height: 14px;
  color: var(--warning-color);
  flex-shrink: 0;
}

.note-preview {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  border-top: 1px solid var(--border-color);
  padding-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.note-tags {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.tag-item {
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.more-tags {
  font-size: 12px;
  color: var(--text-secondary);
  background: var(--hover-bg);
  padding: 2px 6px;
  border-radius: 4px;
}

.note-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-secondary);
}

.meta-icon {
  width: 14px;
  height: 14px;
  opacity: 0.6;
}

.meta-text {
  opacity: 0.7;
}

.menu-icon {
  width: 16px;
  height: 16px;
  margin-right: 8px;
}

:deep(.el-dropdown-item) {
  display: flex;
  align-items: center;
}

:deep(.el-dropdown-item.danger-item) {
  color: var(--danger-color);
}

:deep(.el-dropdown-item.danger-item:hover) {
  background: var(--danger-bg);
}

@media (max-width: 768px) {
  .card-inner {
    padding: 16px;
    min-height: 180px;
  }
  
  .note-title {
    font-size: 15px;
  }
  
  .note-preview {
    font-size: 13px;
    -webkit-line-clamp: 2;
  }
  
  .is-hovered .card-inner {
    transform: translateY(-2px) scale(1.01);
  }
  
  .header-actions {
    opacity: 1 !important;
  }
}
</style>
