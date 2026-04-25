<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick, h } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import { noteApi } from '../../api/note'
import 'highlight.js/styles/atom-one-dark.css'

const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight: function (str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return '<pre class="hljs"><code>' +
               hljs.highlight(str, { language: lang, ignoreIllegals: true }).value +
               '</code></pre>'
      } catch (__) {}
    }

    return '<pre class="hljs"><code>' + md.utils.escapeHtml(str) + '</code></pre>'
  }
})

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
const viewMode = ref('split')

const versions = ref([])
const isVersionPanelVisible = ref(false)
const selectedVersion = ref(null)
const isCompareMode = ref(false)
const compareVersion = ref(null)
const autoSaveTimer = ref(null)
const lastAutoSaveTime = ref(null)
const isAutoSaving = ref(false)
const originalTitle = ref('')
const originalContent = ref('')

const fontSize = ref(15)
const contentTextareaRef = ref(null)

const fontSizes = [12, 13, 14, 15, 16, 17, 18, 20, 22, 24]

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

const renderedContent = computed(() => {
  return md.render(content.value || '')
})

const selectedVersionContent = computed(() => {
  if (selectedVersion.value) {
    return md.render(selectedVersion.value.content || '')
  }
  return ''
})

const compareVersionContent = computed(() => {
  if (compareVersion.value) {
    return md.render(compareVersion.value.content || '')
  }
  return ''
})

const hasUnsavedChanges = computed(() => {
  return (
    title.value !== originalTitle.value ||
    content.value !== originalContent.value
  )
})

const initEditor = () => {
  if (props.note && props.note.id) {
    isEditMode.value = true
    title.value = props.note.title || ''
    content.value = props.note.content || ''
    originalTitle.value = props.note.title || ''
    originalContent.value = props.note.content || ''
    selectedTags.value = [...(props.note.tags || [])]
    loadVersions()
    startAutoSave()
  } else {
    isEditMode.value = false
    title.value = ''
    content.value = ''
    originalTitle.value = ''
    originalContent.value = ''
    selectedTags.value = []
    versions.value = []
    stopAutoSave()
  }
  
  isVersionPanelVisible.value = false
  selectedVersion.value = null
  isCompareMode.value = false
  compareVersion.value = null
}

const loadVersions = async () => {
  if (!props.note || !props.note.id) return
  
  try {
    const response = await noteApi.getVersions(props.note.id)
    versions.value = response || []
  } catch (e) {
    console.error('Failed to load versions:', e)
  }
}

const startAutoSave = () => {
  stopAutoSave()
  
  if (!props.note || !props.note.id) return
  
  autoSaveTimer.value = setInterval(async () => {
    if (!hasUnsavedChanges.value) return
    
    await saveDraft()
  }, 30 * 60 * 1000)
}

const stopAutoSave = () => {
  if (autoSaveTimer.value) {
    clearInterval(autoSaveTimer.value)
    autoSaveTimer.value = null
  }
}

const saveDraft = async () => {
  if (!props.note || !props.note.id) return
  
  isAutoSaving.value = true
  try {
    await noteApi.saveDraft(props.note.id, {
      title: title.value,
      content: content.value
    })
    lastAutoSaveTime.value = new Date()
    ElMessage.success('草稿已自动保存')
    await loadVersions()
  } catch (e) {
    console.error('Failed to save draft:', e)
    ElMessage.error('自动保存失败')
  } finally {
    isAutoSaving.value = false
  }
}

const toggleVersionPanel = () => {
  isVersionPanelVisible.value = !isVersionPanelVisible.value
  if (isVersionPanelVisible.value) {
    loadVersions()
  }
}

const selectVersion = (version) => {
  if (isCompareMode.value) {
    if (!selectedVersion.value) {
      selectedVersion.value = version
    } else if (!compareVersion.value && selectedVersion.value.id !== version.id) {
      compareVersion.value = version
    }
  } else {
    selectedVersion.value = version
    compareVersion.value = null
  }
}

