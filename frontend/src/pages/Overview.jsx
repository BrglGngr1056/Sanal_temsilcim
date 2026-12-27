import React from 'react'
import { Link } from 'react-router-dom'
import {
  ArrowUpRight,
  BookOpen,
  CalendarDays,
  Users,
  Bell,
  ChartColumn,
  ChevronRight,
  Clock,
  MapPin,
  Building2,
} from 'lucide-react'
import { useData } from '../hooks/useData'
import { usePortal } from '../context/Portal'
import { academic } from '../services/api'
import { Section, Load, Empty, format, date } from '../components/Common'

export function Metrics({ items }) {
  return (
    <div className="metrics">
      {items.map(([label, value, Icon, path], index) => (
        <Link key={label} to={'/' + path}>
          <div className={'tile tone' + index}>
            <Icon size={23} />
          </div>
          <div>
            <small>{label}</small>
            <strong>{value ?? '—'}</strong>
          </div>
          <ArrowUpRight className="ms-auto" size={17} />
        </Link>
      ))}
    </div>
  )
}
export function CourseList({ rows }) {
  const { go } = usePortal()
  if (!rows.length) return <Empty />
  return rows.map((row, i) => (
    <button key={row.acilan_ders_id} className="course-row" onClick={() => go(row, 'duyurular')}>
      <span className={'tile tone' + (i % 4)}>
        <BookOpen size={20} />
      </span>
      <span>
        {row.ders_adi}
        <small>
          {row.ders_kodu} · Şube {row.sube_kodu}
        </small>
      </span>
      <ChevronRight className="ms-auto" size={17} />
    </button>
  ))
}
export default function Overview({ courses }) {
  const { user, version, rows, admin, count, go } = usePortal()
  const schedule = useData(admin ? null : academic + 'me/schedule', version)
  const reports = useData(admin ? academic + 'reports' : null, version)
  const polls = useData(admin ? null : '/v1/polls', version)
  const notes = useData('/notifications', version)
  const semesters = useData(academic + 'semesters', version)
  const semester = semesters.data?.find((row) => row.aktif_mi)
  const day = new Date()
    .toLocaleDateString('tr-TR', { weekday: 'long' })
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace('ı', 'i')
  const today = schedule.data?.filter(
    (item) => item.gun === day && (!semester || item.donem_id === semester.donem_id),
  )
  const summary = reports.data || {}
  const cards = admin
    ? [
        ['Kullanıcılar', summary.kullanici, Users, 'kullanicilar'],
        ['Bölümler', summary.bolum, Building2, 'departments'],
        ['Açılan dersler', summary.acilan_ders, BookOpen, 'dersler'],
        ['Anketler', summary.anket, ChartColumn, 'raporlar'],
      ]
    : [
        ['Derslerim', courses.data?.length, BookOpen, 'dersler'],
        ['Bugünkü dersler', today?.length, CalendarDays, 'program'],
        ['Açık anketler', polls.data?.length, ChartColumn, 'anketler'],
        ['Okunmamış bildirim', count, Bell, 'bildirimler'],
      ]
  return (
    <>
      <div className="heading">
        <div>
          <h1>Merhaba, {user.ad}</h1>
          <p className="text-secondary mb-0 mt-2">
            {new Date().toLocaleDateString('tr-TR', {
              weekday: 'long',
              month: 'long',
              day: 'numeric',
              year: 'numeric',
            })}
          </p>
        </div>
        {semester && (
          <span className="semester">
            <CalendarDays size={17} />
            {semester.yil} {format(semester.donem_tipi)} Dönemi
          </span>
        )}
      </div>
      <Metrics items={cards} />
      <div className="duo">
        <div>
          {!admin && (
            <Section title="Bugünün programı" action={<Link to="/program">Haftayı gör →</Link>}>
              <Load state={schedule}>
                {() =>
                  today?.length ? (
                    today.map((item) => {
                      const course = rows.find((row) => row.acilan_ders_id === item.acilan_ders_id)
                      return (
                        <button
                          className="lesson"
                          key={item.program_id}
                          disabled={!course}
                          onClick={() => go(course)}
                        >
                          <strong>
                            {item.baslangic_saati.slice(0, 5)}
                            <small>{item.bitis_saati.slice(0, 5)}</small>
                          </strong>
                          <span>
                            {course?.ders_adi || 'Ders ' + item.acilan_ders_id}
                            <small>Derslik {item.derslik_id}</small>
                          </span>
                        </button>
                      )
                    })
                  ) : (
                    <Empty>Bugün programınızda ders yok.</Empty>
                  )
                }
              </Load>
            </Section>
          )}
          <Section
            title={admin ? 'Açılan dersler' : 'Derslerim'}
            action={<Link to="/dersler">Tümünü gör →</Link>}
          >
            <Load state={courses}>{(data) => <CourseList rows={data.slice(0, 6)} />}</Load>
          </Section>
        </div>
        <div>
          <Section title="Son bildirimler" action={<Link to="/bildirimler">Tümünü gör →</Link>}>
            <Load state={notes}>
              {(items) =>
                items.slice(0, 5).map((n) => (
                  <Link key={n.bildirimId} to="/bildirimler" className="note">
                    <Bell size={18} />
                    <span>
                      {n.mesaj}
                      <small>{date(n.olusturmaTarihi)}</small>
                    </span>
                  </Link>
                ))
              }
            </Load>
          </Section>
          {!admin && (
            <Section title="Açık anketler">
              <Load state={polls}>
                {(list) =>
                  list.map((p) => (
                    <button
                      className="course-row"
                      key={p.id}
                      onClick={() => go({ acilan_ders_id: p.acilanDersId }, 'anketler')}
                    >
                      <ChartColumn size={18} />
                      <span>
                        {p.question}
                        <small>{date(p.expiresAt)}</small>
                      </span>
                    </button>
                  ))
                }
              </Load>
            </Section>
          )}
        </div>
      </div>
    </>
  )
}
