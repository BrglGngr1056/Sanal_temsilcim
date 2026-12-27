import axios from 'axios'

const http = axios.create({ baseURL: '/api', timeout: 25000 })
export const academic = '/academic/'
export const v1 = '/v1/'
export function endSession(message = '') {
  sessionStorage.removeItem('token')
  window.dispatchEvent(new CustomEvent('signed-out', { detail: message }))
}
export function bearer() {
  return 'Bearer ' + sessionStorage.getItem('token')
}
http.interceptors.request.use((config) => {
  if (sessionStorage.getItem('token')) config.headers.Authorization = bearer()
  return config
})

export async function request(url, method = 'get', data, responseType = 'json') {
  try {
    const response = await http({ url, method, data, responseType })
    const body = response.data
    return typeof body?.success === 'boolean' ? body.data : body
  } catch (error) {
    const status = error.response?.status
    if (status === 401 && !url.startsWith('/auth/login'))
      endSession('Oturumunuz sona erdi. Tekrar giriş yapın.')
    let reason = error.response?.data
    if (reason instanceof Blob)
      reason = await reason
        .text()
        .then(JSON.parse)
        .catch(() => null)
    const fallback = {
      400: 'Girdiğiniz bilgileri kontrol edin.',
      401: 'E-posta veya parola hatalı ya da hesap pasif.',
      403: 'Bu işlem için yetkiniz yok.',
      404: 'Kayıt bulunamadı.',
      409: 'Kayıtlar arasında çakışma var.',
      413: 'Dosya boyutu sınırı aşıldı.',
    }
    const message = reason?.message || reason?.error?.message || reason?.error || reason?.detail
    if (!status || status === 502 || status === 503 || (!reason && status === 500))
      throw Error('Sunucuya ulaşılamadı. Backend bağlantısını kontrol edin.')
    throw Error(
      typeof message === 'string' && message !== 'Forbidden' && message !== 'Unauthorized'
        ? message
        : fallback[status] || 'İşlem tamamlanamadı. Tekrar deneyin.',
    )
  }
}

export async function download(doc) {
  const blob = await request('/documents/' + doc.id + '/download', 'get', null, 'blob')
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = doc.originalFileName || doc.baslik
  link.click()
  setTimeout(() => URL.revokeObjectURL(link.href), 10000)
}
export function upload(fields) {
  const { file, ...metadata } = fields
  const form = new FormData()
  form.append('metadata', new Blob([JSON.stringify(metadata)], { type: 'application/json' }))
  form.append('file', file)
  return request('/documents', 'post', form)
}