const restoreVersion = async (version) => {
  if (!props.note || !props.note.id) return
  
  try {
    await ElMessageBox.confirm(
      `确定要恢复到版本 ${version.versionNumber} 吗？当前未保存的更改将丢失。`,
      '恢复版本',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await noteApi.restoreVersion(props.note.id, version.id)
    
    if (response) {
      title.value = response.title || ''
      content.value = response.content || ''
      originalTitle.value = response.title || ''
      originalContent.value = response.content || ''
      
      ElMessage.success('版本已恢复')
      await loadVersions()
      
      selectedVersion.value = null
      isCompareMode.value = false
      compareVersion.value = null
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('Failed to restore version:', e)
      ElMessage.error('恢复版本失败')
    }
  }
}

const toggleCompareMode = () => {
  isCompareMode.value = !isCompareMode.value
  if (!isCompareMode.value) {
    compareVersion.value = null
  }
}

const clearCompareSelection = () => {
  selectedVersion.value = null
  compareVersion.value = null
}

const formatVersionTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getVersionTypeLabel = (version) => {
  if (version.isDraft) {
    return '草稿'
  }
  return '版本'
}

const insertMarkdown = (type) => {
  const textarea = document.querySelector('.content-textarea textarea')
  if (!textarea) return
  
  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const selectedText = content.value.substring(start, end)
  
  let insertText = ''
  
  switch (type) {
    case 'bold':
      insertText = selectedText ? `**${selectedText}**` : '****'
      break
    case 'italic':
      insertText = selectedText ? `*${selectedText}*` : '**'
      break
    case 'heading':
      insertText = selectedText ? `# ${selectedText}` : '# '
      break
    case 'heading2':
      insertText = selectedText ? `## ${selectedText}` : '## '
      break
    case 'heading3':
      insertText = selectedText ? `### ${selectedText}` : '### '
      break
    case 'link':
      insertText = selectedText ? `[${selectedText}](url)` : '[](url)'
      break
    case 'image':
      insertText = selectedText ? `![${selectedText}](image-url)` : '![alt-text](image-url)'
      break
    case 'code':
      insertText = selectedText ? `\`${selectedText}\`` : '``'
      break
    case 'code-block':
      insertText = selectedText ? `\`\`\`\n${selectedText}\n\`\`\`` : '```\n\n```'
      break
    case 'quote':
      insertText = selectedText ? `> ${selectedText}` : '> '
      break
    case 'list':
      insertText = selectedText ? `- ${selectedText}` : '- '
      break
    case 'ordered-list':
      insertText = selectedText ? `1. ${selectedText}` : '1. '
      break
    case 'divider':
      insertText = '\n---\n'
      break
    case 'table':
      insertText = `| 表头1 | 表头2 | 表头3 |
| --- | --- | --- |
| 内容1 | 内容2 | 内容3 |
| 内容4 | 内容5 | 内容6 |`
      break
  }
  
  const newContent = content.value.substring(0, start) + insertText + content.value.substring(end)
  content.value = newContent
  
  nextTick(() => {
    if (textarea) {
      const newCursorPos = start + insertText.length
      textarea.focus()
      textarea.setSelectionRange(newCursorPos, newCursorPos)
    }
  })
}

const increaseFontSize = () => {
  const currentIndex = fontSizes.indexOf(fontSize.value)
  if (currentIndex < fontSizes.length - 1) {
    fontSize.value = fontSizes[currentIndex + 1]
  }
}

const decreaseFontSize = () => {
  const currentIndex = fontSizes.indexOf(fontSize.value)
  if (currentIndex > 0) {
    fontSize.value = fontSizes[currentIndex - 1]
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
  } else {
    stopAutoSave()
    isVersionPanelVisible.value = false
    selectedVersion.value = null
    isCompareMode.value = false
    compareVersion.value = null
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

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
  stopAutoSave()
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

      <div class="markdown-toolbar">
        <div class="toolbar-group">
          <el-tooltip content="标题 H1" placement="top">
            <el-button size="small" text @click="insertMarkdown('heading')">
              <span class="toolbar-btn">H1</span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="标题 H2" placement="top">
            <el-button size="small" text @click="insertMarkdown('heading2')">
              <span class="toolbar-btn">H2</span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="标题 H3" placement="top">
            <el-button size="small" text @click="insertMarkdown('heading3')">
              <span class="toolbar-btn">H3</span>
            </el-button>
          </el-tooltip>
        </div>
        
        <div class="toolbar-divider"></div>
        
        <div class="toolbar-group">
          <el-tooltip content="加粗 (Ctrl+B)" placement="top">
            <el-button size="small" text @click="insertMarkdown('bold')">
              <span class="toolbar-btn"><strong>B</strong></span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="斜体 (Ctrl+I)" placement="top">
            <el-button size="small" text @click="insertMarkdown('italic')">
              <span class="toolbar-btn"><em>I</em></span>
            </el-button>
          </el-tooltip>
        </div>
        
        <div class="toolbar-divider"></div>
        
        <div class="toolbar-group">
          <el-tooltip content="无序列表" placement="top">
            <el-button size="small" text @click="insertMarkdown('list')">
              <span class="toolbar-btn">•</span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="有序列表" placement="top">
            <el-button size="small" text @click="insertMarkdown('ordered-list')">
              <span class="toolbar-btn">1.</span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="引用" placement="top">
            <el-button size="small" text @click="insertMarkdown('quote')">
              <span class="toolbar-btn">❝</span>
            </el-button>
          </el-tooltip>
        </div>
        
        <div class="toolbar-divider"></div>
        
        <div class="toolbar-group">
          <el-tooltip content="链接" placement="top">
            <el-button size="small" text @click="insertMarkdown('link')">
              <span class="toolbar-btn">🔗</span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="图片" placement="top">
            <el-button size="small" text @click="insertMarkdown('image')">
              <span class="toolbar-btn">🖼️</span>
            </el-button>
          </el-tooltip>
        </div>
        
        <div class="toolbar-divider"></div>
        
        <div class="toolbar-group">
          <el-tooltip content="行内代码" placement="top">
            <el-button size="small" text @click="insertMarkdown('code')">
              <span class="toolbar-btn">`<code>`</span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="代码块" placement="top">
            <el-button size="small" text @click="insertMarkdown('code-block')">
              <span class="toolbar-btn">```</span>
            </el-button>
          </el-tooltip>
        </div>
        
        <div class="toolbar-divider"></div>
        
        <div class="toolbar-group">
          <el-tooltip content="分隔线" placement="top">
            <el-button size="small" text @click="insertMarkdown('divider')">
              <span class="toolbar-btn">—</span>
            </el-button>
          </el-tooltip>
          <el-tooltip content="表格" placement="top">
            <el-button size="small" text @click="insertMarkdown('table')">
              <span class="toolbar-btn">📊</span>
            </el-button>
          </el-tooltip>
        </div>
        
        <div class="toolbar-spacer"></div>
        
        <div class="toolbar-group">
          <el-tooltip content="减小字体" placement="top">
            <el-button size="small" text @click="decreaseFontSize">
              <span class="toolbar-btn">A-</span>
            </el-button>
          </el-tooltip>
          <span class="font-size-display">{{ fontSize }}px</span>
          <el-tooltip content="增大字体" placement="top">
            <el-button size="small" text @click="increaseFontSize">
              <span class="toolbar-btn">A+</span>
            </el-button>
          </el-tooltip>
        </div>
        
        <div class="toolbar-divider"></div>
        
        <div class="toolbar-group">
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button value="edit">编辑</el-radio-button>
            <el-radio-button value="split">分栏</el-radio-button>
            <el-radio-button value="preview">预览</el-radio-button>
          </el-radio-group>
        </div>
        
        <div class="toolbar-divider"></div>
        
        <div class="toolbar-group">
          <el-button 
            v-if="isEditMode" 
            size="small" 
            :type="isVersionPanelVisible ? 'primary' : 'default'"
            @click="toggleVersionPanel"
            :loading="isAutoSaving"
          >
            <span v-if="isAutoSaving">保存中...</span>
            <span v-else>版本历史</span>
          </el-button>
        </div>
      </div>

      <div class="editor-body" :class="{ 'with-version-panel': isVersionPanelVisible }">
        <div class="main-content-area">
          <div 
            class="editor-section"
            :class="{ 'full-width': viewMode === 'edit' }"
            v-show="viewMode !== 'preview'"
          >
            <el-input
              ref="contentTextareaRef"
              v-model="content"
              type="textarea"
              placeholder="开始记录你的想法...

支持 Markdown 语法：
- 使用 # 表示标题
- 使用 **文字** 表示加粗
- 使用 *文字* 表示斜体
- 使用 ``` 表示代码块
- 使用 - 或 * 表示列表"
              :rows="12"
              maxlength="10000"
              show-word-limit
              class="content-textarea"
              :style="{ fontSize: fontSize + 'px' }"
            />
          </div>
          
          <div 
            class="preview-section"
            :class="{ 'full-width': viewMode === 'preview' }"
            v-show="viewMode !== 'edit'"
          >
            <div class="markdown-preview" v-html="renderedContent"></div>
          </div>
        </div>
        
        <div 
          class="version-panel"
          v-show="isVersionPanelVisible"
        >
          <div class="version-panel-header">
            <h3 class="panel-title">版本历史</h3>
            <div class="panel-actions">
              <el-button 
                size="small" 
                :type="isCompareMode ? 'primary' : 'default'"
                @click="toggleCompareMode"
              >
                {{ isCompareMode ? '退出对比' : '对比版本' }}
              </el-button>
              <el-button 
                v-if="isCompareMode && (selectedVersion || compareVersion)"
                size="small"
                @click="clearCompareSelection"
              >
                清除选择
              </el-button>
            </div>
          </div>
          
          <div class="version-list">
            <div 
              v-for="version in versions" 
              :key="version.id"
              class="version-item"
              :class="{ 
                'selected': selectedVersion?.id === version.id,
                'compare-selected': compareVersion?.id === version.id,
                'draft': version.isDraft
              }"
              @click="selectVersion(version)"
            >
              <div class="version-info">
                <div class="version-header">
                  <span class="version-number">
                    {{ getVersionTypeLabel(version) }} {{ version.versionNumber }}
                  </span>
                  <el-tag 
                    v-if="version.isDraft" 
                    size="small" 
                    type="warning"
                  >
                    草稿
                  </el-tag>
                </div>
                <div class="version-time">
                  {{ formatVersionTime(version.createdAt) }}
                </div>
                <div class="version-title" v-if="version.title">
                  {{ version.title }}
                </div>
              </div>
              <div class="version-actions" v-if="!isCompareMode">
                <el-button 
                  size="small" 
                  type="primary" 
                  @click.stop="restoreVersion(version)"
                >
                  恢复
                </el-button>
              </div>
            </div>
            
            <div v-if="versions.length === 0" class="no-versions">
              <span class="no-versions-icon">📋</span>
              <span class="no-versions-text">暂无版本记录</span>
            </div>
          </div>
          
          <div class="version-preview" v-if="selectedVersion && !isCompareMode">
            <div class="version-preview-header">
              <h4 class="preview-title">
                预览: {{ getVersionTypeLabel(selectedVersion) }} {{ selectedVersion.versionNumber }}
              </h4>
            </div>
            <div class="version-preview-content">
              <div class="markdown-preview" v-html="selectedVersionContent"></div>
            </div>
          </div>
          
          <div class="version-compare" v-if="isCompareMode && selectedVersion && compareVersion">
            <div class="compare-header">
              <div class="compare-title-left">
                <h4>{{ getVersionTypeLabel(selectedVersion) }} {{ selectedVersion.versionNumber }}</h4>
                <span class="compare-time">{{ formatVersionTime(selectedVersion.createdAt) }}</span>
              </div>
              <div class="compare-divider">VS</div>
              <div class="compare-title-right">
                <h4>{{ getVersionTypeLabel(compareVersion) }} {{ compareVersion.versionNumber }}</h4>
                <span class="compare-time">{{ formatVersionTime(compareVersion.createdAt) }}</span>
              </div>
            </div>
            <div class="compare-content">
              <div class="compare-section">
                <div class="markdown-preview" v-html="selectedVersionContent"></div>
              </div>
              <div class="compare-divider-vertical"></div>
              <div class="compare-section">
                <div class="markdown-preview" v-html="compareVersionContent"></div>
              </div>
            </div>
          </div>
          
          <div class="compare-hint" v-if="isCompareMode && (!selectedVersion || !compareVersion)">
            <span v-if="!selectedVersion && !compareVersion">
              请选择两个版本进行对比
            </span>
            <span v-else-if="selectedVersion && !compareVersion">
              已选择第一个版本，请选择第二个版本
            </span>
          </div>
        </div>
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

.markdown-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  padding: 8px 24px;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-secondary);
}

