import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { blogApi } from '../api/blog'

export const useBlogStore = defineStore('blog', () => {
  const blogs = ref([])
  const currentBlog = ref(null)
  const categories = ref([])
  const popularBlogs = ref([])
  const isLoading = ref(false)
  const error = ref(null)
  const pagination = ref({
    page: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0
  })
  
  const getBlogs = computed(() => blogs.value)
  const getCategories = computed(() => categories.value)
  const getPopularBlogs = computed(() => popularBlogs.value)
  const getCurrentBlog = computed(() => currentBlog.value)
  
  async function fetchBlogs(params = {}) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await blogApi.getAllBlogs({
        page: pagination.value.page,
        size: pagination.value.size,
        ...params
      })
      blogs.value = response.content || []
      pagination.value = {
        page: response.number || 0,
        size: response.size || 10,
        totalElements: response.totalElements || 0,
        totalPages: response.totalPages || 0
      }
    } catch (e) {
      error.value = e.message || '获取博客列表失败'
      console.error('Failed to fetch blogs:', e)
    } finally {
      isLoading.value = false
    }
  }
  
  async function fetchBlogById(id) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await blogApi.getBlogById(id)
      currentBlog.value = response
      return response
    } catch (e) {
      error.value = e.message || '获取博客详情失败'
      console.error('Failed to fetch blog:', e)
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  async function fetchCategories() {
    try {
      const response = await blogApi.getCategories()
      categories.value = response || []
    } catch (e) {
      console.error('Failed to fetch categories:', e)
    }
  }
  
  async function fetchPopularBlogs(limit = 5) {
    try {
      const response = await blogApi.getPopularBlogs(limit)
      popularBlogs.value = response || []
    } catch (e) {
      console.error('Failed to fetch popular blogs:', e)
    }
  }
  
  async function likeBlog(id) {
    try {
      await blogApi.likeBlog(id)
      if (currentBlog.value && currentBlog.value.id === id) {
        currentBlog.value.likeCount++
      }
      const blog = blogs.value.find(b => b.id === id)
      if (blog) {
        blog.likeCount++
      }
    } catch (e) {
      console.error('Failed to like blog:', e)
    }
  }
  
  async function createBlog(data) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await blogApi.createBlog(data)
      blogs.value.unshift(response)
      return response
    } catch (e) {
      error.value = e.message || '创建博客失败'
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  async function updateBlog(id, data) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await blogApi.updateBlog(id, data)
      const index = blogs.value.findIndex(b => b.id === id)
      if (index !== -1) {
        blogs.value[index] = response
      }
      if (currentBlog.value && currentBlog.value.id === id) {
        currentBlog.value = response
      }
      return response
    } catch (e) {
      error.value = e.message || '更新博客失败'
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  async function deleteBlog(id) {
    try {
      await blogApi.deleteBlog(id)
      blogs.value = blogs.value.filter(b => b.id !== id)
      if (currentBlog.value && currentBlog.value.id === id) {
        currentBlog.value = null
      }
      return true
    } catch (e) {
      error.value = e.message || '删除博客失败'
      return false
    }
  }
  
  function setPage(page) {
    pagination.value.page = page
  }
  
  function clearCurrentBlog() {
    currentBlog.value = null
  }
  
  return {
    blogs,
    currentBlog,
    categories,
    popularBlogs,
    isLoading,
    error,
    pagination,
    getBlogs,
    getCategories,
    getPopularBlogs,
    getCurrentBlog,
    fetchBlogs,
    fetchBlogById,
    fetchCategories,
    fetchPopularBlogs,
    likeBlog,
    createBlog,
    updateBlog,
    deleteBlog,
    setPage,
    clearCurrentBlog
  }
})
