import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useNotesStore = defineStore('notes', () => {
  const notes = ref([
    {
      id: 1,
      title: 'Vue 3 入门指南',
      content: 'Vue 3 是一个渐进式 JavaScript 框架，用于构建用户界面。它具有出色的性能和灵活的架构，适合各种规模的项目。Vue 3 引入了 Composition API，提供了更灵活的代码组织方式和更好的 TypeScript 支持。',
      tags: [1, 2],
      createdAt: Date.now() - 86400000,
      updatedAt: Date.now() - 3600000,
      order: 1,
      isPinned: false
    },
    {
      id: 2,
      title: 'Pinia 状态管理最佳实践',
      content: 'Pinia 是 Vue 3 的官方状态管理库。它提供了一个更简单的 API 和更好的 TypeScript 支持。使用 Pinia，你可以创建独立的 stores 来管理不同的业务逻辑，并且可以轻松地在组件之间共享状态。',
      tags: [2, 3],
      createdAt: Date.now() - 172800000,
      updatedAt: Date.now() - 7200000,
      order: 2,
      isPinned: true
    },
    {
      id: 3,
      title: 'Element Plus 使用技巧',
      content: 'Element Plus 是一个基于 Vue 3 的组件库，提供了丰富的 UI 组件。它支持暗色/亮色主题切换，并且具有良好的可访问性。在使用 Element Plus 时，可以通过自定义主题和按需引入来优化包体积。',
      tags: [1, 4],
      createdAt: Date.now() - 259200000,
      updatedAt: Date.now() - 10800000,
      order: 3,
      isPinned: false
    },
    {
      id: 4,
      title: 'JavaScript 异步编程',
      content: '异步编程是现代 JavaScript 开发的核心。从回调函数到 Promise，再到 async/await，JavaScript 提供了多种处理异步操作的方式。掌握这些技术对于构建高效的 Web 应用至关重要。',
      tags: [3, 5],
      createdAt: Date.now() - 345600000,
      updatedAt: Date.now() - 14400000,
      order: 4,
      isPinned: false
    }
  ])

  const nextId = ref(5)

  const getNotes = computed(() => {
    return [...notes.value].sort((a, b) => {
      if (a.isPinned === b.isPinned) {
        return a.order - b.order
      }
      return a.isPinned ? -1 : 1
    })
  })

  const getNoteById = (id) => {
    return notes.value.find(note => note.id === id)
  }

  const getNotesByTag = (tagId) => {
    return notes.value.filter(note => note.tags.includes(tagId))
  }

  const searchNotes = (query) => {
    const lowerQuery = query.toLowerCase()
    return notes.value.filter(note =>
      note.title.toLowerCase().includes(lowerQuery) ||
      note.content.toLowerCase().includes(lowerQuery)
    )
  }

  const addNote = (note) => {
    const newNote = {
      id: nextId.value++,
      title: note.title || '未命名笔记',
      content: note.content || '',
      tags: note.tags || [],
      createdAt: Date.now(),
      updatedAt: Date.now(),
      order: notes.value.length + 1,
      isPinned: false
    }
    notes.value.unshift(newNote)
    return newNote
  }

  const updateNote = (id, updates) => {
    const index = notes.value.findIndex(note => note.id === id)
    if (index !== -1) {
      notes.value[index] = {
        ...notes.value[index],
        ...updates,
        updatedAt: Date.now()
      }
    }
  }

  const deleteNote = (id) => {
    const index = notes.value.findIndex(note => note.id === id)
    if (index !== -1) {
      notes.value.splice(index, 1)
    }
  }

  const togglePin = (id) => {
    const note = getNoteById(id)
    if (note) {
      note.isPinned = !note.isPinned
      note.updatedAt = Date.now()
    }
  }

  const updateNotesOrder = (newOrder) => {
    newOrder.forEach((id, index) => {
      const note = getNoteById(id)
      if (note) {
        note.order = index + 1
      }
    })
  }

  return {
    notes,
    getNotes,
    getNoteById,
    getNotesByTag,
    searchNotes,
    addNote,
    updateNote,
    deleteNote,
    togglePin,
    updateNotesOrder
  }
})