.toolbar-group {
  display: flex;
  align-items: center;
  gap: 2px;
}

.toolbar-divider {
  width: 1px;
  height: 20px;
  background: var(--border-color);
  margin: 0 8px;
}

.toolbar-spacer {
  flex: 1;
}

.toolbar-btn {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-color);
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.2s;
}

.toolbar-btn:hover {
  background: var(--hover-bg);
}

.font-size-display {
  font-size: 12px;
  color: var(--text-secondary);
  padding: 0 4px;
  min-width: 40px;
  text-align: center;
}

.editor-body {
  flex: 1;
  padding: 0;
  overflow-y: auto;
  display: flex;
}

.editor-body.with-version-panel {
  display: flex;
}

.main-content-area {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.editor-section {
  flex: 1;
  padding: 24px;
  border-right: 1px solid var(--border-color);
  overflow-y: auto;
}

.preview-section {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

.version-panel {
  width: 400px;
  border-left: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  background: var(--bg-secondary);
}

.version-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  color: var(--text-color);
}

.panel-actions {
  display: flex;
  gap: 8px;
}

.version-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 12px;
}

.version-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12px 16px;
  margin-bottom: 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: var(--bg-color);
  border: 1px solid transparent;
}

.version-item:hover {
  background: var(--hover-bg);
}

