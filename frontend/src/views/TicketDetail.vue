<script setup>
import { onMounted, ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTicketStore } from '@/stores/tickets'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/users'
import { 
  ArrowLeft, Bug, Sparkles, Clock, User, Calendar,
  CheckCircle, XCircle, AlertTriangle, Loader2
} from 'lucide-vue-next'

const route = useRoute()
const router = useRouter()
const ticketStore = useTicketStore()
const authStore = useAuthStore()
const userStore = useUserStore()

const ticket = computed(() => ticketStore.currentTicket)
const loading = ref(true)

// Modal states
const showAssignModal = ref(false)
const showQuoteModal = ref(false)
const selectedDev = ref(null)
const quoteHours = ref('')
const quoteCost = ref('')

onMounted(async () => {
  await ticketStore.fetchTicketById(route.params.id)
  if (authStore.isAdmin) {
    await userStore.fetchDevelopers()
  }
  loading.value = false
})

function getStatusBadge(status) {
  const statuses = {
    NEW: { label: 'Nuevo', class: 'badge-new' },
    PENDING_INFO: { label: 'Pendiente Info', class: 'badge-pending' },
    PENDING_APPROVAL: { label: 'Por Aprobar', class: 'badge-pending' },
    APPROVED: { label: 'Aprobado', class: 'badge-resolved' },
    REJECTED: { label: 'Rechazado', class: 'badge-returned' },
    IN_PROGRESS: { label: 'En Progreso', class: 'badge-progress' },
    QA: { label: 'En QA', class: 'badge-qa' },
    QA_RETURNED: { label: 'Retornado', class: 'badge-returned' },
    RESOLVED: { label: 'Resuelto', class: 'badge-resolved' },
    CLOSED: { label: 'Cerrado', class: 'badge-closed' }
  }
  return statuses[status] || { label: status, class: 'badge-closed' }
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('es-PE', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

async function handleAssign() {
  if (!selectedDev.value) return
  await ticketStore.assignTicket(ticket.value.id, selectedDev.value)
  showAssignModal.value = false
}

async function handleQuote() {
  if (!quoteHours.value || !quoteCost.value) return
  await ticketStore.addQuote(ticket.value.id, parseFloat(quoteHours.value), parseFloat(quoteCost.value))
  showQuoteModal.value = false
}

async function handleApprove() {
  await ticketStore.approveQuote(ticket.value.id)
}

async function handleReject() {
  const reason = prompt('Motivo del rechazo:')
  if (reason !== null) {
    await ticketStore.rejectQuote(ticket.value.id, reason)
  }
}

async function updateStatus(newStatus, comment = '') {
  await ticketStore.updateStatus(ticket.value.id, newStatus, comment)
}

function handleQaReturn() {
  const feedback = window.prompt('Feedback:')
  if (feedback !== null) {
    updateStatus('QA_RETURNED', feedback || 'Requiere ajustes')
  }
}
</script>

<template>
  <div>
    <!-- Back Button -->
    <button 
      @click="router.back()"
      class="flex items-center gap-2 text-dark-400 hover:text-white mb-6 transition-colors"
    >
      <ArrowLeft class="w-5 h-5" />
      Volver a Tickets
    </button>

    <!-- Loading -->
    <div v-if="loading" class="card py-12 text-center text-dark-400">
      <Loader2 class="w-8 h-8 animate-spin mx-auto mb-2" />
      Cargando ticket...
    </div>

    <!-- Ticket Detail -->
    <div v-else-if="ticket" class="space-y-6">
      <!-- Header Card -->
      <div class="card">
        <div class="flex items-start gap-4">
          <div 
            :class="[
              'w-14 h-14 rounded-xl flex items-center justify-center flex-shrink-0',
              ticket.type === 'BUG' ? 'bg-red-500/10' : 'bg-primary-500/10'
            ]"
          >
            <Bug v-if="ticket.type === 'BUG'" class="w-7 h-7 text-red-400" />
            <Sparkles v-else class="w-7 h-7 text-primary-400" />
          </div>

          <div class="flex-1">
            <div class="flex flex-wrap items-center gap-2 mb-2">
              <span class="text-sm text-dark-500">#{{ ticket.id }}</span>
              <span :class="['badge', ticket.type === 'BUG' ? 'badge-bug' : 'badge-feature']">
                {{ ticket.type === 'BUG' ? 'Bug' : 'Feature' }}
              </span>
              <span :class="['badge', getStatusBadge(ticket.status).class]">
                {{ getStatusBadge(ticket.status).label }}
              </span>
              <span v-if="ticket.overdue" class="badge badge-returned flex items-center gap-1">
                <AlertTriangle class="w-3 h-3" />
                Vencido
              </span>
            </div>
            <h1 class="text-2xl font-bold text-white">{{ ticket.title }}</h1>
          </div>
        </div>

        <!-- Meta Info -->
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mt-6 pt-6 border-t border-dark-700">
          <div>
            <p class="text-sm text-dark-400 mb-1">Proyecto</p>
            <p class="font-medium text-white">{{ ticket.projectName }}</p>
          </div>
          <div>
            <p class="text-sm text-dark-400 mb-1">Reportado por</p>
            <p class="font-medium text-white">{{ ticket.reporterName }}</p>
          </div>
          <div>
            <p class="text-sm text-dark-400 mb-1">Asignado a</p>
            <p class="font-medium text-white">{{ ticket.assigneeName || 'Sin asignar' }}</p>
          </div>
          <div>
            <p class="text-sm text-dark-400 mb-1">Fecha límite</p>
            <p :class="['font-medium', ticket.overdue ? 'text-red-400' : 'text-white']">
              {{ formatDate(ticket.slaDeadline) }}
            </p>
          </div>
        </div>

        <!-- Quote Info (for Features) -->
        <div 
          v-if="ticket.type === 'FEATURE' && (ticket.quotedHours || ticket.quotedCost)"
          class="mt-6 p-4 rounded-lg bg-primary-500/10 border border-primary-500/20"
        >
          <p class="text-sm text-primary-400 mb-2">Cotización:</p>
          <p class="text-lg font-bold text-primary-400">
            {{ ticket.quotedHours }} horas - ${{ ticket.quotedCost }}
          </p>
        </div>
      </div>

      <!-- Description -->
      <div class="card">
        <h2 class="text-lg font-semibold text-white mb-4">Descripción</h2>
        <p class="text-dark-300 whitespace-pre-wrap">
          {{ ticket.description || 'Sin descripción' }}
        </p>
      </div>

      <!-- QA Returned Feedback -->
      <div 
        v-if="ticket.status === 'QA_RETURNED' && ticket.lastStatusComment"
        class="card border-l-4 border-orange-500"
      >
        <div class="flex items-start gap-3">
          <AlertTriangle class="w-5 h-5 text-orange-400 flex-shrink-0 mt-0.5" />
          <div>
            <h2 class="text-lg font-semibold text-orange-400 mb-2">Feedback del Cliente</h2>
            <p class="text-dark-300 whitespace-pre-wrap">{{ ticket.lastStatusComment }}</p>
          </div>
        </div>
      </div>

      <!-- Actions -->
      <div class="card">
        <h2 class="text-lg font-semibold text-white mb-4">Acciones</h2>
        <div class="flex flex-wrap gap-3">
          <!-- Admin Actions -->
          <template v-if="authStore.isAdmin">
            <button 
              v-if="!ticket.assigneeId && ticket.status !== 'CLOSED'"
              @click="showAssignModal = true"
              class="btn-primary"
            >
              Asignar Desarrollador
            </button>
            <button 
              v-if="ticket.type === 'FEATURE' && ticket.status === 'NEW'"
              @click="showQuoteModal = true"
              class="btn-secondary"
            >
              Cotizar Feature
            </button>
          </template>

          <!-- Client Actions -->
          <template v-if="authStore.isClient && ticket.status === 'PENDING_APPROVAL'">
            <button @click="handleApprove" class="btn-success flex items-center gap-2">
              <CheckCircle class="w-5 h-5" />
              Aprobar Presupuesto
            </button>
            <button @click="handleReject" class="btn-danger flex items-center gap-2">
              <XCircle class="w-5 h-5" />
              Rechazar
            </button>
          </template>

          <!-- Dev Actions -->
          <template v-if="authStore.isDev && ticket.assigneeId === authStore.user?.id">
            <button 
              v-if="ticket.status === 'IN_PROGRESS' || ticket.status === 'QA_RETURNED'"
              @click="updateStatus('QA', 'Enviado a revisión')"
              class="btn-primary"
            >
              Enviar a QA
            </button>
          </template>

          <!-- Client QA Actions -->
          <template v-if="authStore.isClient && ticket.status === 'QA'">
            <button 
              @click="updateStatus('RESOLVED', 'Solución aprobada')"
              class="btn-success flex items-center gap-2"
            >
              <CheckCircle class="w-5 h-5" />
              Aprobar Solución
            </button>
            <button 
              @click="handleQaReturn"
              class="btn-danger flex items-center gap-2"
            >
              <XCircle class="w-5 h-5" />
              Rechazar / Retornar
            </button>
          </template>

          <!-- Close Ticket -->
          <button 
            v-if="ticket.status === 'RESOLVED' && (authStore.isAdmin || authStore.isClient)"
            @click="updateStatus('CLOSED', 'Ticket cerrado')"
            class="btn-secondary"
          >
            Cerrar Ticket
          </button>
        </div>
      </div>

      <!-- Timeline -->
      <div class="card">
        <h2 class="text-lg font-semibold text-white mb-4">Información</h2>
        <div class="space-y-3 text-sm">
          <div class="flex items-center gap-3 text-dark-400">
            <Calendar class="w-4 h-4" />
            <span>Creado: {{ formatDate(ticket.createdAt) }}</span>
          </div>
          <div class="flex items-center gap-3 text-dark-400">
            <Clock class="w-4 h-4" />
            <span>Actualizado: {{ formatDate(ticket.updatedAt) }}</span>
          </div>
          <div v-if="ticket.resolvedAt" class="flex items-center gap-3 text-emerald-400">
            <CheckCircle class="w-4 h-4" />
            <span>Resuelto: {{ formatDate(ticket.resolvedAt) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Assign Modal -->
    <div v-if="showAssignModal" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50">
      <div class="card max-w-md w-full">
        <h3 class="text-lg font-semibold text-white mb-4">Asignar Desarrollador</h3>
        <select v-model="selectedDev" class="input mb-4">
          <option :value="null" disabled>Selecciona un desarrollador</option>
          <option v-for="dev in userStore.developers" :key="dev.id" :value="dev.id">
            {{ dev.name }}
          </option>
        </select>
        <div class="flex gap-3">
          <button @click="showAssignModal = false" class="btn-secondary flex-1">Cancelar</button>
          <button @click="handleAssign" :disabled="!selectedDev" class="btn-primary flex-1">Asignar</button>
        </div>
      </div>
    </div>

    <!-- Quote Modal -->
    <div v-if="showQuoteModal" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50">
      <div class="card max-w-md w-full">
        <h3 class="text-lg font-semibold text-white mb-4">Cotizar Feature</h3>
        <div class="space-y-4 mb-4">
          <div>
            <label class="block text-sm text-dark-300 mb-2">Horas estimadas</label>
            <input v-model="quoteHours" type="number" min="0" class="input" placeholder="8" />
          </div>
          <div>
            <label class="block text-sm text-dark-300 mb-2">Costo ($)</label>
            <input v-model="quoteCost" type="number" min="0" class="input" placeholder="500" />
          </div>
        </div>
        <div class="flex gap-3">
          <button @click="showQuoteModal = false" class="btn-secondary flex-1">Cancelar</button>
          <button @click="handleQuote" :disabled="!quoteHours || !quoteCost" class="btn-primary flex-1">Enviar Cotización</button>
        </div>
      </div>
    </div>
  </div>
</template>
