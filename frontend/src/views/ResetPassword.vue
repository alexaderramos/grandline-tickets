<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import api from '@/services/api'
import { Lock, AlertCircle, Loader2, CheckCircle, XCircle } from 'lucide-vue-next'

const route = useRoute()
const router = useRouter()

const token = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const loading = ref(false)
const validating = ref(true)
const tokenValid = ref(false)
const success = ref(false)
const error = ref('')

onMounted(async () => {
  token.value = route.query.token || ''
  
  if (!token.value) {
    validating.value = false
    return
  }
  
  try {
    const response = await api.get(`/auth/validate-reset-token?token=${token.value}`)
    tokenValid.value = response.data.valid
  } catch (err) {
    tokenValid.value = false
  } finally {
    validating.value = false
  }
})

async function handleSubmit() {
  if (newPassword.value !== confirmPassword.value) {
    error.value = 'Las contraseñas no coinciden'
    return
  }
  
  if (newPassword.value.length < 8) {
    error.value = 'La contraseña debe tener al menos 8 caracteres'
    return
  }
  
  loading.value = true
  error.value = ''
  
  try {
    const response = await api.post('/auth/reset-password', {
      token: token.value,
      newPassword: newPassword.value
    })
    
    if (response.data.success) {
      success.value = true
    } else {
      error.value = response.data.message || 'Error al restablecer la contraseña'
    }
  } catch (err) {
    error.value = err.response?.data?.message || 'Error al restablecer la contraseña'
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
      </div>

      <!-- Validating -->
      <div v-if="validating" class="card text-center py-12">
        <Loader2 class="w-12 h-12 animate-spin text-primary-500 mx-auto mb-4" />
        <p class="text-dark-400">Validando token...</p>
      </div>

      <!-- Invalid Token -->
      <div v-else-if="!tokenValid || !token" class="card text-center">
        <div class="w-16 h-16 bg-red-500/10 rounded-full flex items-center justify-center mx-auto mb-4">
          <XCircle class="w-8 h-8 text-red-400" />
        </div>
        <h2 class="text-xl font-semibold text-white mb-2">Enlace Inválido</h2>
        <p class="text-dark-400 mb-6">
          El enlace para restablecer la contraseña es inválido o ha expirado.
        </p>
        <RouterLink to="/forgot-password" class="btn-primary w-full inline-block text-center">
          Solicitar nuevo enlace
        </RouterLink>
      </div>

      <!-- Success -->
      <div v-else-if="success" class="card text-center">
        <div class="w-16 h-16 bg-emerald-500/10 rounded-full flex items-center justify-center mx-auto mb-4">
          <CheckCircle class="w-8 h-8 text-emerald-400" />
        </div>
        <h2 class="text-xl font-semibold text-white mb-2">Contraseña Actualizada</h2>
        <p class="text-dark-400 mb-6">
          Tu contraseña ha sido actualizada exitosamente. Ya puedes iniciar sesión con tu nueva contraseña.
        </p>
        <RouterLink to="/login" class="btn-primary w-full inline-block text-center">
          Ir a iniciar sesión
        </RouterLink>
      </div>

      <!-- Reset Form -->
      <div v-else class="card">
        <h2 class="text-xl font-semibold text-white mb-2">Nueva Contraseña</h2>
        <p class="text-dark-400 mb-6">
          Ingresa tu nueva contraseña.
        </p>

        <form @submit.prevent="handleSubmit" class="space-y-5">
          <!-- Error -->
          <div v-if="error" class="flex items-center gap-3 p-4 rounded-lg bg-red-500/10 border border-red-500/20">
            <AlertCircle class="w-5 h-5 text-red-400 flex-shrink-0" />
            <p class="text-sm text-red-400">{{ error }}</p>
          </div>

          <!-- New Password -->
          <div>
            <label class="block text-sm font-medium text-dark-300 mb-2">
              Nueva contraseña
            </label>
            <div class="relative">
              <Lock class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-dark-400" />
              <input
                v-model="newPassword"
                type="password"
                required
                minlength="8"
                class="input pl-12"
                placeholder="••••••••"
              />
            </div>
            <p class="text-xs text-dark-500 mt-1">Mínimo 8 caracteres</p>
          </div>

          <!-- Confirm Password -->
          <div>
            <label class="block text-sm font-medium text-dark-300 mb-2">
              Confirmar contraseña
            </label>
            <div class="relative">
              <Lock class="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-dark-400" />
              <input
                v-model="confirmPassword"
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
            :disabled="loading"
            class="btn-primary w-full py-3 flex items-center justify-center gap-2"
          >
            <Loader2 v-if="loading" class="w-5 h-5 animate-spin" />
            <span>{{ loading ? 'Actualizando...' : 'Actualizar contraseña' }}</span>
          </button>
        </form>
      </div>
    </div>
  </div>
</template>
