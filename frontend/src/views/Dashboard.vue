<script setup>
import { onMounted, computed } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useTicketStore } from '@/stores/tickets'
import { 
  Ticket, 
  AlertTriangle, 
  Clock, 
  CheckCircle,
  ArrowRight,
  Bug,
  Sparkles
} from 'lucide-vue-next'

const authStore = useAuthStore()
const ticketStore = useTicketStore()

onMounted(() => {
  ticketStore.fetchTickets()
})

const stats = computed(() => {
  const tickets = ticketStore.tickets
  return {
    total: tickets.length,
    open: tickets.filter(t => !['CLOSED', 'RESOLVED', 'REJECTED'].includes(t.status)).length,
    overdue: tickets.filter(t => t.overdue).length,
    pendingApproval: tickets.filter(t => t.status === 'PENDING_APPROVAL').length,
    resolved: tickets.filter(t => t.status === 'RESOLVED').length
  }
})

const recentTickets = computed(() => {
  return [...ticketStore.tickets]
    .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
    .slice(0, 5)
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
  return new Date(dateStr).toLocaleDateString('es-PE', {
    day: '2-digit',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<template>
  <div>
    <!-- Header -->
    <div class="mb-8">
      <h1 class="text-2xl font-bold text-white">
        Hola, {{ authStore.user?.name }}
      </h1>
      <p class="text-dark-400 mt-1">
        Bienvenido al Sistema de Gestión de Tickets
      </p>
    </div>

    <!-- Stats Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      <div class="card flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-primary-500/10 flex items-center justify-center">
          <Ticket class="w-6 h-6 text-primary-400" />
        </div>
        <div>
          <p class="text-2xl font-bold text-white">{{ stats.total }}</p>
          <p class="text-sm text-dark-400">Total Tickets</p>
        </div>
      </div>

      <div class="card flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-blue-500/10 flex items-center justify-center">
          <Clock class="w-6 h-6 text-blue-400" />
        </div>
        <div>
          <p class="text-2xl font-bold text-white">{{ stats.open }}</p>
          <p class="text-sm text-dark-400">Abiertos</p>
        </div>
      </div>

      <div class="card flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-red-500/10 flex items-center justify-center">
          <AlertTriangle class="w-6 h-6 text-red-400" />
        </div>
        <div>
          <p class="text-2xl font-bold text-white">{{ stats.overdue }}</p>
          <p class="text-sm text-dark-400">Vencidos</p>
        </div>
      </div>

      <div class="card flex items-center gap-4">
        <div class="w-12 h-12 rounded-xl bg-emerald-500/10 flex items-center justify-center">
          <CheckCircle class="w-6 h-6 text-emerald-400" />
        </div>
        <div>
          <p class="text-2xl font-bold text-white">{{ stats.resolved }}</p>
          <p class="text-sm text-dark-400">Resueltos</p>
        </div>
      </div>
    </div>

    <!-- Pending Approval Alert (for clients) -->
    <div 
      v-if="authStore.isClient && stats.pendingApproval > 0"
      class="card bg-amber-500/10 border-amber-500/20 mb-8"
    >
      <div class="flex items-center gap-4">
        <div class="w-10 h-10 rounded-lg bg-amber-500/20 flex items-center justify-center">
          <AlertTriangle class="w-5 h-5 text-amber-400" />
        </div>
        <div class="flex-1">
          <p class="font-medium text-amber-400">
            Tienes {{ stats.pendingApproval }} ticket(s) pendientes de aprobación
          </p>
          <p class="text-sm text-amber-400/70">
            Revisa y aprueba los presupuestos para continuar
          </p>
        </div>
        <RouterLink 
          to="/tickets?status=PENDING_APPROVAL"
          class="btn-secondary text-amber-400 hover:text-amber-300"
        >
          Ver tickets
        </RouterLink>
      </div>
    </div>

    <!-- Recent Tickets -->
    <div class="card">
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-lg font-semibold text-white">Tickets Recientes</h2>
        <RouterLink 
          to="/tickets"
          class="text-sm text-primary-400 hover:text-primary-300 flex items-center gap-1"
        >
          Ver todos
          <ArrowRight class="w-4 h-4" />
        </RouterLink>
      </div>

      <div v-if="ticketStore.loading" class="py-8 text-center text-dark-400">
        Cargando tickets...
      </div>

      <div v-else-if="recentTickets.length === 0" class="py-8 text-center text-dark-400">
        No hay tickets registrados
      </div>

      <div v-else class="space-y-3">
        <RouterLink
          v-for="ticket in recentTickets"
          :key="ticket.id"
          :to="`/tickets/${ticket.id}`"
          class="block p-4 rounded-lg bg-dark-700/50 hover:bg-dark-700 transition-colors"
        >
          <div class="flex items-start gap-4">
            <div 
              :class="[
                'w-10 h-10 rounded-lg flex items-center justify-center flex-shrink-0',
                ticket.type === 'BUG' ? 'bg-red-500/10' : 'bg-primary-500/10'
              ]"
            >
              <Bug v-if="ticket.type === 'BUG'" class="w-5 h-5 text-red-400" />
              <Sparkles v-else class="w-5 h-5 text-primary-400" />
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center gap-2 mb-1">
                <span class="text-xs text-dark-500">#{{ ticket.id }}</span>
                <span :class="['badge', getStatusBadge(ticket.status).class]">
                  {{ getStatusBadge(ticket.status).label }}
                </span>
                <span v-if="ticket.overdue" class="badge badge-returned">
                  Vencido
                </span>
              </div>
              <h3 class="font-medium text-white truncate">{{ ticket.title }}</h3>
              <p class="text-sm text-dark-400 mt-1">
                {{ ticket.projectName }} • {{ formatDate(ticket.createdAt) }}
              </p>
            </div>
          </div>
        </RouterLink>
      </div>
    </div>
  </div>
</template>
