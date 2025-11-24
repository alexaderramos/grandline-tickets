<script setup>
import { onMounted } from 'vue'
import { useProjectStore } from '@/stores/projects'
import { Folders, Ticket, User } from 'lucide-vue-next'

const projectStore = useProjectStore()

onMounted(() => {
  projectStore.fetchProjects()
})

function formatDate(dateStr) {
  return new Date(dateStr).toLocaleDateString('es-PE', {
    day: '2-digit',
    month: 'short',
    year: 'numeric'
  })
}
</script>

<template>
  <div>
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-white">Proyectos</h1>
      <p class="text-dark-400 mt-1">{{ projectStore.projects.length }} proyecto(s) activo(s)</p>
    </div>

    <div v-if="projectStore.loading" class="card py-12 text-center text-dark-400">
      Cargando proyectos...
    </div>

    <div v-else-if="projectStore.projects.length === 0" class="card py-12 text-center">
      <Folders class="w-12 h-12 text-dark-500 mx-auto mb-4" />
      <p class="text-dark-400">No hay proyectos disponibles</p>
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
      <div 
        v-for="project in projectStore.projects" 
        :key="project.id"
        class="card hover:border-dark-600 transition-colors"
      >
        <div class="flex items-start gap-4">
          <div class="w-12 h-12 rounded-xl bg-primary-500/10 flex items-center justify-center flex-shrink-0">
            <Folders class="w-6 h-6 text-primary-400" />
          </div>
          <div class="flex-1 min-w-0">
            <span class="text-xs text-dark-500">{{ project.clientCode }}</span>
            <h3 class="text-lg font-semibold text-white">{{ project.name }}</h3>
          </div>
        </div>

        <p v-if="project.description" class="text-sm text-dark-400 mt-4 line-clamp-2">
          {{ project.description }}
        </p>

        <div class="flex items-center gap-6 mt-4 pt-4 border-t border-dark-700">
          <div class="flex items-center gap-2 text-sm text-dark-400">
            <Ticket class="w-4 h-4" />
            <span>{{ project.ticketCount }} tickets</span>
          </div>
          <div class="flex items-center gap-2 text-sm text-primary-400">
            <span>{{ project.openTicketCount }} abiertos</span>
          </div>
        </div>

        <div v-if="project.clientOwnerName" class="flex items-center gap-2 mt-3 text-sm text-dark-400">
          <User class="w-4 h-4" />
          <span>{{ project.clientOwnerName }}</span>
        </div>
      </div>
    </div>
  </div>
</template>
