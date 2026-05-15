import axios from 'axios'

const api = axios.create({ baseURL: '/api' })

export function getCollectors() {
  return api.get('/collectors')
}

export function updateCollector(name, data) {
  return api.put(`/collectors/${name}`, data)
}

export function triggerCollector(name) {
  return api.post(`/collectors/${name}/trigger`)
}

export function triggerAll() {
  return api.post('/trigger-all')
}

export function getLogs() {
  return api.get('/logs')
}

export function getToken() {
  return api.get('/config/token')
}

export function updateToken(token) {
  return api.put('/config/token', { token })
}
