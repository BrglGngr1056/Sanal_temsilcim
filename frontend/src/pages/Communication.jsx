import React, { useState } from 'react'
import { Megaphone, MessageCircle, Download, Paperclip, Clock, CalendarDays } from 'lucide-react'
import { usePortal } from '../context/Portal'
import { v1, request, upload, download } from '../services/api'
import { useData } from '../hooks/useData'
import { Section, Query, Load, Button, date, Tag, Empty, format, ErrorBox } from '../components/Common'
import { field, choice, Fields, readValues } from '../components/Form'

const questions = v1 + 'questions'
const announcements = v1 + 'announcements'
const docs = '/documents/'
const content = [field('title', 'Başlık'), field('content', 'İçerik', 'textarea')]
const questionFields = [...content, field('anonymous', 'İsmimi gizle', 'checkbox', false)]
function localTime(value) {
  if (!value) return ''
  const instant = new Date(value)
  return new Date(instant.getTime() - instant.getTimezoneOffset() * 60000).toISOString().slice(0, 16)
}
function Notices() {
  const { course, manage, edit, courseId } = usePortal()
  function write(row) {
    const fields = [
      field('title', 'Başlık', 'text', row?.title),
      field('content', 'Duyuru metni', 'textarea', row?.content),
      field(
        'publishAt',
        'Yayın zamanı (boşsa şimdi)',
        'datetime-local',
        localTime(row?.publishAt),
        false,
      ),
    ]
    if (row) edit('Duyuruyu düzenle', announcements + '/' + row.id, fields, 'put')
    else
      edit('Yeni duyuru', announcements, fields, 'post', (values) => ({
        ...values,
        groupId: course.grup_id,
      }))
  }
  return (
    <Section
      title={course.ders_adi}
      action={
        manage && (
          <Button primary onClick={() => write()}>
            Duyuru oluştur
          </Button>
        )
      }
    >
      <Query url={v1 + 'groups/' + course.grup_id + '/announcements'}>
        {(items) =>
          items.map((row) => (
            <article className="feed" key={row.id}>
              <small>
                <Megaphone size={15} /> {date(row.publishAt)}{' '}
                {new Date(row.publishAt) > new Date() && ' · Planlandı'}
              </small>
              <h3>{row.title}</h3>
              <p>{row.content}</p>
              {manage && (
                <div className="actions">
                  <Button onClick={() => write(row)}>Düzenle</Button>
                  <Button
                    danger
                    onClick={() =>
                      edit('Duyuru silinsin mi?', announcements + '/' + row.id, [], 'delete')
                    }
                  >
                    Sil
                  </Button>
                </div>
              )}
            </article>
          ))
        }
      </Query>
    </Section>
  )
}
function Ask({ groupId, close }) {
  const { refresh, notify } = usePortal()
  const [similar, set] = useState([])
  const [error, fail] = useState('')
  const [busy, wait] = useState(false)
  const [checked, remember] = useState('')
  async function submit(e) {
    e.preventDefault()
    const values = readValues(questionFields, e.currentTarget)
    const text = values.title + ' ' + values.content
    wait(true)
    fail('')
    try {
      const confirmed = similar.length > 0 && checked === text
      if (!confirmed) {
        const results = await request(questions + '/similarity-check', 'post', { groupId, content: text })
        set(results)
        remember(text)
        if (results.length) return
      }
      await request(questions + '?onay=' + confirmed, 'post', { groupId, ...values })
      refresh()
      notify('Soru yayımlandı.')
      close()
    } catch (err) {
      fail(err.message)
    } finally {
      wait(false)
    }
  }
  return (
    <form onSubmit={submit} onChange={() => set([])}>
      <Fields fields={questionFields} />
      {similar.length > 0 && (
        <div className="mt-3">
          <h3>Benzer sorular</h3>
          {similar.map((q) => (
            <div key={q.id} className="feed">
              <b>{q.title}</b>
              <p>{q.content}</p>
              <Query url={questions + '/' + q.id}>
                {(detail) =>
                  detail.answers.map((a) => (
                    <p key={a.id} className="reply">
                      {a.content}
                    </p>
                  ))
                }
              </Query>
            </div>
          ))}
        </div>
      )}
      <ErrorBox error={error} />
      <button className="btn btn-primary mt-3" disabled={busy}>
        {similar.length ? 'Yine de gönder' : 'Benzerlerini kontrol et ve sor'}
      </button>
    </form>
  )
}
function Questions() {
  const { course, manage, user, student, edit } = usePortal()
  const [ask, set] = useState(false)
  const [selected, choose] = useState(null)
  const [filter, search] = useState('')
  const [matches, change] = useState(null)
  const [error, fail] = useState('')
  async function check(e) {
    e.preventDefault()
    fail('')
    try {
      change(
        await request(questions + '/similarity-check', 'post', {
          groupId: course.grup_id,
          content: filter,
        }),
      )
    } catch (err) {
      fail(err.message)
    }
  }
  return (
    <>
      {ask && (
        <Section title="Soru sor" action={<Button onClick={() => set(false)}>Vazgeç</Button>}>
          <Ask groupId={course.grup_id} close={() => set(false)} />
        </Section>
      )}
      <Section
        title={course.ders_adi}
        action={
          student &&
          !ask && (
            <Button primary onClick={() => set(true)}>
              Soru sor
            </Button>
          )
        }
      >
        <form onSubmit={check} className="input-group mb-3">
          <input
            required
            className="form-control"
            value={filter}
            onChange={(e) => {
              search(e.target.value)
              change(null)
            }}
            placeholder="Benzer soru ara"
            aria-label="Soru metni"
          />
          <button className="btn btn-primary">Benzerlerini ara</button>
          {matches && (
            <Button
              onClick={() => {
                change(null)
                search('')
              }}
            >
              Tüm sorular
            </Button>
          )}
        </form>
        <ErrorBox error={error} />
        <Query url={v1 + 'groups/' + course.grup_id + '/questions'}>
          {(rows) => (
            <>
              {matches && !matches.length && <Empty>Benzer soru bulunamadı.</Empty>}
              {(matches || rows)
                .filter((item) => rows.some((r) => r.id === item.id))
                .map((row) => {
                  const path = questions + '/' + row.id
                  return (
                    <div className="feed" key={row.id}>
                      <small>
                        {date(row.createdAt)}
                        {row.anonymous ? ' · Anonim' : ''}
                      </small>
                      <h3>{row.title}</h3>
                      <p>{row.content}</p>
                      <div className="actions">
                        <Button onClick={() => choose(selected === row.id ? null : row.id)}>
                          {selected === row.id ? 'Yanıtları gizle' : 'Yanıtları gör'}
                        </Button>
                        {manage && (
                          <Button
                            onClick={() =>
                              edit(
                                'Soruyu yanıtla',
                                path + '/answers',
                                [field('content', 'Yanıt', 'textarea')],
                                'post',
                                (v) => v,
                                () => choose(row.id),
                              )
                            }
                          >
                            Yanıtla
                          </Button>
                        )}
                        {(manage || row.userId === user.kullanici_id) && (
                          <Button
                            danger
                            onClick={() => edit('Soru ve yanıtları silinsin mi?', path, [], 'delete')}
                          >
                            Sil
                          </Button>
                        )}
                      </div>
                      {selected === row.id && (
                        <Query url={path}>
                          {(d) =>
                            d.answers.length ? (
                              d.answers.map((a) => (
                                <div className="reply" key={a.id}>
                                  <small>{date(a.createdAt)}</small>
                                  <p>{a.content}</p>
                                </div>
                              ))
                            ) : (
                              <Empty>Henüz yanıt yok.</Empty>
                            )
                          }
                        </Query>
                      )}
                    </div>
                  )
                })}
            </>
          )}
        </Query>
      </Section>
    </>
  )
}

