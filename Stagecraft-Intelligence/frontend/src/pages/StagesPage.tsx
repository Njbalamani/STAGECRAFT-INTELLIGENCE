import { Boxes, Layers, Plus, Ruler } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../lib/api';
import { titleCase } from '../lib/format';
import type { Stage, Venue } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel, Select, Textarea,
} from '../components/ui';

export function StagesPage() {
  const toast = useToast();
  const stages = useFetch(() => api.get<Stage[]>('/api/stages'));
  const venues = useFetch(() => api.get<Venue[]>('/api/venues'));
  const [creating, setCreating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    venueId: '', name: '', width: 24, depth: 16, height: 12, stageType: 'PROSCENIUM', status: 'ACTIVE', gridSize: 1, notes: '',
  });

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<Stage>('/api/stages', {
        ...form,
        width: Number(form.width), depth: Number(form.depth), height: Number(form.height), gridSize: Number(form.gridSize),
      });
      toast.push('Stage registered', 'success');
      setCreating(false);
      stages.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not register stage', 'error');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="PHYSICAL STAGE INVENTORY"
        title="Stages"
        description="Spaces inside each venue with dimensions that seed the 3D stage designer grid."
        actions={<Button variant="primary" onClick={() => setCreating(true)}><Plus size={15} /> Register stage</Button>}
      />

      {stages.error && <ErrorState message={stages.error} onRetry={stages.reload} />}
      {stages.loading ? <Loader label="Loading stages" /> : (
        <Panel style={{ padding: 0 }}>
          {stages.data?.length === 0 ? (
            <div style={{ padding: 20 }}>
              <EmptyState title="No stages registered" description="Add a stage to a venue to unlock the designer." action={<Button variant="primary" onClick={() => setCreating(true)}>Register stage</Button>} />
            </div>
          ) : (
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr><th>Stage</th><th>Venue</th><th>Dimensions</th><th>Type</th><th>Grid</th><th>Status</th><th /></tr>
                </thead>
                <tbody>
                  {stages.data?.map((stage) => (
                    <tr key={stage.id}>
                      <td className="strong">{stage.name}<div className="sub">{stage.notes ?? 'No notes'}</div></td>
                      <td>{venues.data?.find((venue) => venue.id === stage.venueId)?.name ?? stage.venueId.slice(0, 8)}</td>
                      <td className="mono">{stage.width ?? '?'} × {stage.depth ?? '?'} × {stage.height ?? '?'} m</td>
                      <td>{titleCase(stage.stageType)}</td>
                      <td className="mono">{stage.gridSize ?? 1} m</td>
                      <td><Badge value={stage.status} dot /></td>
                      <td><Link className="btn btn-ghost btn-sm" to="/designer"><Boxes size={14} /> Design</Link></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Panel>
      )}

      <div className="grid grid-3 mt-3">
        <Panel><div className="row"><Layers size={18} className="accent" /><div><strong>{stages.data?.length ?? 0} stages</strong><div className="tiny muted">Across {venues.data?.length ?? 0} venues</div></div></div></Panel>
        <Panel><div className="row"><Ruler size={18} className="accent" /><div><strong>Metric grids</strong><div className="tiny muted">1 m snapping by default</div></div></div></Panel>
        <Panel><div className="row"><Boxes size={18} className="accent" /><div><strong>3D layouts</strong><div className="tiny muted">Revisioned scene graphs</div></div></div></Panel>
      </div>

      <Modal open={creating} title="Register stage" subtitle="Dimensions feed the designer grid." onClose={() => setCreating(false)} wide
        footer={<><Button onClick={() => setCreating(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('stage-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Save stage</Button></>}>
        <form id="stage-form" className="form-grid" onSubmit={submit}>
          <Field label="Venue"><Select required value={form.venueId} onChange={(event) => setForm({ ...form, venueId: event.target.value })}><option value="">Select venue</option>{venues.data?.map((venue) => <option key={venue.id} value={venue.id}>{venue.name}</option>)}</Select></Field>
          <Field label="Stage name"><Input required value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} placeholder="Main Stage" /></Field>
          <Field label="Width (m)"><Input type="number" value={form.width} onChange={(event) => setForm({ ...form, width: Number(event.target.value) })} /></Field>
          <Field label="Depth (m)"><Input type="number" value={form.depth} onChange={(event) => setForm({ ...form, depth: Number(event.target.value) })} /></Field>
          <Field label="Height (m)"><Input type="number" value={form.height} onChange={(event) => setForm({ ...form, height: Number(event.target.value) })} /></Field>
          <Field label="Grid size (m)"><Input type="number" step="0.5" value={form.gridSize} onChange={(event) => setForm({ ...form, gridSize: Number(event.target.value) })} /></Field>
          <Field label="Type"><Select value={form.stageType} onChange={(event) => setForm({ ...form, stageType: event.target.value })}>{['PROSCENIUM', 'THRUST', 'ARENA', 'TRAVERSE', 'BLACK_BOX', 'OUTDOOR'].map((type) => <option key={type}>{type}</option>)}</Select></Field>
          <Field label="Status"><Select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}>{['ACTIVE', 'MAINTENANCE', 'OFFLINE'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <div className="span-2"><Field label="Notes"><Textarea value={form.notes} onChange={(event) => setForm({ ...form, notes: event.target.value })} /></Field></div>
        </form>
      </Modal>
    </div>
  );
}
