import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useTagsStore = defineStore('tags', () => {
  const tags = ref([
    { id: 1, name: 'Vue', color: '#42b883', createdAt: Date.now() - 86400000 },
    { id: 2, name: '前端框架', color: '#41b883', createdAt: Date.now() - 172800000 },
    { id: 3, name: 'JavaScript', color: '#f7df1e', createdAt: Date.now() - 259200000 },
    { id: 4, name: 'UI组件库', color: '#409eff', createdAt: Date.now() - 345600000 },
    { id: 5, name: '异步编程', color: '#e6a23c', createdAt: Date.now() - 432000000 }
  ])

  const nextId = ref(6)

  const getTags = computed(() => {
    return [...tags.value].sort((a, b) => a.createdAt - b.createdAt)
  })

  const getTagById = (id) => {
    return tags.value.find(tag => tag.id === id)
  }

  const addTag = (tag) => {
    const newTag = {
      id: nextId.value++,
      name: tag.name || '未命名标签',
      color: tag.color || generateRandomColor(),
      createdAt: Date.now()
    }
    tags.value.push(newTag)
    return newTag
  }

  const updateTag = (id, updates) => {
    const index = tags.value.findIndex(tag => tag.id === id)
    if (index !== -1) {
      tags.value[index] = {
        ...tags.value[index],
        ...updates
      }
    }
  }

  const deleteTag = (id) => {
    const index = tags.value.findIndex(tag => tag.id === id)
    if (index !== -1) {
      tags.value.splice(index, 1)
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
    getTags,
    getTagById,
    addTag,
    updateTag,
    deleteTag
  }
})
