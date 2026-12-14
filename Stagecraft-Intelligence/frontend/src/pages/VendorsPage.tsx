import { Star, Truck, Plus } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { titleCase } from '../lib/format';
import type { Vendor } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel, SectionTitle,
  Select, Textarea,
} from '../components/ui';

export function VendorsPage() {
  const toast = useToast();
  const vendors = useFetch(() => api.get<Vendor[]>('/api/vendors'));
  const [creating, setCreating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    name: '', category: 'LIGHTING', contactName: '', email: '', phone: '', rating: 4.5,
    paymentTerms: 'NET_30', active: true, notes: '',
  });

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<Vendor>('/api/vendors', { ...form, rating: Number(form.rating) });
      toast.push('Vendor added', 'success');
      setCreating(false);
      vendors.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not add vendor', 'error');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="SUPPLY NETWORK"
        title="Vendors"
        description="Rental houses, freight partners and specialty suppliers with ratings and terms."
        actions={<Button variant="primary" onClick={() => setCreating(true)}><Plus size={15} /> Add vendor</Button>}
      />

      {vendors.error && <ErrorState message={vendors.error} onRetry={vendors.reload} />}
      {vendors.loading ? <Loader label="Loading vendors" /> : (
        <div className="card-grid">
          {vendors.data?.map((vendor) => (
            <div key={vendor.id} className="item-card" style={{ '--card-accent': vendor.active ? '#5cf2a4' : '#626a85' } as React.CSSProperties}>
              <div className="item-card-head">
                <div>
                  <h3>{vendor.name}</h3>
                  <p>{titleCase(vendor.category)}</p>
                </div>
                <Badge value={vendor.active ? 'ACTIVE' : 'INACTIVE'} dot />
              </div>
              <div className="row" style={{ gap: 3 }}>
                {Array.from({ length: 5 }).map((_, index) => (
                  <Star key={index} size={13} fill={index < Math.round(vendor.rating ?? 0) ? '#ffb020' : 'none'} color="#ffb020" />
                ))}
                <span className="mono tiny muted" style={{ marginLeft: 6 }}>{(vendor.rating ?? 0).toFixed(1)}</span>
              </div>
              <div className="detail-list">
                <li><span>Contact</span><strong>{vendor.contactName ?? '—'}</strong></li>
                <li><span>Email</span><strong className="mono tiny">{vendor.email ?? '—'}</strong></li>
                <li><span>Terms</span><strong>{titleCase(vendor.paymentTerms)}</strong></li>
              </div>
              <p className="tiny muted">{vendor.notes ?? 'No vendor notes.'}</p>
            </div>
          ))}
          {vendors.data?.length === 0 && <EmptyState title="No vendors" description="Register rental and supply partners." action={<Button variant="primary" onClick={() => setCreating(true)}>Add vendor</Button>} />}
        </div>
      )}

      <Panel className="mt-4">
        <SectionTitle title="Procurement posture" subtitle="Vendor ratings inform AI cost forecasts." />
        <div className="row wrap" style={{ gap: 24 }}>
          <div><div className="mono tiny muted">VENDORS</div><strong className="stat-value">{vendors.data?.length ?? 0}</strong></div>
          <div><div className="mono tiny muted">AVG RATING</div><strong className="stat-value">{((vendors.data?.reduce((sum, vendor) => sum + (vendor.rating ?? 0), 0) ?? 0) / Math.max(1, vendors.data?.length ?? 1)).toFixed(1)}</strong></div>
          <div><div className="mono tiny muted">ACTIVE</div><strong className="stat-value">{vendors.data?.filter((vendor) => vendor.active).length ?? 0}</strong></div>
          <div><div className="mono tiny muted">CATEGORIES</div><strong className="stat-value">{new Set(vendors.data?.map((vendor) => vendor.category)).size}</strong></div>
        </div>
      </Panel>

      <Modal open={creating} title="Add vendor" subtitle="Supply partner details." onClose={() => setCreating(false)} wide
        footer={<><Button onClick={() => setCreating(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('vendor-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Save vendor</Button></>}>
        <form id="vendor-form" className="form-grid" onSubmit={submit}>
          <Field label="Name"><Input required value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} /></Field>
          <Field label="Category"><Select value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}>{['LIGHTING', 'SOUND', 'STAGING', 'VIDEO', 'LOGISTICS', 'SECURITY', 'CATERING', 'OTHER'].map((category) => <option key={category}>{category}</option>)}</Select></Field>
          <Field label="Contact name"><Input value={form.contactName} onChange={(event) => setForm({ ...form, contactName: event.target.value })} /></Field>
          <Field label="Email"><Input type="email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} /></Field>
          <Field label="Phone"><Input value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} /></Field>
          <Field label="Rating (0-5)"><Input type="number" step="0.1" min="0" max="5" value={form.rating} onChange={(event) => setForm({ ...form, rating: Number(event.target.value) })} /></Field>
          <Field label="Payment terms"><Select value={form.paymentTerms} onChange={(event) => setForm({ ...form, paymentTerms: event.target.value })}>{['NET_15', 'NET_30', 'NET_45', 'NET_60', 'DUE_ON_RECEIPT'].map((term) => <option key={term}>{term}</option>)}</Select></Field>
          <Field label="Active"><Select value={form.active ? 'true' : 'false'} onChange={(event) => setForm({ ...form, active: event.target.value === 'true' })}><option value="true">Active</option><option value="false">Inactive</option></Select></Field>
          <div className="span-2"><Field label="Notes"><Textarea value={form.notes} onChange={(event) => setForm({ ...form, notes: event.target.value })} /></Field></div>
        </form>
      </Modal>
    </div>
  );
}
