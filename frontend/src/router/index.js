import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Books from '../views/Books.vue'
import Users from '../views/Users.vue'
import Borrows from '../views/Borrows.vue'
import Reservations from '../views/Reservations.vue'
import Notifications from '../views/Notifications.vue'

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/books', name: 'Books', component: Books },
  { path: '/users', name: 'Users', component: Users },
  { path: '/borrows', name: 'Borrows', component: Borrows },
  { path: '/reservations', name: 'Reservations', component: Reservations },
  { path: '/notifications', name: 'Notifications', component: Notifications }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
