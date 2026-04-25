<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useNotesStore } from '../../stores/notesStore'
import { useTagsStore } from '../../stores/tagsStore'
import { ElMessage } from 'element-plus'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:visible', 'create-note', 'edit-note', 'search', 'select-tag'])

const notesStore = useNotesStore()
const tagsStore = useTagsStore()

const searchQuery = ref('')
const selectedIndex = ref(0)
const inputRef = ref(null)

const dialogVisible = computed({
  get: () => props.visible,
  set: (value) => emit('update:visible', value)
})

const commandTypes = [
  { id: 'create-note', label: '新建笔记', icon: '📝', type: 'action' },
  { id: 'search', label: '搜索笔记', icon: '🔍', type: 'search' }
]

const getNotes = computed(() => notesStore.getNotes)
const getTags = computed(() => tagsStore.getTags)

const filteredItems = computed(() => {
  const query = searchQuery.value.toLowerCase().trim()
  
  if (!query) {
    const items = [
      ...commandTypes,
      ...getNotes.value.slice(0, 10).map(note => ({
        id: `note-${note.id}`,
        label: note.title,
        icon: '📄',
        type: 'note',
        data: note
      })),
      ...getTags.value.map(tag => ({
        id: `tag-${tag.id}`,
        label: `标签: ${tag.name}`,
        icon: '🏷️',
        type: 'tag',
        data: tag
      }))
    ]
    return items
  }
  
  const items = []
  
  if ('新建笔记'.includes(query) || 'create'.includes(query) || 'new'.includes(query)) {
    items.push(commandTypes[0])
  }
  
  if ('搜索'.includes(query) || 'search'.includes(query) || 'find'.includes(query)) {
    items.push(commandTypes[1])
  }
  
  getNotes.value.forEach(note => {
    if (note.title.toLowerCase().includes(query) || 
        (note.content && note.content.toLowerCase().includes(query))) {
      items.push({
        id: `note-${note.id}`,
        label: note.title,
        icon: '📄',
        type: 'note',
        data: note
      })
    }
  })
  
  getTags.value.forEach(tag => {
    if (tag.name.toLowerCase().includes(query) || 
        `标签: ${tag.name}`.includes(query)) {
      items.push({
        id: `tag-${tag.id}`,
        label: `标签: ${tag.name}`,
        icon: '🏷️',
        type: 'tag',
        data: tag
      })
    }
  })
  
  return items
})

const handleKeydown = (event) => {
  if (event.key === 'ArrowDown') {
    event.preventDefault()
    selectedIndex.value = Math.min(selectedIndex.value + 1, filteredItems.value.length - 1)
  } else if (event.key === 'ArrowUp') {
    event.preventDefault()
    selectedIndex.value = Math.max(selectedIndex.value - 1, 0)
  } else if (event.key === 'Enter') {
    event.preventDefault()
    handleSelectItem(filteredItems.value[selectedIndex.value])
  } else if (event.key === 'Escape') {
    closePalette()
  }
}

const handleSelectItem = (item) => {
  if (!item) return
  
  switch (item.type) {
    case 'action':
      if (item.id === 'create-note') {
        emit('create-note')
        closePalette()
      }
      break
    case 'search':
      emit('search', searchQuery.value)
      closePalette()
      break
    case 'note':
      emit('edit-note', item.data)
      closePalette()
      break
    case 'tag':
      emit('select-tag', item.data.id)
      closePalette()
      break
  }
}

const closePalette = () => {
  dialogVisible.value = false
  searchQuery.value = ''
  selectedIndex.value = 0
}

watch(() => props.visible, (newValue) => {
  if (newValue) {
    selectedIndex.value = 0
    setTimeout(() => {
      if (inputRef.value) {
        inputRef.value.focus()
      }
    }, 100)
  }
})

watch(() => filteredItems.value, () => {
  selectedIndex.value = 0
})

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
})
</script>

<template>
  <Teleport to="body">
    <el-dialog
      v-model="dialogVisible"
      title="命令面板"
      width="600px"
      class="command-palette-dialog"
      :show-close="false"
      :close-on-click-modal="true"
      :close-on-press-escape="true"
    >
      <div class="command-palette">
        <div class="search-section">
          <el-input
            ref="inputRef"
            v-model="searchQuery"
            placeholder="输入命令、笔记标题或标签..."
            class="search-input"
            size="large"
            clearable
          >
            <template #prefix>
              <span class="search-icon">🔍</span>
            </template>
          </el-input>
        </div>
        
        <div class="results-section">
          <div 
            v-for="(item, index) in filteredItems" 
            :key="item.id"
            class="result-item"
            :class="{ selected: index === selectedIndex }"
            @click="handleSelectItem(item)"
          >
            <span class="item-icon">{{ item.icon }}</span>
            <span class="item-label">{{ item.label }}</span>
          </div>
          
          <div v-if="filteredItems.length === 0" class="no-results">
            <span class="no-results-icon">🔍</span>
            <span class="no-results-text">没有找到匹配的项</span>
          </div>
        </div>
        
        <div class="help-section">
          <span class="help-item"><kbd>↑</kbd><kbd>↓</kbd> 选择</span>
          <span class="help-item"><kbd>Enter</kbd> 确认</span>
          <span class="help-item"><kbd>Esc</kbd> 关闭</span>
        </div>
      </div>
    </el-dialog>
  </Teleport>
</template>

<style scoped>
.command-palette-dialog :deep(.el-dialog) {
  border-radius: 12px;
  overflow: hidden;
}

.command-palette-dialog :deep(.el-dialog__header) {
  display: none;
}

.command-palette-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.command-palette {
  display: flex;
  flex-direction: column;
  max-height: 70vh;
}

.search-section {
  padding: 16px;
  border-bottom: 1px solid var(--border-color);
}

.search-input {
  width: 100%;
}

.search-input :deep(.el-input__wrapper) {
  background: var(--search-bg);
  border: 1px solid var(--border-color);
  box-shadow: none;
  border-radius: 8px;
}

.search-icon {
  margin-right: 8px;
  font-size: 16px;
}

.results-section {
  flex: 1;
  overflow-y: auto;
  max-height: 400px;
  padding: 8px 0;
}

.result-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.result-item:hover,
.result-item.selected {
  background: var(--hover-bg);
}

.result-item.selected {
  background: var(--primary-bg);
}

.item-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.item-label {
  font-size: 14px;
  color: var(--text-color);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.no-results {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: var(--text-secondary);
}

.no-results-icon {
  font-size: 32px;
  margin-bottom: 12px;
  opacity: 0.5;
}

.no-results-text {
  font-size: 14px;
}

.help-section {
  display: flex;
  gap: 16px;
  padding: 12px 16px;
  border-top: 1px solid var(--border-color);
  background: var(--bg-secondary);
}

.help-item {
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 4px;
}

.help-item kbd {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 11px;
  padding: 2px 6px;
  background: var(--code-bg);
  border: 1px solid var(--border-color);
  border-radius: 4px;
  color: var(--text-secondary);
}

@media (max-width: 768px) {
  .command-palette-dialog :deep(.el-dialog) {
    width: 95vw !important;
    max-width: none;
  }
  
  .help-section {
    flex-wrap: wrap;
    gap: 8px;
  }
}
</style>
