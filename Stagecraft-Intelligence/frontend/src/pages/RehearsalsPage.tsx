import { CalendarClock, CheckCircle2, MapPin, Plus } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { formatDateTime, titleCase } from '../lib/format';
import type { Rehearsal, ShowProduction } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel, SectionTitle,
  Select, Tabs, Textarea,
} from '../components/ui';

const tabs = [
  { id: 'upcoming', label: 'Upcoming' },
  { id: 'past', label: 'Past' },
  { id: 'all', label: 'All' },
] as const;

export function RehearsalsPage() {
  const toast = useToast();
  const rehearsals = useFetch(() => api.get<Rehearsal[]>('/api/rehearsals'));
  const productions = useFetch(() => api.get<ShowProduction[]>('/api/productions'));
  const [tab, setTab] = useState<'upcoming' | 'past' | 'all'>('upcoming');
  const [creating, setCreating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    productionId: '', title: '', rehearsalType: 'TECH', startTime: '', endTime: '', location: '', leadName: '', status: 'SCHEDULED', notes: '',
  });

  const now = Date.now();
  const filtered = (rehearsals.data ?? [])
    .filter((rehearsal) => {
      const start = new Date(rehearsal.startTime).getTime();
      if (tab === 'upcoming') return start >= now;
      if (tab === 'past') return start < now;
      return true;
    })
    .sort((a, b) => new Date(a.startTime).getTime() - new Date(b.startTime).getTime());

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<Rehearsal>('/api/rehearsals', form);
      toast.push('Rehearsal scheduled', 'success');
      setCreating(false);
      rehearsals.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not schedule rehearsal', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function complete(rehearsal: Rehearsal) {
    try {
      await api.put(`/api/rehearsals/${rehearsal.id}`, { ...rehearsal, status: 'COMPLETED' });
      toast.push('Rehearsal marked complete', 'success');
      rehearsals.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Update failed', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="SHOW CALLS"
        title="Rehearsals"
        description="Tech calls, dress runs and spacing rehearsals across every production."
        actions={<Button variant="primary" onClick={() => setCreating(true)}><Plus size={15} /> Schedule rehearsal</Button>}
      />

      <div className="row between wrap" style={{ marginBottom: 16 }}>
        <Tabs tabs={tabs.map((item) => ({ ...item, count: item.id === 'all' ? rehearsals.data?.length : undefined }))} active={tab} onChange={setTab} />
        <span className="mono tiny muted">{filtered.length} calls</span>
      </div>

      {rehearsals.error && <ErrorState message={rehearsals.error} onRetry={rehearsals.reload} />}
      {rehearsals.loading ? <Loader label="Loading show calls" /> : (
        <div className="stack">
          {filtered.map((rehearsal) => {
            const production = productions.data?.find((item) => item.id === rehearsal.productionId);
            return (
              <Panel key={rehearsal.id} className="row between wrap" style={{ padding: 16 }}>
                <div className="row" style={{ gap: 14, flex: 1, minWidth: 260 }}>
                  <div className="avatar" style={{ width: 42, height: 42, background: `${production?.accentColor ?? '#7c5cff'}22`, color: production?.accentColor ?? '#b9a7ff', borderColor: `${production?.accentColor ?? '#7c5cff'}55` }}>
                    <CalendarClock size={18} />
                  </div>
                  <div>
                    <div className="row wrap" style={{ gap: 8 }}>
                      <strong>{rehearsal.title}</strong>
                      <Badge value={rehearsal.rehearsalType} />
                      <Badge value={rehearsal.status} dot />
                    </div>
                    <div className="small muted mt-2">
                      {production?.name ?? 'Production'} · {formatDateTime(rehearsal.startTime)} → {formatDateTime(rehearsal.endTime)}
                    </div>
                    <div className="tiny muted mono"><MapPin size={10} /> {rehearsal.location ?? 'Stage TBD'} · lead {rehearsal.leadName ?? 'TBD'}</div>
                  </div>
                </div>
                <div className="row" style={{ gap: 8 }}>
                  {rehearsal.status !== 'COMPLETED' && (
                    <Button className="btn-sm" onClick={() => complete(rehearsal)}><CheckCircle2 size={14} /> Complete</Button>
                  )}
                  <span className="mono tiny muted">{titleCase(rehearsal.rehearsalType)}</span>
                </div>
              </Panel>
            );
          })}
          {filtered.length === 0 && <EmptyState title="No rehearsals in this view" description="Schedule a tech call to fill the calendar." action={<Button variant="primary" onClick={() => setCreating(true)}>Schedule rehearsal</Button>} />}
        </div>
      )}

      <Modal open={creating} title="Schedule rehearsal" subtitle="Show calls sync to the command center." onClose={() => setCreating(false)} wide
        footer={<><Button onClick={() => setCreating(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('rehearsal-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Schedule</Button></>}>
        <form id="rehearsal-form" className="form-grid" onSubmit={submit}>
          <Field label="Production"><Select required value={form.productionId} onChange={(event) => setForm({ ...form, productionId: event.target.value })}><option value="">Select production</option>{productions.data?.map((production) => <option key={production.id} value={production.id}>{production.name}</option>)}</Select></Field>
          <Field label="Title"><Input required value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} placeholder="Tech rehearsal — Act II" /></Field>
          <Field label="Start"><Input required type="datetime-local" value={form.startTime} onChange={(event) => setForm({ ...form, startTime: event.target.value })} /></Field>
          <Field label="End"><Input required type="datetime-local" value={form.endTime} onChange={(event) => setForm({ ...form, endTime: event.target.value })} /></Field>
          <Field label="Type"><Select value={form.rehearsalType} onChange={(event) => setForm({ ...form, rehearsalType: event.target.value })}>{['TECH', 'DRESS', 'SPACING', 'MUSIC', 'FIGHT', 'CAMERA', 'FULL'].map((type) => <option key={type}>{type}</option>)}</Select></Field>
          <Field label="Location"><Input value={form.location} onChange={(event) => setForm({ ...form, location: event.target.value })} /></Field>
          <Field label="Lead"><Input value={form.leadName} onChange={(event) => setForm({ ...form, leadName: event.target.value })} /></Field>
          <Field label="Status"><Select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}>{['SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <div className="span-2"><Field label="Notes"><Textarea value={form.notes} onChange={(event) => setForm({ ...form, notes: event.target.value })} /></Field></div>
        </form>
      </Modal>

      <SectionTitle title="Call discipline" subtitle="Rehearsals drive cue locks and safety briefings." />
    </div>
  );
}
