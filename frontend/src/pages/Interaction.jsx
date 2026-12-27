import React, { useState } from 'react'
import { ArrowRight, Users, ChartNoAxesColumn, Send } from 'lucide-react'
import { usePortal } from '../context/Portal'
import { academic, v1, request } from '../services/api'
import { useData } from '../hooks/useData'
import {
  Section,
  Query,
  Load,
  Button,
  date,
  Tag,
  Empty,
  format,
  DataTable,
  ErrorBox,
} from '../components/Common'
import { field, choice, reference } from '../components/Form'

const polls = v1 + 'polls',
  teams = v1 + 'teams',
  requests = v1 + 'requests'
const courseQuery = (id) => '?acilanDersId=' + id
function Results({ url }) {
  return (
    <Query url={url + '/results'}>
      {(data) => (
        <div className="mt-4">
          {data.results.map((r) => (
            <div key={r.optionId} className="mb-3">
              <div className="d-flex justify-content-between gap-2 mb-2">
                <b>{r.text}</b>
                <span>
                  {r.voteCount} oy · %{r.percentage.toLocaleString('tr-TR', { maximumFractionDigits: 1 })}
                </span>
              </div>
              <div className="progress" style={{ height: 9 }}>
                <div className="progress-bar" style={{ width: r.percentage + '%' }} />
              </div>
            </div>
          ))}
        </div>
      )}
    </Query>
  )
}
function Poll({ row }) {
  const { student, manage, user, review, open, edit, version } = usePortal()
  const [option, select] = useState('')
  const [results, show] = useState(false)
  const url = polls + '/' + row.id
  const allowed = useData(
    student && row.active ? url + '/eligibility' + (option ? '?optionId=' + option : '') : null,
    version,
  )
  return (
    <article className="feed">
      <small>
        {row.active ? 'Açık' : 'Kapandı'} • {date(row.expiresAt)}
      </small>
      <h3>{row.question}</h3>
      <p>{row.description}</p>
      {student && row.active && (
        <>
          {row.options.map((o) => (
            <label key={o.id} className="vote-row">
              <input
                type="radio"
                name={'option' + row.id}
                value={o.id}
                disabled={allowed.data?.eligible === false && !option}
                checked={o.id === option}
                onChange={() => select(o.id)}
              />
              {o.text}
            </label>
          ))}
          {allowed.data?.eligible === false && <p>{allowed.data.message}</p>}
          <ErrorBox error={allowed.error} />
        </>
      )}
      <div className="actions">
        {student && row.active && (
          <Button
            disabled={!option || !allowed.data?.eligible}
            onClick={() =>
              edit(
                'Oyunuzu onaylıyor musunuz?',
                url + '/votes',
                [],
                'post',
                () => ({ optionId: option }),
                () => {
                  select('')
                  show(true)
                },
              )
            }
          >
            Oy ver
          </Button>
        )}
        <Button onClick={() => show(!results)}>{results ? 'Sonuçları gizle' : 'Sonuçlar'}</Button>
        {row.active && (manage || (review && row.createdBy === user.kullanici_id)) && (
          <Button danger onClick={() => edit('Oylama sonlandırılsın mı?', url + '/close', [], 'patch')}>
            Anketi kapat
          </Button>
        )}
      </div>
      {results && <Results url={url} />}
    </article>
  )
}
function Polls() {
  const { review, courseId, edit } = usePortal()
  const [only, set] = useState(true)
  function create() {
    edit(
      'Anket oluştur',
      polls,
      [
        field('question', 'Soru'),
        field('description', 'Açıklama', 'textarea', '', false),
        field('options', 'Seçenekler (her satıra bir seçenek, 2–10 adet)', 'lines'),
        field('expiresAt', 'Bitiş', 'datetime-local'),
      ],
      'post',
      (v) => ({ ...v, acilanDersId: courseId }),
    )
  }
  return (
    <Section
      title="Ders anketleri"
      action={
        review && (
          <Button primary onClick={create}>
            Anket oluştur
          </Button>
        )
      }
    >
      <div className="pills">
        <button className={only ? 'selected' : ''} onClick={() => set(true)}>
          Açık
        </button>
        <button className={!only ? 'selected' : ''} onClick={() => set(false)}>
          Tümü
        </button>
      </div>
      <Query url={polls + courseQuery(courseId) + '&activeOnly=' + only}>
        {(list) => list.map((row) => <Poll key={row.id} row={row} />)}
      </Query>
    </Section>
  )
}
function Teams() {
  const { courseId, student, user, manage, edit, course, version } = usePortal()
  const members = academic + 'groups/' + course.grup_id + '/members'
  const group = useData(members, version)
  const label = (id) => {
    const row = group.data?.find((r) => r.kullanici_id === id)
    return row ? row.ad + ' ' + row.soyad : 'Öğrenci #' + id
  }
  function create() {
    edit(
      'Proje ekibi oluştur',
      teams,
      [field('name', 'Ekip adı'), { ...field('quota', 'Kontenjan', 'number', 5), min: 2, max: 8 }],
      'post',
      (values) => ({ ...values, acilanDersId: courseId }),
    )
  }
  const enrolled = group.data?.filter((r) => !r.yonetici) || []
  const teamList = useData(teams + courseQuery(courseId), version)
  const inTeam = teamList.data?.some((t) => t.members.some((m) => m.studentId === user.kullanici_id))
  return (
    <Section
      title="Ders ekipleri"
      action={
        student &&
        teamList.data &&
        !inTeam && (
          <Button primary onClick={create}>
            Ekip oluştur
          </Button>
        )
      }
    >
      <ErrorBox error={group.error} />
      <Load state={teamList}>
        {(rows) => {
          const joined = new Set(rows.flatMap((t) => t.members.map((m) => m.studentId)))
          const available = enrolled.filter((m) => !joined.has(m.kullanici_id))
          return (
            <div className="cards">
              {rows.map((team) => {
                const path = teams + '/' + team.id
                const owns = team.leaderId === user.kullanici_id
                const canEdit = owns || manage
                function add() {
                  const ids = available.map((s) => String(s.kullanici_id))
                  edit(
                    'Ekip üyesi ekle',
                    path + '/members',
                    [
                      { ...choice('studentId', 'Öğrenci', ids), describe: (id) => label(Number(id)) },
                      field('role', 'Görev', 'text', '', false),
                    ],
                    'post',
                    (v) => ({ ...v, studentId: Number(v.studentId) }),
                  )
                }
                return (
                  <div className="panel" key={team.id}>
                    <div className="section-title">
                      <h3>{team.name}</h3>
                      <Tag>{team.memberCount + ' / ' + team.quota}</Tag>
                    </div>
                    <div className="progress mb-3" style={{ height: 7 }}>
                      <div
                        className="progress-bar"
                        style={{ width: (100 * team.memberCount) / team.quota + '%' }}
                      />
                    </div>
                    {team.members.map((m) => (
                      <div key={m.id} className="member">
                        <span>
                          {label(m.studentId)}
                          <small>{m.studentId === team.leaderId ? 'Ekip lideri' : m.role}</small>
                        </span>
                        {m.studentId !== team.leaderId &&
                          (canEdit || user.kullanici_id === m.studentId) && (
                            <Button
                              danger
                              onClick={() =>
                                edit(
                                  'Üyelik sonlandırılsın mı?',
                                  path + '/members/' + m.studentId,
                                  [],
                                  'delete',
                                )
                              }
                            >
                              {m.studentId === user.kullanici_id ? 'Ayrıl' : 'Çıkar'}
                            </Button>
                          )}
                      </div>
                    ))}
                    {canEdit && (
                      <div className="actions mt-3">
                        {!team.full && available.length > 0 && <Button onClick={add}>Üye ekle</Button>}
                        <Button danger onClick={() => edit('Ekip silinsin mi?', path, [], 'delete')}>
                          Ekibi sil
                        </Button>
                      </div>
                    )}
                  </div>
                )
              })}
            </div>
          )
        }}
      </Load>
    </Section>
  )
}
function Review({ url }) {
  const { edit } = usePortal()
  return (
    <Query url={url + '/allowed-transitions'}>
      {(result) =>
        result.finalState ? (
          <p className="mt-2">Talep sonuçlandı.</p>
        ) : (
          <div className="actions mt-2">
            {result.allowed.map((status) => (
              <Button
                key={status}
                onClick={() =>
                  edit(
                    'Durum güncellensin mi? • ' + format(status),
                    url + '/status',
                    [],
                    'patch',
                    () => ({ status }),
                  )
                }
              >
                {format(status)}
              </Button>
            ))}
          </div>
        )
      }
    </Query>
  )
}
function Requests() {
  const { student, review, courseId, edit, version } = usePortal()
  const summary = useData(review ? requests + '/summary' + courseQuery(courseId) : null, version)
  const [active, select] = useState(null)
  const [filter, set] = useState('')
  function create() {
    edit(
      'Yeni talep',
      requests,
      [
        choice('type', 'Tür', ['REQUEST', 'COMPLAINT']),
        field('subject', 'Konu'),
        field('description', 'Açıklama', 'textarea'),
      ],
      'post',
      (v) => ({ ...v, acilanDersId: courseId }),
    )
  }
  const url = requests + courseQuery(courseId) + (filter ? '&status=' + filter : '')
  return (
    <Section
      title={review ? 'Ders talepleri' : 'Taleplerim'}
      action={
        student && (
          <Button primary onClick={create}>
            Talep oluştur
          </Button>
        )
      }
    >
      {review && (
        <>
          <ErrorBox error={summary.error} />
          {summary.data && (
            <div className="status-breakdown">
              <strong>{summary.data.total} talep</strong>
              {Object.entries(summary.data.byStatus).map(([status, value]) => (
                <button
                  key={status}
                  onClick={() => set(filter === status ? '' : status)}
                  aria-pressed={filter === status}
                >
                  {format(status)} <b>{value}</b>
                </button>
              ))}
            </div>
          )}
        </>
      )}
      <select
        className="form-select w-auto mb-3"
        aria-label="Talep durumu"
        value={filter}
        onChange={(e) => set(e.target.value)}
      >
        <option value="">Tüm durumlar</option>
        {['SUBMITTED', 'IN_REVIEW', 'RESOLVED'].map((k) => (
          <option value={k} key={k}>
            {format(k)}
          </option>
        ))}
      </select>
      <Query url={url}>
        {(rows) =>
          rows.map((r) => {
            const path = requests + '/' + r.id
            return (
              <article key={r.id} className="feed">
                <div className="actions">
                  <Tag>{r.status}</Tag>
                  <small>
                    {format(r.type)} · {date(r.createdAt)} · Öğrenci #{r.studentId}
                  </small>
                </div>
                <h3>{r.subject}</h3>
                <p>{r.description}</p>
                <Button onClick={() => select(active === r.id ? null : r.id)}>
                  {active === r.id ? 'Kapat' : 'Durum geçmişi'}
                </Button>
                {active === r.id && (
                  <>
                    <Query url={path + '/history'} />
                    {review && <Review url={path} />}
                  </>
                )}
              </article>
            )
          })
        }
      </Query>
    </Section>
  )
}
export default function Interaction({ page }) {
  if (page === 'anketler') return <Polls />
  if (page === 'ekipler') return <Teams />
  return <Requests />
}
