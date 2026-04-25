import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import { useDark, useToggle } from '@vueuse/core'

export const useThemeStore = defineStore('theme', () => {
  const isDark = ref(useDark())
  const toggleDark = useToggle(isDark)

  const themeName = ref('system')

  const setTheme = (theme) => {
    themeName.value = theme
    switch (theme) {
      case 'light':
        isDark.value = false
        document.documentElement.classList.remove('dark')
        localStorage.setItem('theme', 'light')
        break
      case 'dark':
        isDark.value = true
        document.documentElement.classList.add('dark')
        localStorage.setItem('theme', 'dark')
        break
      case 'system':
        const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
        isDark.value = prefersDark
        if (prefersDark) {
          document.documentElement.classList.add('dark')
        } else {
          document.documentElement.classList.remove('dark')
        }
        localStorage.removeItem('theme')
        break
    }
  }

  const initTheme = () => {
    const savedTheme = localStorage.getItem('theme')
    if (savedTheme) {
      setTheme(savedTheme)
    } else {
      setTheme('system')
    }
  }

  watch(isDark, (newValue) => {
    if (newValue) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  })

  return {
    isDark,
    themeName,
    toggleDark,
    setTheme,
    initTheme
  }
})