.version-item.selected {
  background: var(--primary-bg);
  border-color: var(--primary-color);
}

.version-item.compare-selected {
  background: rgba(245, 108, 108, 0.1);
  border-color: var(--danger-color);
}

.version-item.draft {
  background: rgba(230, 162, 60, 0.05);
}

.version-info {
  flex: 1;
  min-width: 0;
}

.version-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.version-number {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-color);
}

.version-time {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 4px;
}

.version-title {
  font-size: 13px;
  color: var(--text-color);
  opacity: 0.8;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.version-actions {
  margin-left: 12px;
}

.no-versions {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: var(--text-secondary);
}

.no-versions-icon {
  font-size: 32px;
  margin-bottom: 12px;
  opacity: 0.5;
}

.no-versions-text {
  font-size: 14px;
}

.version-preview {
  display: flex;
  flex-direction: column;
  max-height: 300px;
  border-top: 1px solid var(--border-color);
}

.version-preview-header {
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-color);
}

.preview-title {
  font-size: 14px;
  font-weight: 600;
  margin: 0;
  color: var(--text-color);
}

.version-preview-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.version-compare {
  display: flex;
  flex-direction: column;
  max-height: 400px;
  border-top: 1px solid var(--border-color);
}

.compare-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-color);
}

.compare-title-left,
.compare-title-right {
  flex: 1;
  text-align: center;
}

