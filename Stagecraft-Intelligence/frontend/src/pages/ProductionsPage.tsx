import { CalendarDays, Clapperboard, MapPin, Plus, RefreshCw, Sparkles, Ticket } from 'lucide-react';
import { useMemo, useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../lib/api';
import { compactCurrency, formatDate, parseJson, titleCase } from '../lib/format';
import type { ProductionScene, ProductionTimeline, ShowProduction, Stage, Venue } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, Disclaimer, EmptyState, ErrorState, Field, Input, KeyValue, Loader, Modal, PageHeader,
  Panel, ProgressBar, SectionTitle, Select, Textarea,
} from '../components/ui';

export function ProductionsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const toast = useToast();
  const productions = useFetch(() => api.get<ShowProduction[]>('/api/productions'));
  const venues = useFetch(() => api.get<Venue[]>('/api/venues'));
  const stages = useFetch(() => api.get<Stage[]>('/api/stages'));
  const [creating, setCreating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    name: '', description: '', venueId: '', stageId: '', director: '', producer: '',
    status: 'PLANNING', startDate: '', endDate: '', showTime: '19:30', budgetCap: 250000, accentColor: '#7c5cff',
  });

  const selected = useMemo(
    () => productions.data?.find((production) => production.id === id) ?? null,
    [productions.data, id],
  );

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      const created = await api.post<ShowProduction>('/api/productions', {
        ...form,
        budgetCap: Number(form.budgetCap),
        venueId: form.venueId || null,
        stageId: form.stageId || null,
        startDate: form.startDate || null,
        endDate: form.endDate || null,
      });
      toast.push('Production created', 'success');
      setCreating(false);
      productions.reload();
      navigate(`/productions/${created.id}`);
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not create production', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function changeStatus(production: ShowProduction, status: string) {
    try {
      await api.put(`/api/productions/${production.id}/status?status=${status}`);
      toast.push(`Status → ${titleCase(status)}`, 'success');
      productions.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Status change failed', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="PRODUCTION SLATE"
        title={selected ? selected.name : 'Productions'}
        description={selected
          ? selected.description ?? 'Production overview, timeline revisions and scene plan.'
          : 'Every show under one roof — statuses, timelines, budgets and show calls in one place.'}
        actions={
          <>
            {selected && <Button variant="ghost" onClick={() => navigate('/productions')}>← All productions</Button>}
            <Button variant="primary" onClick={() => setCreating(true)}><Plus size={15} /> New production</Button>
          </>
        }
      />

      {productionError(productions.error, productions.reload)}

      {selected ? (
        <ProductionDetail production={selected} onStatus={changeStatus} />
      ) : productions.loading ? (
        <Loader label="Loading productions" />
      ) : (
        <div className="card-grid">
          {productions.data?.map((production) => (
            <Link key={production.id} to={`/productions/${production.id}`} className="item-card" style={{ '--card-accent': production.accentColor ?? '#7c5cff' } as React.CSSProperties}>
              <div className="item-card-head">
                <div>
                  <h3>{production.name}</h3>
                  <p>{production.director ? `Directed by ${production.director}` : 'Direction TBD'}</p>
                </div>
                <Badge value={production.status} dot />
              </div>
              <p style={{ minHeight: 34 }}>{production.description ?? 'No synopsis yet.'}</p>
              <div className="item-meta">
                <span><CalendarDays size={12} /> {formatDate(production.startDate)}</span>
                <span><MapPin size={12} /> {venues.data?.find((venue) => venue.id === production.venueId)?.name ?? 'Venue TBD'}</span>
                <span><Ticket size={12} /> {compactCurrency(production.budgetCap)}</span>
              </div>
              <div className="chip-row">
                {parseJson<string[]>(production.tagsJson, []).slice(0, 3).map((tag) => (
                  <span className="chip" key={tag}>{tag}</span>
                ))}
              </div>
            </Link>
          ))}
          {productions.data?.length === 0 && (
            <EmptyState title="No productions yet" description="Create your first show to start planning." action={<Button variant="primary" onClick={() => setCreating(true)}>New production</Button>} />
          )}
        </div>
      )}

      <Modal open={creating} title="New production" subtitle="Set the slate entry, then build the timeline." onClose={() => setCreating(false)} wide
        footer={<><Button onClick={() => setCreating(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('production-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Create production</Button></>}>
        <form id="production-form" className="form-grid" onSubmit={submit}>
          <div className="span-2"><Field label="Name"><Input required value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} placeholder="Neon Requiem" /></Field></div>
          <div className="span-2"><Field label="Synopsis"><Textarea value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} placeholder="A cinematic arena show…" /></Field></div>
          <Field label="Venue"><Select value={form.venueId} onChange={(event) => setForm({ ...form, venueId: event.target.value })}><option value="">Select venue</option>{venues.data?.map((venue) => <option key={venue.id} value={venue.id}>{venue.name}</option>)}</Select></Field>
          <Field label="Stage"><Select value={form.stageId} onChange={(event) => setForm({ ...form, stageId: event.target.value })}><option value="">Select stage</option>{stages.data?.filter((stage) => !form.venueId || stage.venueId === form.venueId).map((stage) => <option key={stage.id} value={stage.id}>{stage.name}</option>)}</Select></Field>
          <Field label="Director"><Input value={form.director} onChange={(event) => setForm({ ...form, director: event.target.value })} /></Field>
          <Field label="Producer"><Input value={form.producer} onChange={(event) => setForm({ ...form, producer: event.target.value })} /></Field>
          <Field label="Start date"><Input type="date" value={form.startDate} onChange={(event) => setForm({ ...form, startDate: event.target.value })} /></Field>
          <Field label="End date"><Input type="date" value={form.endDate} onChange={(event) => setForm({ ...form, endDate: event.target.value })} /></Field>
          <Field label="Show time"><Input type="time" value={form.showTime} onChange={(event) => setForm({ ...form, showTime: event.target.value })} /></Field>
          <Field label="Budget cap (USD)"><Input type="number" value={form.budgetCap} onChange={(event) => setForm({ ...form, budgetCap: Number(event.target.value) })} /></Field>
          <Field label="Status"><Select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}>{['DRAFT', 'PLANNING', 'REHEARSAL', 'APPROVED', 'LIVE', 'COMPLETED', 'CANCELLED'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <Field label="Accent color"><Input type="color" value={form.accentColor} onChange={(event) => setForm({ ...form, accentColor: event.target.value })} /></Field>
        </form>
      </Modal>
    </div>
  );
}

function productionError(error: string | null, reload: () => void) {
  return error ? <ErrorState message={error} onRetry={reload} /> : null;
}

function ProductionDetail({ production, onStatus }: { production: ShowProduction; onStatus: (production: ShowProduction, status: string) => void }) {
  const timelines = useFetch(() => api.get<ProductionTimeline[]>(`/api/productions/${production.id}/timelines`), [production.id]);
  const latest = timelines.data?.[0];
  const scenes = useFetch(
    () => api.get<ProductionScene[]>(`/api/timelines/${latest!.id}/scenes`),
    [latest?.id],
    Boolean(latest?.id),
  );

  const statuses = ['PLANNING', 'REHEARSAL', 'APPROVED', 'LIVE', 'COMPLETED', 'CANCELLED'];

  return (
    <div className="stack" style={{ gap: 16 }}>
      <Panel glow>
        <div className="row between wrap" style={{ gap: 18 }}>
          <div className="row wrap" style={{ gap: 18 }}>
            <Badge value={production.status} dot />
            <span className="mono small muted"><CalendarDays size={13} /> {formatDate(production.startDate)} → {formatDate(production.endDate)}</span>
            <span className="mono small muted"><Sparkles size={13} /> Show {production.showTime ?? 'TBD'}</span>
            <span className="mono small muted">Cap {compactCurrency(production.budgetCap)}</span>
          </div>
          <div className="row wrap">
            {statuses.filter((status) => status !== production.status).slice(0, 3).map((status) => (
              <Button key={status} className="btn-sm" onClick={() => onStatus(production, status)}>{titleCase(status)}</Button>
            ))}
            <Link className="btn btn-primary btn-sm" to="/lighting"><Sparkles size={14} /> Lighting cues</Link>
          </div>
        </div>
        <div className="mt-3">
          <ProgressBar value={production.status === 'LIVE' ? 100 : production.status === 'REHEARSAL' ? 72 : production.status === 'APPROVED' ? 86 : 42} />
        </div>
      </Panel>

      <div className="two-col">
        <Panel>
          <SectionTitle title="Timeline revisions" subtitle="Lock, approve and revisit cue structures" action={<button className="btn btn-ghost btn-sm" onClick={timelines.reload}><RefreshCw size={13} /> Refresh</button>} />
          {timelines.loading && <Loader label="Loading timelines" />}
          {timelines.error && <ErrorState message={timelines.error} onRetry={timelines.reload} />}
          <div className="stack">
            {timelines.data?.map((timeline, index) => (
              <div key={timeline.id} className="item-card" style={{ padding: 14 }}>
                <div className="row between">
                  <div>
                    <strong>{timeline.name}</strong>
                    <div className="tiny muted mono">REV {timeline.revision} · {timeline.status} · {timeline.createdBy ?? 'system'}</div>
                  </div>
                  {index === 0 && <Badge value="CURRENT" />}
                </div>
                <p className="small muted">{timeline.notes ?? 'No revision notes.'}</p>
              </div>
            ))}
            {timelines.data?.length === 0 && <EmptyState title="No timelines yet" description="Create a timeline revision to schedule scenes." />}
          </div>
        </Panel>

        <Panel>
          <SectionTitle title={`Scenes${latest ? ` · ${latest.name}` : ''}`} subtitle="Ordered show flow" />
          {scenes.loading && <Loader label="Loading scenes" />}
          <div className="timeline">
            {scenes.data?.map((scene) => (
              <div className="timeline-item" key={scene.id}>
                <div className="timeline-time">+{Math.round((scene.startOffsetSeconds ?? 0) / 60)}m</div>
                <div className="timeline-card" style={{ borderColor: scene.colorHex ?? '#7c5cff' }}>
                  <div className="row between">
                    <strong>{scene.name}</strong>
                    <span className="mono tiny muted">{Math.round((scene.durationSeconds ?? 0) / 60)} min</span>
                  </div>
                  <p>{scene.sceneType ? titleCase(scene.sceneType) : 'Scene'} · {scene.description ?? 'No notes'}</p>
                </div>
              </div>
            ))}
            {!scenes.loading && scenes.data?.length === 0 && <EmptyState title="No scenes" description="Scenes appear once a timeline revision is planned." />}
          </div>
        </Panel>
      </div>

      <Panel>
        <SectionTitle title="Production brief" subtitle="Shared with the whole company" />
        <KeyValue items={[
          { label: 'Director', value: production.director ?? '—' },
          { label: 'Producer', value: production.producer ?? '—' },
          { label: 'Venue', value: production.venueId ? production.venueId.slice(0, 8) : '—' },
          { label: 'Stage', value: production.stageId ? production.stageId.slice(0, 8) : '—' },
          { label: 'Created', value: formatDate(production.createdAt) },
          { label: 'Tags', value: parseJson<string[]>(production.tagsJson, []).join(', ') || '—' },
        ]} />
      </Panel>

      <Disclaimer>Lighting cue previews are simulations for creative planning, not validated photometric calculations. Timeline data drives the show planner, not certified safety operations.</Disclaimer>
    </div>
  );
}