function Documents() {
  const { manage, courseId, course, edit, open, user, notify } = usePortal()
  const [type, set] = useState(false)
  function create() {
    open({
      title: 'Belge yükle',
      fields: [
        field('baslik', 'Başlık'),
        choice(
          'documentType',
          'Belge türü',
          ['NORMAL', 'ANSWER_KEY', 'COURSE_NOTE', 'SLIDE', 'EXAM_QUESTION', 'LAB_SHEET', 'OTHER'],
          'NORMAL',
        ),
        field('aciklama', 'Açıklama', 'textarea', '', false),
        field('planlananYayinZamani', 'Cevap anahtarı yayın zamanı', 'datetime-local', '', false),
        field('file', 'Dosya (en fazla 20 MB)', 'file'),
      ],
      submit: (values) => {
        if (values.file.size > 20 * 1024 * 1024) throw Error('Dosya 20 MB sınırını aşıyor.')
        if (values.documentType !== 'ANSWER_KEY') values.planlananYayinZamani = null
        return upload({ ...values, acilanDersId: courseId })
      },
    })
  }
  return (
    <Section
      title={course.ders_adi}
      action={
        manage && (
          <Button primary onClick={create}>
            Belge yükle
          </Button>
        )
      }
    >
      <div className="pills">
        <button className={!type ? 'selected' : ''} onClick={() => set(false)}>
          Tüm belgeler
        </button>
        <button className={type ? 'selected' : ''} onClick={() => set(true)}>
          Cevap anahtarları
        </button>
      </div>
      <Query url={docs + 'course-offerings/' + courseId}>
        {(rows) => {
          const list = rows.filter((row) => !type || row.documentType === 'ANSWER_KEY')
          if (!list.length) return <Empty />
          return list.map((row) => {
            const url = docs + row.id
            const key = row.documentType === 'ANSWER_KEY'
            const upcoming =
              key &&
              !row.yayinlandiMi &&
              (!row.planlananYayinZamani || new Date(row.planlananYayinZamani) > new Date())
            return (
              <article className="feed" key={row.id}>
                <div className="actions">
                  <Tag>{row.documentType}</Tag>
                  <Tag>{row.onayDurumu}</Tag>
                  <small>{date(row.yuklenmeTarihi)}</small>
                </div>
                <h3>{row.baslik}</h3>
                <p>{row.aciklama}</p>
                {upcoming && (
                  <p>
                    Yayın zamanı •{' '}
                    {row.planlananYayinZamani ? date(row.planlananYayinZamani) : 'Henüz belirlenmedi'}
                  </p>
                )}
                <small>
                  <Paperclip size={15} /> {row.originalFileName}
                </small>
                <div className="actions">
                  {(!upcoming || row.yukleyenId === user.kullanici_id) && (
                    <Button onClick={() => download(row).catch((err) => notify(err.message))}>
                      <Download size={15} /> İndir
                    </Button>
                  )}
                  {manage && (
                    <>
                      {row.onayDurumu !== 'ONAYLANDI' && (
                        <Button
                          onClick={() =>
                            edit('Belge onaylansın mı?', url + '/approval?status=ONAYLANDI', [], 'patch')
                          }
                        >
                          Onayla
                        </Button>
                      )}
                      {row.onayDurumu !== 'REDDEDILDI' && (
                        <Button
                          onClick={() =>
                            edit(
                              'Belge reddedilsin mi?',
                              url + '/approval?status=REDDEDILDI',
                              [],
                              'patch',
                            )
                          }
                        >
                          Reddet
                        </Button>
                      )}
                      {upcoming && (
                        <Button
                          onClick={() =>
                            edit('Cevap anahtarı şimdi yayımlansın mı?', url + '/publish', [], 'patch')
                          }
                        >
                          Şimdi yayımla
                        </Button>
                      )}
                      <Button danger onClick={() => edit('Belge silinsin mi?', url, [], 'delete')}>
                        Sil
                      </Button>
                    </>
                  )}
                </div>
              </article>
            )
          })
        }}
      </Query>
    </Section>
  )
}
export default function Communication({ page }) {
  if (page === 'duyurular') return <Notices />
  if (page === 'sorular') return <Questions />
  return <Documents />
}
