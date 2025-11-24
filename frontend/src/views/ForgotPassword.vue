<script setup>
import { ref } from 'vue'
import { RouterLink } from 'vue-router'
import api from '@/services/api'
import { Mail, ArrowLeft, Loader2, CheckCircle } from 'lucide-vue-next'

const email = ref('')
const loading = ref(false)
const sent = ref(false)
const error = ref('')

async function handleSubmit() {
  loading.value = true
  error.value = ''
  
  try {
    await api.post('/auth/forgot-password', { email: email.value })
    sent.value = true
  } catch (err) {
    error.value = 'Error al enviar el correo. Intenta nuevamente.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen bg-dark-900 flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <!-- Logo -->
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 bg-primary-500 rounded-2xl mb-4">
          <span class="text-2xl font-bold text-white">GL</span>
        </div>
        <h1 class="text-3xl font-bold text-white">Grand Line</h1>
        <p class="text-dark-400 mt-2">Sistema de Gestión de Tickets</p>
      </div>

      <!-- Success State -->
      <div v-if="sent" class="card text-center">
        <div class="w-16 h-16 bg-emerald-500/10 rounded-full flex items-center justify-center mx-auto mb-4">
          <CheckCircle class="w-8 h-8 text-emerald-400" />
        </div>
        <h2 class="text-xl font-semibold text-white mb-2">Correo Enviado</h2>
        <p class="text-dark-400 mb-6">
          Si el correo <strong class="text-white">{{ email }}</strong> está registrado, 
          recibirás instrucciones para restablecer tu contraseña.
        </p>
        <p class="text-sm text-dark-500 mb-6">
          Revisa tu bandeja de entrada y la carpeta de spam.
        </p>
        <RouterLink to="/login" class="btn-primary w-full inline-block text-center">
          Volver al inicio de sesión
        </RouterLink>
      </div>

      <!-- Form State -->
      <div v-else class="card">
        <RouterLink 
          to="/login" 
          class="flex items-center gap-2 text-dark-400 hover:text-white mb-6 transition-colors"
        >
          <ArrowLeft class="w-4 h-4" />
          Volver
        </RouterLink>

        <h2 class="text-xl font-semibold text-white mb-2">¿Olvidaste tu contraseña?</h2>
        <p class="text-dark-400 mb-6">
          Ingresa tu correo electrónico y te enviaremos instrucciones para restablecer tu contraseña.
        </p>

        <form @submit.prevent="handleSubmit" class="space-y-5">
          <!-- Error -->
          <div v-if="error" class="p-4 rounded-lg bg-red-500/10 border border-red-500/20">
            <p class="text-sm text-red-400">{{ error }}</p>
          </div>

          <!-- Email -->
          <div>
            <label class="block text-sm font-medium text-dark-300 mb-2">
              Correo electrónico
            </label>
            <div class="relative">
              <Mail class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-dark-400" />
              <input
                v-model="email"
                type="email"
                required
                class="input pl-12"
                placeholder="correo@empresa.com"
              />
            </div>
          </div>

          <!-- Submit -->
          <button
            type="submit"
            :disabled="loading"
            class="btn-primary w-full py-3 flex items-center justify-center gap-2"
          >
            <Loader2 v-if="loading" class="w-5 h-5 animate-spin" />
            <span>{{ loading ? 'Enviando...' : 'Enviar instrucciones' }}</span>
          </button>
        </form>
      </div>
    </div>
  </div>
</template>
