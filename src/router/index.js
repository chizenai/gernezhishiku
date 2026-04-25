import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import BlogList from '../views/BlogList.vue'
import BlogDetail from '../views/BlogDetail.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: {
      transition: 'fade'
    }
  },
  {
    path: '/tag/:tagId',
    name: 'TagNotes',
    component: Home,
    props: true,
    meta: {
      transition: 'fade'
    }
  },
  {
    path: '/search/:query',
    name: 'Search',
    component: Home,
    props: true,
    meta: {
      transition: 'fade'
    }
  },
  {
    path: '/blog',
    name: 'BlogList',
    component: BlogList,
    meta: {
      transition: 'fade'
    }
  },
  {
    path: '/blog/:id',
    name: 'BlogDetail',
    component: BlogDetail,
    props: true,
    meta: {
      transition: 'fade'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

export default router
