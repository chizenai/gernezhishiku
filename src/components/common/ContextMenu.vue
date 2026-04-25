<script setup>
import { ref, watch, onMounted, onUnmounted, nextTick, h } from 'vue'
import { useNotesStore } from '../../stores/notesStore'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Edit, 
  Delete, 
  Star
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

const notesStore = useNotesStore()

const isVisible = ref(false)
const position = ref({ x: 0, y: 0 })
const currentNote = ref(null)
const menuItems = ref([])

const emit = defineEmits(['edit'])

const initMenuItems = () => {
  return [
    {
      id: 'edit',
      label: '编辑',
      icon: Edit,
      action: 'edit',
      divider: false
    },
    {
      id: 'duplicate',
      label: '复制',
      icon: CopyIcon,
      action: 'duplicate',
      divider: false
    },
    {
      id: 'pin',
      label: '置顶',
      icon: Star,
      action: 'pin',
      divider: true
    },
    {
      id: 'delete',
      label: '删除',
      icon: Delete,
      action: 'delete',
      danger: true,
      divider: false
    }
  ]
}

const openContextMenu = (event, note) => {
  event.preventDefault()
  event.stopPropagation()
  
  currentNote.value = note
  position.value = {
    x: event.clientX,
    y: event.clientY
  }
  
  menuItems.value = initMenuItems()
  
  const pinItem = menuItems.value.find(item => item.id === 'pin')
  if (pinItem) {
    pinItem.label = note.isPinned ? '取消置顶' : '置顶'
    pinItem.icon = note.isPinned ? StarOffIcon : Star
  }
  
  isVisible.value = true
  
  nextTick(() => {
    adjustPosition()
  })
}

const adjustPosition = () => {
  const menu = document.querySelector('.context-menu')
  if (!menu) return
  
  const menuRect = menu.getBoundingClientRect()
  const windowWidth = window.innerWidth
  const windowHeight = window.innerHeight
  
  if (position.value.x + menuRect.width > windowWidth) {
    position.value.x = windowWidth - menuRect.width - 10
  }
  
  if (position.value.y + menuRect.height > windowHeight) {
    position.value.y = windowHeight - menuRect.height - 10
  }
}

const closeContextMenu = () => {
  isVisible.value = false
  currentNote.value = null
}

const handleMenuClick = (item) => {
  if (!currentNote.value) return
  
  switch (item.action) {
    case 'edit':
      emit('edit', currentNote.value)
      break
    case 'duplicate':
      duplicateNote()
      break
    case 'pin':
      togglePin()
      break
    case 'delete':
      deleteNote()
      break
  }
  
  closeContextMenu()
}

const duplicateNote = () => {
  if (!currentNote.value) return
  
  const duplicated = {
    title: currentNote.value.title + ' (副本)',
    content: currentNote.value.content,
    tags: [...currentNote.value.tags]
  }
  
  notesStore.addNote(duplicated)
  ElMessage.success('笔记已复制')
}

const togglePin = () => {
  if (!currentNote.value) return
  
  notesStore.togglePin(currentNote.value.id)
  ElMessage.success(currentNote.value.isPinned ? '已取消置顶' : '已置顶')
}

const deleteNote = () => {
  if (!currentNote.value) return
  
  ElMessageBox.confirm(
    '确定要删除这个笔记吗？此操作无法撤销。',
    '确认删除',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    notesStore.deleteNote(currentNote.value.id)
    ElMessage.success('笔记已删除')
  }).catch(() => {
    // User cancelled
  })
}

const handleGlobalClick = (event) => {
  if (isVisible.value) {
    const menu = document.querySelector('.context-menu')
    if (menu && !menu.contains(event.target)) {
      closeContextMenu()
    }
  }
}

const handleEscapeKey = (event) => {
  if (event.key === 'Escape' && isVisible.value) {
    closeContextMenu()
  }
}

onMounted(() => {
  document.addEventListener('click', handleGlobalClick)
  document.addEventListener('keydown', handleEscapeKey)
  window.addEventListener('contextmenu', (event) => {
    const noteElement = event.target.closest('.note-card')
    if (noteElement) {
      const noteId = parseInt(noteElement.dataset.noteId)
      const note = notesStore.getNoteById(noteId)
      if (note) {
        openContextMenu(event, note)
      }
    }
  })
})

onUnmounted(() => {
  document.removeEventListener('click', handleGlobalClick)
  document.removeEventListener('keydown', handleEscapeKey)
})

watch(isVisible, (newValue) => {
  if (newValue) {
    document.body.style.overflow = 'hidden'
  } else {
    document.body.style.overflow = ''
  }
})
</script>

<template>
  <Teleport to="body">
    <Transition name="context-menu">
      <div
        v-if="isVisible"
        class="context-menu"
        :style="{
          position: 'fixed',
          left: position.x + 'px',
          top: position.y + 'px',
          zIndex: 9999
        }"
      >
        <div class="menu-content">
          <div
            v-for="item in menuItems"
            :key="item.id"
            class="menu-item"
            :class="{ 
              danger: item.danger,
              'has-divider': item.divider
            }"
            @click="handleMenuClick(item)"
          >
            <component :is="item.icon" class="menu-icon" />
            <span class="menu-label">{{ item.label }}</span>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.context-menu {
  min-width: 180px;
  background: var(--dropdown-bg);
  border-radius: 8px;
  box-shadow: var(--dropdown-shadow);
  border: 1px solid var(--border-color);
  overflow: hidden;
  transform-origin: top left;
}

.menu-content {
  padding: 4px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  cursor: pointer;
  border-radius: 6px;
  transition: all 0.15s ease;
  font-size: 14px;
  color: var(--text-color);
}

.menu-item:hover {
  background: var(--hover-bg);
}

.menu-item.danger:hover {
  background: var(--danger-bg);
  color: var(--danger-color);
}

.menu-item.has-divider {
  margin-top: 4px;
  padding-top: 8px;
  border-top: 1px solid var(--border-color);
}

.menu-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
}

.menu-label {
  flex: 1;
  white-space: nowrap;
}

.context-menu-enter-active,
.context-menu-leave-active {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.context-menu-enter-from,
.context-menu-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

@media (max-width: 768px) {
  .context-menu {
    min-width: 160px;
  }
  
  .menu-item {
    padding: 10px 12px;
    font-size: 15px;
  }
}
</style>
