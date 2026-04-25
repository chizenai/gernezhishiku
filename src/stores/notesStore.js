import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { noteApi } from '../api/note'

export const useNotesStore = defineStore('notes', () => {
  const notes = ref([])
  const isLoading = ref(false)
  const error = ref(null)
  
  const getNotes = computed(() => {
    return [...notes.value].sort((a, b) => {
      if (a.isPinned === b.isPinned) {
        return a.sortOrder - b.sortOrder
      }
      return a.isPinned ? -1 : 1
    })
  })
  
  const getNoteById = (id) => {
    return notes.value.find(note => note.id === id)
  }
  
  const getNotesByTag = (tagId) => {
    return notes.value.filter(note => 
      note.tags && note.tags.some(tag => tag.id === tagId)
    )
  }
  
  const searchNotes = (query) => {
    const lowerQuery = query.toLowerCase()
    return notes.value.filter(note =>
      note.title.toLowerCase().includes(lowerQuery) ||
      (note.content && note.content.toLowerCase().includes(lowerQuery))
    )
  }
  
  async function fetchNotes(params = {}) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await noteApi.getAllNotes(params)
      notes.value = response || []
    } catch (e) {
      error.value = e.message || '获取笔记列表失败'
      console.error('Failed to fetch notes:', e)
    } finally {
      isLoading.value = false
    }
  }
  
  async function addNote(note) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await noteApi.createNote({
        title: note.title || '未命名笔记',
        content: note.content || '',
        isPinned: note.isPinned || false,
        tagIds: note.tags || []
      })
      notes.value.unshift(response)
      return response
    } catch (e) {
      error.value = e.message || '创建笔记失败'
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  async function updateNote(id, updates) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await noteApi.updateNote(id, {
        title: updates.title,
        content: updates.content,
        isPinned: updates.isPinned,
        tagIds: updates.tags
      })
      const index = notes.value.findIndex(note => note.id === id)
      if (index !== -1) {
        notes.value[index] = response
      }
      return response
    } catch (e) {
      error.value = e.message || '更新笔记失败'
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  async function deleteNote(id) {
    try {
      await noteApi.deleteNote(id)
      const index = notes.value.findIndex(note => note.id === id)
      if (index !== -1) {
        notes.value.splice(index, 1)
      }
      return true
    } catch (e) {
      error.value = e.message || '删除笔记失败'
      return false
    }
  }
  
  async function togglePin(id) {
    try {
      const response = await noteApi.togglePin(id)
      const note = getNoteById(id)
      if (note) {
        note.isPinned = response.isPinned
      }
      return true
    } catch (e) {
      error.value = e.message || '置顶失败'
      return false
    }
  }
  
  async function duplicateNote(note) {
    try {
      const response = await noteApi.duplicateNote(note.id)
      notes.value.unshift(response)
      return response
    } catch (e) {
      error.value = e.message || '复制笔记失败'
      return null
    }
  }
  
  async function updateNotesOrder(newOrder) {
    try {
      await noteApi.reorderNotes(newOrder)
      newOrder.forEach((id, index) => {
        const note = getNoteById(id)
        if (note) {
          note.sortOrder = index + 1
        }
      })
    } catch (e) {
      error.value = e.message || '重新排序失败'
    }
  }
  
  return {
    notes,
    isLoading,
    error,
    getNotes,
    getNoteById,
    getNotesByTag,
    searchNotes,
    fetchNotes,
    addNote,
    updateNote,
    deleteNote,
    togglePin,
    duplicateNote,
    updateNotesOrder
  }
})
