<script setup>
import { ref, computed, watch, onMounted, nextTick, h } from 'vue'
import { ElMessage } from 'element-plus'

const TagIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '14',
  height: '14'
}, [
  h('path', { d: 'M2 5.5A3.5 3.5 0 0 1 5.5 2h6a1.5 1.5 0 0 1 1.06.44l7.5 7.5a1.5 1.5 0 0 1 0 2.12l-6.5 6.5a1.5 1.5 0 0 1-2.12 0l-7.5-7.5A1.5 1.5 0 0 1 3.5 11.5v-6ZM5.5 4A1.5 1.5 0 0 0 4 5.5v6a.5.5 0 0 0 .15.35l7.5 7.5a.5.5 0 0 0 .7 0l6.5-6.5a.5.5 0 0 0 0-.7l-7.5-7.5A.5.5 0 0 0 11 5.5h-6A1.5 1.5 0 0 0 5.5 4Z' }),
  h('path', { d: 'M7 7a1 1 0 1 0 0 2 1 1 0 0 0 0-2Z' })
])

const SaveIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M17 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V7l-4-4Z', opacity: '0.5' }),
  h('path', { d: 'M16 3v4a1 1 0 0 0 1 1h4' }),
  h('path', { d: 'M12 12a4 4 0 1 0 0 8 4 4 0 0 0 0-8Z' }),
  h('path', { d: 'M6 3h4v5H6z' })
])

const CloseIcon = () => h('svg', {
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
  h('path', { d: 'M18 6L6 18M6 6l12 12' })
])

const CalendarIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M8 2V5M16 2V5M3.5 9.08984H20.5', opacity: '0.5' }),
  h('path', { d: 'M21 16C21 18.2091 19.2091 20 17 20H7C4.79086 20 3 18.2091 3 16V9C3 6.79086 4.79086 5 7 5H17C19.2091 5 21 6.79086 21 9V16Z' })
])

const EditIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M16.4744 5.40402L18.5958 3.28255C19.3769 2.50145 20.6432 2.50145 21.4243 3.28255C22.2054 4.06366 22.2054 5.32996 21.4243 6.11107L10.0706 17.4647C9.89446 17.6409 9.66914 17.7611 9.42513 17.8123L6.02044 18.4933C5.45294 18.6068 4.92067 18.2571 4.80719 17.6896L4.12617 14.2849C4.07498 14.0409 4.19515 13.8156 4.37132 13.6394L16.4744 5.40402Z', opacity: '0.5' }),
  h('path', { d: 'M5 22H19' })
])

const DocumentIcon = () => h('svg', {
  xmlns: 'http://www.w3.org/2000/svg',
  viewBox: '0 0 24 24',
  fill: 'currentColor',
  width: '16',
  height: '16'
}, [
  h('path', { d: 'M7 18H14M7 14H17M7 10H10', opacity: '0.5' }),
  h('path', { d: 'M3 8V20C3 21.1046 3.89543 22 5 22H19C20.1046 22 21 21.1046 21 20V8L15 2H5C3.89543 2 3 2.89543 3 4V8Z' }),
  h('path', { d: 'M15 2V8H21' })
])

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  note: {
    type: Object,
    default: null
  },
  tags: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:visible', 'save', 'cancel'])

const title = ref('')
const content = ref('')
const selectedTags = ref([])
const isEditMode = ref(false)
const titleInputRef = ref(null)

const dialogVisible = computed({
  get: () => props.visible,
  set: (value) => emit('update:visible', value)
})

const availableTags = computed(() => {
  return props.tags.map(tag => ({
    ...tag,
    label: tag.name,
    value: tag.id
  }))
})

const dialogTitle = computed(() => {
  return isEditMode.value ? '编辑笔记' : '新建笔记'
})

const wordCount = computed(() => {
  return content.value.length
})

const initEditor = () => {
  if (props.note && props.note.id) {
    isEditMode.value = true
    title.value = props.note.title || ''
    content.value = props.note.content || ''
    selectedTags.value = [...(props.note.tags || [])]
  } else {
    isEditMode.value = false
    title.value = ''
    content.value = ''
    selectedTags.value = []
  }
}

const focusTitle = () => {
  nextTick(() => {
    if (titleInputRef.value) {
      titleInputRef.value.focus()
    }
  })
}

const handleSave = () => {
  if (!title.value.trim()) {
    ElMessage.warning('请输入笔记标题')
    return
  }
  
  emit('save', {
    title: title.value.trim(),
    content: content.value,
    tags: selectedTags.value
  })
}

const handleCancel = () => {
  emit('cancel')
}

const handleClose = () => {
  if (title.value.trim() || content.value.trim()) {
    // 这里可以添加确认对话框
  }
  emit('update:visible', false)
}

const handleKeydown = (event) => {
  if ((event.ctrlKey || event.metaKey) && event.key === 's') {
    event.preventDefault()
    handleSave()
  }
  
  if (event.key === 'Escape') {
    handleCancel()
  }
}

