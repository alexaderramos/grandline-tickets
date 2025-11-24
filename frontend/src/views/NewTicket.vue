<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTicketStore } from '@/stores/tickets'
import { useProjectStore } from '@/stores/projects'
import { Bug, Sparkles, AlertCircle, ArrowLeft, Loader2 } from 'lucide-vue-next'

const router = useRouter()
const ticketStore = useTicketStore()
const projectStore = useProjectStore()

const form = ref({
  title: '',
  description: '',
  type: 'BUG',
  priority: 'NORMAL',
  projectId: null
})

const submitting = ref(false)
const error = ref('')

onMounted(() => {
  projectStore.fetchProjects()
})

async function handleSubmit() {
  if (!form.value.projectId) {
    error.value = 'Selecciona un proyecto'
    return
  }

  submitting.value = true
  error.value = ''

  const result = await ticketStore.createTicket(form.value)
  
  if (result) {
    router.push(`/tickets/${result.id}`)
  } else {
    error.value = ticketStore.error || 'Error al crear el ticket'
    submitting.value = false
  }
}
</script>

<template>
  <div class="max-w-2xl mx-auto">
    <!-- Back Button -->
    <button 
      @click="router.back()"
      class="flex items-center gap-2 text-dark-400 hover:text-white mb-6 transition-colors"
    >
      <ArrowLeft class="w-5 h-5" />
      Volver
    </button>

    <div class="card">
      <h1 class="text-2xl font-bold text-white mb-6">Crear Nuevo Ticket</h1>

      <!-- Error Alert -->
      <div 
        v-if="error" 
        class="flex items-center gap-3 p-4 mb-6 rounded-lg bg-red-500/10 border border-red-500/20"
      >
        <AlertCircle class="w-5 h-5 text-red-400 flex-shrink-0" />
        <p class="text-sm text-red-400">{{ error }}</p>
      </div>

      <form @submit.prevent="handleSubmit" class="space-y-6">
        <!-- Project -->
        <div>
          <label class="block text-sm font-medium text-dark-300 mb-2">
            Proyecto *
          </label>
          <select v-model="form.projectId" class="input" required>
            <option :value="null" disabled>Selecciona un proyecto</option>
            <option 
              v-for="project in projectStore.projects" 
              :key="project.id" 
              :value="project.id"
            >
              {{ project.name }}
            </option>
          </select>
        </div>

        <!-- Type -->
        <div>
          <label class="block text-sm font-medium text-dark-300 mb-3">
            Tipo de Ticket *
          </label>
          <div class="grid grid-cols-2 gap-4">
            <button
              type="button"
              @click="form.type = 'BUG'"
              :class="[
                'p-4 rounded-xl border-2 transition-all text-left',
                form.type === 'BUG' 
                  ? 'border-red-500 bg-red-500/10' 
                  : 'border-dark-600 hover:border-dark-500'
              ]"
            >
              <Bug :class="['w-8 h-8 mb-2', form.type === 'BUG' ? 'text-red-400' : 'text-dark-400']" />
              <p :class="['font-medium', form.type === 'BUG' ? 'text-red-400' : 'text-white']">
                Bug / Error
              </p>
              <p class="text-xs text-dark-400 mt-1">
                Problema en funcionamiento existente
              </p>
            </button>

            <button
              type="button"
              @click="form.type = 'FEATURE'"
              :class="[
                'p-4 rounded-xl border-2 transition-all text-left',
                form.type === 'FEATURE' 
                  ? 'border-primary-500 bg-primary-500/10' 
                  : 'border-dark-600 hover:border-dark-500'
              ]"
            >
              <Sparkles :class="['w-8 h-8 mb-2', form.type === 'FEATURE' ? 'text-primary-400' : 'text-dark-400']" />
              <p :class="['font-medium', form.type === 'FEATURE' ? 'text-primary-400' : 'text-white']">
                Feature / Mejora
              </p>
              <p class="text-xs text-dark-400 mt-1">
                Nueva funcionalidad (requiere aprobación)
              </p>
            </button>
          </div>
        </div>

        <!-- Priority -->
        <div>
          <label class="block text-sm font-medium text-dark-300 mb-2">
            Prioridad *
          </label>
          <select v-model="form.priority" class="input" required>
            <option value="CRITICAL">Crítico - Bloquea operación</option>
            <option value="HIGH">Alto - Afecta funcionalidad importante</option>
            <option value="NORMAL">Normal - Puede esperar</option>
            <option value="LOW">Bajo - Mejora menor</option>
          </select>
        </div>

        <!-- Title -->
        <div>
          <label class="block text-sm font-medium text-dark-300 mb-2">
            Título *
          </label>
          <input
            v-model="form.title"
            type="text"
            class="input"
            placeholder="Describe brevemente el problema o requerimiento"
            required
            maxlength="200"
          />
        </div>

        <!-- Description -->
        <div>
          <label class="block text-sm font-medium text-dark-300 mb-2">
            Descripción
          </label>
          <textarea
            v-model="form.description"
            rows="5"
            class="input resize-none"
            placeholder="Proporciona detalles adicionales, pasos para reproducir el error, etc."
          />
        </div>

        <!-- Feature Warning -->
        <div 
          v-if="form.type === 'FEATURE'"
          class="p-4 rounded-lg bg-amber-500/10 border border-amber-500/20"
        >
          <p class="text-sm text-amber-400">
            <strong>Nota:</strong> Las solicitudes de nuevas funcionalidades requieren 
            aprobación de presupuesto antes de ser implementadas.
          </p>
        </div>

        <!-- Submit -->
        <div class="flex gap-4">
          <button type="button" @click="router.back()" class="btn-secondary flex-1">
            Cancelar
          </button>
          <button 
            type="submit" 
            :disabled="submitting"
            class="btn-primary flex-1 flex items-center justify-center gap-2"
          >
            <Loader2 v-if="submitting" class="w-5 h-5 animate-spin" />
            {{ submitting ? 'Creando...' : 'Crear Ticket' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>