.compare-title-left h4,
.compare-title-right h4 {
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 4px 0;
  color: var(--text-color);
}

.compare-time {
  font-size: 11px;
  color: var(--text-secondary);
}

.compare-divider {
  padding: 0 16px;
  font-size: 14px;
  font-weight: 600;
  color: var(--primary-color);
}

.compare-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.compare-section {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.compare-divider-vertical {
  width: 1px;
  background: var(--border-color);
}

.compare-hint {
  padding: 20px;
  text-align: center;
  color: var(--text-secondary);
  font-size: 14px;
  border-top: 1px solid var(--border-color);
}

.editor-section.full-width,
.preview-section.full-width {
  border-right: none;
  flex: 1 1 100%;
}

.content-textarea :deep(.el-textarea__inner) {
  background: transparent;
  border: none;
  box-shadow: none;
  resize: none;
  font-size: 15px;
  line-height: 1.8;
  padding: 0;
  height: 100%;
  min-height: 300px;
}

.content-textarea :deep(.el-textarea__inner::placeholder) {
  color: var(--text-secondary);
}

.markdown-preview {
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-color);
}

.markdown-preview :deep(h1),
.markdown-preview :deep(h2),
.markdown-preview :deep(h3),
.markdown-preview :deep(h4),
.markdown-preview :deep(h5),
.markdown-preview :deep(h6) {
  margin-top: 1.5em;
  margin-bottom: 0.5em;
  font-weight: 600;
  line-height: 1.2;
}

