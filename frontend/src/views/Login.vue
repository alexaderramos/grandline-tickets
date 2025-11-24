<script setup>
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { Mail, Lock, AlertCircle, Loader2 } from 'lucide-vue-next'

const router = useRouter()
const authStore = useAuthStore()

const email = ref('')
const password = ref('')
const showError = ref(false)

async function handleLogin() {
  showError.value = false
  const success = await authStore.login(email.value, password.value)
  if (success) {
    router.push('/')
  } else {
    showError.value = true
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

      <!-- Login Card -->
      <div class="card">
        <h2 class="text-xl font-semibold text-white mb-6">Iniciar Sesión</h2>

        <!-- Error Alert -->
        <div 
          v-if="showError" 
          class="flex items-center gap-3 p-4 mb-6 rounded-lg bg-red-500/10 border border-red-500/20"
        >
          <AlertCircle class="w-5 h-5 text-red-400 flex-shrink-0" />
          <p class="text-sm text-red-400">{{ authStore.error || 'Credenciales inválidas' }}</p>
        </div>

        <form @submit.prevent="handleLogin" class="space-y-5">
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

          <!-- Password -->
          <div>
            <div class="flex items-center justify-between mb-2">
              <label class="text-sm font-medium text-dark-300">
                Contraseña
              </label>
              <RouterLink 
                to="/forgot-password" 
                class="text-sm text-primary-400 hover:text-primary-300 transition-colors"
              >
                ¿Olvidaste tu contraseña?
              </RouterLink>
            </div>
            <div class="relative">
              <Lock class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-dark-400" />
              <input
                v-model="password"
                type="password"
                required
                class="input pl-12"
                placeholder="••••••••"
              />
            </div>
          </div>

          <!-- Submit -->
          <button
            type="submit"
            :disabled="authStore.loading"
            class="btn-primary w-full py-3 flex items-center justify-center gap-2"
          >
            <Loader2 v-if="authStore.loading" class="w-5 h-5 animate-spin" />
            <span>{{ authStore.loading ? 'Ingresando...' : 'Ingresar' }}</span>
          </button>
        </form>

        <!-- Demo accounts -->
        <div class="mt-6 pt-6 border-t border-dark-700">
          <p class="text-sm text-dark-400 mb-3">Cuentas de prueba:</p>
          <div class="space-y-2 text-xs text-dark-500">
            <p><span class="text-primary-400">Admin:</span> admin@grandline.pe</p>
            <p><span class="text-purple-400">Dev:</span> dev1@grandline.pe</p>
            <p><span class="text-emerald-400">Cliente:</span> cliente1@empresa.com</p>
            <p class="text-dark-600">Password: password123</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
