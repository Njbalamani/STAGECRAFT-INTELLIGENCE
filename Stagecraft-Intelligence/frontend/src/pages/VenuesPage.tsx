import { Building2, Globe2, MapPin, Plus, Users } from 'lucide-react';
import { useMemo, useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { number } from '../lib/format';
import type { Stage, Venue } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, EmptyState, ErrorState, Field, Input, KeyValue, Loader, Modal, PageHeader, Panel,
  SectionTitle, Select, Textarea,
} from '../components/ui';

export function VenuesPage() {
  const toast = useToast();
  const venues = useFetch(() => api.get<Venue[]>('/api/venues'));
  const stages = useFetch(() => api.get<Stage[]>('/api/stages'));
  const [creating, setCreating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [form, setForm] = useState({
    name: '', city: '', country: '', address: '', capacity: 5000, venueType: 'ARENA',
    contactEmail: '', description: '', timezone: 'America/New_York', thumbnailColor: '#7c5cff',
  });

  const selected = venues.data?.find((venue) => venue.id === selectedId) ?? null;
  const stageCounts = useMemo(() => {
    const counts: Record<string, number> = {};
    stages.data?.forEach((stage) => { counts[stage.venueId] = (counts[stage.venueId] ?? 0) + 1; });
    return counts;
  }, [stages.data]);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<Venue>('/api/venues', { ...form, capacity: Number(form.capacity) });
      toast.push('Venue added', 'success');
      setCreating(false);
      venues.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not add venue', 'error');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="VENUE NETWORK"
        title="Venues"
        description="Houses, arenas and clubs — each with its stage inventory and digital twin layout."
        actions={<Button variant="primary" onClick={() => setCreating(true)}><Plus size={15} /> Add venue</Button>}
      />

      {venues.error && <ErrorState message={venues.error} onRetry={venues.reload} />}
      {venues.loading ? <Loader label="Loading venues" /> : (
        <div className="card-grid">
          {venues.data?.map((venue) => (
            <button key={venue.id} type="button" className="item-card" style={{ textAlign: 'left', '--card-accent': venue.thumbnailColor ?? '#7c5cff' } as React.CSSProperties} onClick={() => setSelectedId(venue.id)}>
              <div className="item-card-head">
                <div>
                  <h3>{venue.name}</h3>
                  <p><MapPin size={11} /> {[venue.city, venue.country].filter(Boolean).join(', ') || 'Location TBD'}</p>
                </div>
                <Badge value={venue.venueType} />
              </div>
              <div className="row wrap" style={{ gap: 14 }}>
                <span className="small muted"><Users size={13} /> {number(venue.capacity)} seats</span>
                <span className="small muted"><Building2 size={13} /> {stageCounts[venue.id] ?? venue.stageCount ?? 0} stages</span>
                <span className="small muted"><Globe2 size={13} /> {venue.timezone ?? 'UTC'}</span>
              </div>
              <div className="progress"><div className="progress-fill" style={{ width: `${Math.min(100, ((venue.capacity ?? 0) / 20000) * 100)}%`, background: venue.thumbnailColor ?? '#7c5cff' }} /></div>
              <p style={{ minHeight: 32 }}>{venue.description ?? 'No venue notes.'}</p>
            </button>
          ))}
          {venues.data?.length === 0 && <EmptyState title="No venues" description="Register the first house to begin stage planning." action={<Button variant="primary" onClick={() => setCreating(true)}>Add venue</Button>} />}
        </div>
      )}

      <Modal open={Boolean(selected)} title={selected?.name ?? 'Venue'} subtitle="Venue profile" onClose={() => setSelectedId(null)} wide
        footer={<Button onClick={() => setSelectedId(null)}>Close</Button>}>
        {selected && (
          <div className="stack">
            <div className="banner">
              <div>
                <h3>{selected.name}</h3>
                <p>{[selected.address, selected.city, selected.country].filter(Boolean).join(' · ') || 'Address TBD'}</p>
              </div>
              <Badge value={selected.venueType} dot />
            </div>
            <KeyValue items={[
              { label: 'Capacity', value: number(selected.capacity) },
              { label: 'Stages', value: String(stageCounts[selected.id] ?? selected.stageCount ?? 0) },
              { label: 'Timezone', value: selected.timezone ?? '—' },
              { label: 'Contact', value: selected.contactEmail ?? '—' },
              { label: 'Latitude', value: selected.latitude?.toFixed(3) ?? '—' },
              { label: 'Longitude', value: selected.longitude?.toFixed(3) ?? '—' },
            ]} />
            <div>
              <SectionTitle title="Stages on site" subtitle="Open the Stage Designer to edit 3D layouts." />
              <div className="stack">
                {stages.data?.filter((stage) => stage.venueId === selected.id).map((stage) => (
                  <div key={stage.id} className="row between" style={{ padding: '8px 0', borderBottom: '1px solid rgba(255,255,255,.06)' }}>
                    <div><strong className="small">{stage.name}</strong><div className="tiny muted">{stage.stageType} · {stage.width ?? '?'}×{stage.depth ?? '?'} m</div></div>
                    <Badge value={stage.status} />
                  </div>
                ))}
                {stages.data?.filter((stage) => stage.venueId === selected.id).length === 0 && <span className="muted small">No stages registered.</span>}
              </div>
            </div>
          </div>
        )}
      </Modal>

      <Modal open={creating} title="Add venue" subtitle="Register a new house in the network." onClose={() => setCreating(false)} wide
        footer={<><Button onClick={() => setCreating(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('venue-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Save venue</Button></>}>
        <form id="venue-form" className="form-grid" onSubmit={submit}>
          <div className="span-2"><Field label="Venue name"><Input required value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} placeholder="Nebula Arena" /></Field></div>
          <Field label="City"><Input value={form.city} onChange={(event) => setForm({ ...form, city: event.target.value })} /></Field>
          <Field label="Country"><Input value={form.country} onChange={(event) => setForm({ ...form, country: event.target.value })} /></Field>
          <div className="span-2"><Field label="Address"><Input value={form.address} onChange={(event) => setForm({ ...form, address: event.target.value })} /></Field></div>
          <Field label="Capacity"><Input type="number" value={form.capacity} onChange={(event) => setForm({ ...form, capacity: Number(event.target.value) })} /></Field>
          <Field label="Type"><Select value={form.venueType} onChange={(event) => setForm({ ...form, venueType: event.target.value })}>{['ARENA', 'THEATER', 'CLUB', 'FESTIVAL', 'STUDIO', 'OUTDOOR'].map((type) => <option key={type}>{type}</option>)}</Select></Field>
          <Field label="Contact email"><Input type="email" value={form.contactEmail} onChange={(event) => setForm({ ...form, contactEmail: event.target.value })} /></Field>
          <Field label="Timezone"><Input value={form.timezone} onChange={(event) => setForm({ ...form, timezone: event.target.value })} /></Field>
          <Field label="Accent color"><Input type="color" value={form.thumbnailColor} onChange={(event) => setForm({ ...form, thumbnailColor: event.target.value })} /></Field>
          <div className="span-2"><Field label="Description"><Textarea value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} /></Field></div>
        </form>
      </Modal>
    </div>
  );
}
