import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { tagApi } from '../api/tag'

export const useTagsStore = defineStore('tags', () => {
  const tags = ref([])
  const isLoading = ref(false)
  const error = ref(null)
  
  const getTags = computed(() => {
    return [...tags.value].sort((a, b) => {
      const dateA = a.createdAt ? new Date(a.createdAt).getTime() : 0
      const dateB = b.createdAt ? new Date(b.createdAt).getTime() : 0
      return dateA - dateB
    })
  })
  
  const getTagById = (id) => {
    return tags.value.find(tag => tag.id === id)
  }
  
  async function fetchTags() {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await tagApi.getAllTags()
      tags.value = response || []
    } catch (e) {
      error.value = e.message || '获取标签列表失败'
      console.error('Failed to fetch tags:', e)
    } finally {
      isLoading.value = false
    }
  }
  
  async function addTag(tag) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await tagApi.createTag({
        name: tag.name || '未命名标签',
        color: tag.color || generateRandomColor()
      })
      tags.value.push(response)
      return response
    } catch (e) {
      error.value = e.message || '创建标签失败'
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  async function updateTag(id, updates) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await tagApi.updateTag(id, updates)
      const index = tags.value.findIndex(tag => tag.id === id)
      if (index !== -1) {
        tags.value[index] = response
      }
      return response
    } catch (e) {
      error.value = e.message || '更新标签失败'
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  async function deleteTag(id) {
    try {
      await tagApi.deleteTag(id)
      const index = tags.value.findIndex(tag => tag.id === id)
      if (index !== -1) {
        tags.value.splice(index, 1)
      }
      return true
    } catch (e) {
      error.value = e.message || '删除标签失败'
      return false
    }
  }
  
  const generateRandomColor = () => {
    const colors = [
      '#42b883', '#41b883', '#f7df1e', '#409eff', '#e6a23c',
      '#f56c6c', '#909399', '#67c23a', '#e91e63', '#673ab7',
      '#00bcd4', '#ff9800', '#795548', '#607d8b'
    ]
    return colors[Math.floor(Math.random() * colors.length)]
  }
  
  return {
    tags,
    isLoading,
    error,
    getTags,
    getTagById,
    fetchTags,
    addTag,
    updateTag,
    deleteTag
  }
})
