<script setup>
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { 
  LayoutDashboard, 
  Ticket, 
  FolderKanban, 
  Folders,
  LogOut,
  User,
  Plus,
  Menu,
  X
} from 'lucide-vue-next'
import { ref } from 'vue'

const router = useRouter()
const authStore = useAuthStore()
const sidebarOpen = ref(false)

const navigation = [
  { name: 'Dashboard', to: '/', icon: LayoutDashboard, roles: ['ADMIN', 'DEV', 'CLIENT'] },
  { name: 'Tickets', to: '/tickets', icon: Ticket, roles: ['ADMIN', 'DEV', 'CLIENT'] },
  { name: 'Kanban', to: '/kanban', icon: FolderKanban, roles: ['ADMIN', 'DEV'] },
  { name: 'Proyectos', to: '/projects', icon: Folders, roles: ['ADMIN', 'DEV', 'CLIENT'] },
]

const filteredNav = navigation.filter(item => 
  item.roles.includes(authStore.user?.role)
)

function logout() {
  authStore.logout()
  router.push('/login')
}

function getRoleBadge(role) {
  const roles = {
    ADMIN: { label: 'PM', class: 'bg-primary-500/20 text-primary-400' },
    DEV: { label: 'Developer', class: 'bg-purple-500/20 text-purple-400' },
    CLIENT: { label: 'Cliente', class: 'bg-emerald-500/20 text-emerald-400' }
  }
  return roles[role] || { label: role, class: 'bg-dark-500/20 text-dark-400' }
}
</script>

<template>
  <div class="min-h-screen bg-dark-900 flex">
    <!-- Mobile sidebar toggle -->
    <button 
      @click="sidebarOpen = !sidebarOpen"
      class="lg:hidden fixed top-4 left-4 z-50 p-2 rounded-lg bg-dark-800 text-dark-200 hover:bg-dark-700"
    >
      <Menu v-if="!sidebarOpen" class="w-6 h-6" />
      <X v-else class="w-6 h-6" />
    </button>

    <!-- Sidebar -->
    <aside 
      :class="[
        'fixed lg:static inset-y-0 left-0 z-40 w-64 bg-dark-800 border-r border-dark-700 transform transition-transform duration-200 ease-in-out',
        sidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
      ]"
    >
      <div class="flex flex-col h-full">
        <!-- Logo -->
        <div class="p-6 border-b border-dark-700">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-primary-500 rounded-lg flex items-center justify-center">
              <span class="text-xl font-bold text-white">GL</span>
            </div>
            <div>
              <h1 class="text-lg font-bold text-white">Grand Line</h1>
              <p class="text-xs text-dark-400">Sistema de Tickets</p>
            </div>
          </div>
        </div>

        <!-- Navigation -->
        <nav class="flex-1 p-4 space-y-1">
          <RouterLink
            v-for="item in filteredNav"
            :key="item.name"
            :to="item.to"
            class="flex items-center gap-3 px-4 py-3 rounded-lg text-dark-300 hover:bg-dark-700 hover:text-white transition-colors"
            active-class="!bg-primary-500/10 !text-primary-400"
            @click="sidebarOpen = false"
          >
            <component :is="item.icon" class="w-5 h-5" />
            {{ item.name }}
          </RouterLink>

          <!-- New Ticket button for clients -->
          <RouterLink
            v-if="authStore.isClient"
            to="/tickets/new"
            class="flex items-center gap-3 px-4 py-3 rounded-lg bg-primary-500 text-white hover:bg-primary-600 transition-colors mt-4"
            @click="sidebarOpen = false"
          >
            <Plus class="w-5 h-5" />
            Nuevo Ticket
          </RouterLink>
        </nav>

        <!-- User info -->
        <div class="p-4 border-t border-dark-700">
          <div class="flex items-center gap-3 mb-4">
            <div class="w-10 h-10 bg-dark-600 rounded-full flex items-center justify-center">
              <User class="w-5 h-5 text-dark-300" />
            </div>
            <div class="flex-1 min-w-0">
              <p class="text-sm font-medium text-white truncate">
                {{ authStore.user?.name }}
              </p>
              <span 
                :class="['badge text-xs', getRoleBadge(authStore.user?.role).class]"
              >
                {{ getRoleBadge(authStore.user?.role).label }}
              </span>
            </div>
          </div>
          <button
            @click="logout"
            class="flex items-center gap-2 w-full px-4 py-2 rounded-lg text-dark-400 hover:bg-dark-700 hover:text-white transition-colors"
          >
            <LogOut class="w-4 h-4" />
            Cerrar sesión
          </button>
        </div>
      </div>
    </aside>

    <!-- Overlay for mobile -->
    <div 
      v-if="sidebarOpen"
      @click="sidebarOpen = false"
      class="fixed inset-0 bg-black/50 z-30 lg:hidden"
    />

    <!-- Main content -->
    <main class="flex-1 min-h-screen overflow-auto">
      <div class="p-6 lg:p-8">
        <RouterView />
      </div>
    </main>
  </div>
</template>