.markdown-preview :deep(h1) {
  font-size: 2em;
  border-bottom: 1px solid var(--border-color);
  padding-bottom: 0.3em;
}

.markdown-preview :deep(h2) {
  font-size: 1.5em;
  border-bottom: 1px solid var(--border-color);
  padding-bottom: 0.3em;
}

.markdown-preview :deep(h3) {
  font-size: 1.25em;
}

.markdown-preview :deep(p) {
  margin: 1em 0;
}

.markdown-preview :deep(ul),
.markdown-preview :deep(ol) {
  margin: 1em 0;
  padding-left: 2em;
}

.markdown-preview :deep(ul) {
  list-style-type: disc;
}

.markdown-preview :deep(ol) {
  list-style-type: decimal;
}

.markdown-preview :deep(li) {
  margin: 0.5em 0;
  display: list-item;
}

.markdown-preview :deep(blockquote) {
  margin: 1em 0;
  padding: 0.5em 1em;
  border-left: 4px solid var(--primary-color);
  background: var(--bg-secondary);
  color: var(--text-secondary);
}

.markdown-preview :deep(pre) {
  margin: 1em 0;
  padding: 1em;
  background: var(--bg-secondary);
  border-radius: 8px;
  overflow-x: auto;
}

.markdown-preview :deep(code) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 0.9em;
  background: var(--bg-secondary);
  padding: 0.2em 0.4em;
  border-radius: 4px;
}

.markdown-preview :deep(pre code) {
  background: transparent;
  padding: 0;
}

.markdown-preview :deep(table) {
  width: 100%;
  margin: 1em 0;
  border-collapse: collapse;
}

.markdown-preview :deep(th),
.markdown-preview :deep(td) {
  border: 1px solid var(--border-color);
  padding: 0.5em 1em;
  text-align: left;
}

.markdown-preview :deep(th) {
  background: var(--bg-secondary);
  font-weight: 600;
}

.markdown-preview :deep(hr) {
  margin: 2em 0;
  border: none;
  border-top: 1px solid var(--border-color);
}

.markdown-preview :deep(a) {
  color: var(--primary-color);
  text-decoration: none;
}

.markdown-preview :deep(a:hover) {
  text-decoration: underline;
}

.markdown-preview :deep(img) {
  max-width: 100%;
  border-radius: 8px;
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