watch(() => props.visible, (newValue) => {
  if (newValue) {
    initEditor()
    focusTitle()
  }
})

watch(() => props.note, () => {
  if (props.visible) {
    initEditor()
  }
})

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})
</script>

<template>
  <el-dialog
    v-model="dialogVisible"
    :title="dialogTitle"
    width="700px"
    class="note-editor-dialog"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="handleClose"
  >
    <div class="editor-content">
      <div class="editor-header">
        <div class="title-section">
          <component :is="DocumentIcon" class="title-icon" />
          <el-input
            ref="titleInputRef"
            v-model="title"
            class="title-input"
            placeholder="输入笔记标题..."
            maxlength="100"
            show-word-limit
            size="large"
          />
        </div>

        <div class="tags-section" v-if="availableTags.length > 0">
          <div class="section-label">
            <component :is="TagIcon" class="label-icon" />
            <span>标签</span>
          </div>
          <el-select
            v-model="selectedTags"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="选择或创建标签"
            class="tags-select"
            style="width: 100%"
          >
            <el-option
              v-for="tag in availableTags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            >
              <div class="tag-option">
                <span class="tag-dot" :style="{ backgroundColor: tag.color }"></span>
                <span class="tag-name">{{ tag.name }}</span>
              </div>
            </el-option>
          </el-select>
        </div>
      </div>

      <div class="editor-body">
        <el-input
          v-model="content"
          type="textarea"
          placeholder="开始记录你的想法..."
          :rows="12"
          maxlength="10000"
          show-word-limit
          class="content-textarea"
        />
      </div>

      <div class="editor-footer">
        <div class="meta-info">
          <div class="meta-item" v-if="note && note.createdAt">
            <component :is="CalendarIcon" class="meta-icon" />
            <span class="meta-text">
              创建于 {{ new Date(note.createdAt).toLocaleDateString('zh-CN') }}
            </span>
          </div>
          <div class="meta-item" v-if="note && note.updatedAt">
            <component :is="CalendarIcon" class="meta-icon" />
            <span class="meta-text">
              最后编辑于 {{ new Date(note.updatedAt).toLocaleDateString('zh-CN') }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel">
          <component :is="CloseIcon" class="btn-icon" />
          <span>取消</span>
        </el-button>
        <el-button type="primary" @click="handleSave">
          <component :is="SaveIcon" class="btn-icon" />
          <span>保存 (Ctrl+S)</span>
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
.note-editor-dialog :deep(.el-dialog) {
  border-radius: 12px;
  overflow: hidden;
}

.note-editor-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
  margin: 0;
}

.note-editor-dialog :deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.note-editor-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.note-editor-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--border-color);
}

.editor-content {
  display: flex;
  flex-direction: column;
  max-height: 70vh;
}

.editor-header {
  padding: 24px;
  border-bottom: 1px solid var(--border-color);
}

.title-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.title-icon {
  width: 24px;
  height: 24px;
  color: var(--primary-color);
  flex-shrink: 0;
}

.title-input {
  flex: 1;
}

.title-input :deep(.el-input__wrapper) {
  background: transparent;
  border: none;
  box-shadow: none;
  padding: 0;
}

.title-input :deep(.el-input__inner) {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-color);
}

.title-input :deep(.el-input__inner::placeholder) {
  color: var(--text-secondary);
  font-weight: 400;
}

.tags-section {
  margin-top: 16px;
}

.section-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.label-icon {
  width: 14px;
  height: 14px;
}

.tags-select :deep(.el-select__tags) {
  flex-wrap: wrap;
}

.tag-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tag-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.tag-name {
  font-size: 14px;
}

.editor-body {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.content-textarea :deep(.el-textarea__inner) {
  background: transparent;
  border: none;
  box-shadow: none;
  resize: none;
  font-size: 15px;
  line-height: 1.8;
  padding: 0;
}

.content-textarea :deep(.el-textarea__inner::placeholder) {
  color: var(--text-secondary);
}

.editor-footer {
  padding: 16px 24px;
  border-top: 1px solid var(--border-color);
}

.meta-info {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.meta-item {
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

.dialog-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
}

.dialog-footer .el-button {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  border-radius: 8px;
  font-weight: 500;
}

.btn-icon {
  width: 16px;
  height: 16px;
}

@media (max-width: 768px) {
  .note-editor-dialog :deep(.el-dialog) {
    width: 95vw !important;
    max-width: none;
    margin: 5vh 0 0 0 !important;
    height: 90vh;
  }
  
  .editor-header,
  .editor-body,
  .editor-footer {
    padding: 16px;
  }
  
  .title-input :deep(.el-input__inner) {
    font-size: 18px;
  }
  
  .dialog-footer .el-button {
    flex: 1;
    justify-content: center;
  }
  
  .meta-info {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
