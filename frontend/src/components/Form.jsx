import React, { useState } from 'react'
import { usePortal } from '../context/Portal'
import { Dialog, ErrorBox, format } from './Common'
import { request } from '../services/api'
import { useData } from '../hooks/useData'

export function field(name, label, type = 'text', value = '', required = true) {
  return { name, label, type, value, required }
}
export function choice(name, label, options, value = '', required = true) {
  return { ...field(name, label, 'select', value, required), options }
}
export function reference(name, label, url, key, describe, value, required = true) {
  return { ...choice(name, label, [], value, required), url, key, describe, numeric: true }
}
function Input({ spec }) {
  const { name, label, type, required, value, options, url, describe } = spec
  const result = useData(url)
  const props = { name, required, defaultValue: value ?? '', className: 'form-control' }
  if (type === 'checkbox')
    return (
      <label className="form-check col-12 ms-2">
        <input className="form-check-input" name={name} type="checkbox" defaultChecked={value} />
        {label}
      </label>
    )
  return (
    <label className={['textarea', 'file', 'lines'].includes(type) ? 'col-12' : 'col-sm-6'}>
      <span className="form-label">
        {label}
        {required && ' *'}
      </span>
      {type === 'select' ? (
        <select {...props} className="form-select">
          <option value="">{url && !result.data ? 'Yükleniyor…' : 'Seçin'}</option>
          {url
            ? result.data?.map((row) => (
                <option key={row[spec.key]} value={row[spec.key]}>
                  {describe(row)}
                </option>
              ))
            : options.map((option) => (
                <option key={option} value={option}>
                  {describe ? describe(option) : format(option)}
                </option>
              ))}
        </select>
      ) : type === 'textarea' || type === 'lines' ? (
        <textarea {...props} rows="4" />
      ) : (
        <input
          {...props}
          type={type}
          minLength={type === 'password' && name !== 'eski' ? 10 : undefined}
          min={spec.min}
          max={spec.max}
          step={spec.step}
        />
      )}
      {result.error && <small className="text-danger">{result.error}</small>}
    </label>
  )
}
export function Fields({ fields }) {
  return (
    <div className="row g-3">
      {fields.map((spec) => (
        <Input key={spec.name} spec={spec} />
      ))}
    </div>
  )
}
export function readValues(fields, form) {
  const data = new FormData(form)
  const values = {}
  for (const f of fields) {
    let v = data.get(f.name)
    if (f.type === 'checkbox') v = data.has(f.name)
    else if (v === '') v = null
    else if (f.type === 'number' || f.numeric) v = Number(v)
    else if (f.type === 'datetime-local') v = new Date(v).toISOString()
    else if (f.type === 'lines')
      v = v
        .split('\n')
        .map((line) => line.trim())
        .filter(Boolean)
    else if (typeof v === 'string' && f.type !== 'password') v = v.trim()
    values[f.name] = v
  }
  return values
}
export function EditDialog({ spec, close }) {
  const { refresh, notify } = usePortal()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const fields = spec.fields || []
  async function submit(e) {
    e.preventDefault()
    if (busy) return
    setBusy(true)
    try {
      const values = readValues(fields, e.currentTarget)
      if (fields.some((f) => f.required && ['text', 'textarea'].includes(f.type) && !values[f.name])) {
        throw Error('Zorunlu alanları boş bırakmayın.')
      }
      const start = fields.find((f) => f.type === 'datetime-local' || f.type === 'time')
      if (start && values[start.name] && values.bitis && values[start.name] >= values.bitis) {
        throw Error('Bitiş zamanı başlangıçtan sonra olmalıdır.')
      }
      const result = await spec.submit(values)
      close()
      refresh()
      if (!spec.content || spec.fields?.length) notify(spec.done || 'İşlem başarıyla tamamlandı.')
      spec.after?.(result)
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }
  const dismiss = () => {
    if (!busy) close()
  }
  return (
    <Dialog title={spec.title} close={dismiss}>
      <form onSubmit={submit}>
        {spec.content}
        <Fields fields={fields} />
        <ErrorBox error={error} />
        <div className="d-flex justify-content-end gap-2 mt-4">
          <button type="button" className="btn btn-light" disabled={busy} onClick={dismiss}>
            Vazgeç
          </button>
          <button className={spec.remove ? 'btn btn-danger' : 'btn btn-primary'} disabled={busy}>
            {busy ? 'İşleniyor…' : spec.button || 'Kaydet'}
          </button>
        </div>
      </form>
    </Dialog>
  )
}
export function editAction(open) {
  return function edit(title, url, fields = [], method = 'post', body = (values) => values, after) {
    const removing = method === 'delete'
    open({
      title,
      fields,
      remove: removing,
      button: removing ? 'Onayla' : fields.length ? 'Kaydet' : 'Onayla',
      submit: (values) => request(typeof url === 'function' ? url(values) : url, method, body(values)),
      after,
    })
  }
}
