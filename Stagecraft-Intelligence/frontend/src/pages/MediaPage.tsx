import { Download, Image as ImageIcon, Plus, Trash2, Upload } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { api, getToken } from '../lib/api';
import { fileSize, formatDate, titleCase } from '../lib/format';
import type { MediaAsset, ShowProduction } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel, Select, Stat, Textarea,
} from '../components/ui';

const categories = ['IMAGE', 'VIDEO', 'AUDIO', 'DOCUMENT', 'MODEL', 'OTHER'];

export function MediaPage() {
  const toast = useToast();
  const media = useFetch(() => api.get<MediaAsset[]>('/api/media'));
  const productions = useFetch(() => api.get<ShowProduction[]>('/api/productions'));
  const [uploading, setUploading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [file, setFile] = useState<File | null>(null);
  const [form, setForm] = useState({ category: 'IMAGE', productionId: '', description: '' });

  const totalBytes = media.data?.reduce((sum, asset) => sum + (asset.size ?? asset.sizeBytes ?? 0), 0) ?? 0;

  async function upload(event: FormEvent) {
    event.preventDefault();
    if (!file) return;
    setSaving(true);
    try {
      const data = new FormData();
      data.append('file', file);
      data.append('category', form.category);
      if (form.productionId) {
        data.append('entityType', 'PRODUCTION');
        data.append('entityId', form.productionId);
      }
      if (form.description) data.append('description', form.description);
      await api.upload<MediaAsset>('/api/media', data);
      toast.push('Asset uploaded', 'success');
      setUploading(false);
      setFile(null);
      setForm({ category: 'IMAGE', productionId: '', description: '' });
      media.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Upload failed', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function download(asset: MediaAsset) {
    try {
      const token = getToken();
      const response = await fetch(`/api/media/${asset.id}/download`, { headers: token ? { Authorization: `Bearer ${token}` } : {} });
      if (!response.ok) throw new Error(`Download failed (${response.status})`);
      const blob = await response.blob();
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement('a');
      anchor.href = url;
      anchor.download = asset.originalName ?? asset.fileName ?? asset.name ?? 'download';
      anchor.click();
      URL.revokeObjectURL(url);
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Download failed', 'error');
    }
  }

  async function remove(asset: MediaAsset) {
    try {
      await api.del(`/api/media/${asset.id}`);
      toast.push('Asset removed', 'success');
      media.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Delete failed', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="PRODUCTION MEDIA"
        title="Media library"
        description="Renders, plots, contracts and references stored in tenant-scoped object storage."
        actions={<Button variant="primary" onClick={() => setUploading(true)}><Plus size={15} /> Upload asset</Button>}
      />

      <div className="kpi-grid" style={{ marginBottom: 18 }}>
        <Stat label="Assets" value={media.data?.length ?? 0} hint="stored files" icon={<ImageIcon size={16} />} accent="#7c5cff" />
        <Stat label="Storage" value={fileSize(totalBytes)} hint="tenant quota usage" icon={<Upload size={16} />} accent="#22d3ee" />
        <Stat label="Categories" value={new Set(media.data?.map((asset) => asset.category)).size} hint="classified" icon={<ImageIcon size={16} />} accent="#ffb020" />
        <Stat label="Linked" value={media.data?.filter((asset) => asset.productionId).length ?? 0} hint="attached to productions" icon={<Download size={16} />} accent="#5cf2a4" />
      </div>

      {media.error && <ErrorState message={media.error} onRetry={media.reload} />}
      {media.loading ? <Loader label="Loading media" /> : (
        <div className="card-grid">
          {media.data?.map((asset) => (
            <div key={asset.id} className="item-card" style={{ '--card-accent': '#22d3ee' } as React.CSSProperties}>
              <div className="item-card-head">
                <div><h3>{asset.originalName ?? asset.fileName ?? asset.name ?? 'Untitled asset'}</h3><p>{titleCase(asset.category)} · {fileSize(asset.size ?? asset.sizeBytes)}</p></div>
                <Badge value={asset.category} />
              </div>
              <div className="detail-list">
                <li><span>Type</span><strong className="mono tiny">{asset.contentType ?? '—'}</strong></li>
                <li><span>Uploaded</span><strong>{formatDate(asset.createdAt)}</strong></li>
                <li><span>Production</span><strong>{productions.data?.find((production) => production.id === (asset.entityId ?? asset.productionId))?.name ?? '—'}</strong></li>
              </div>
              <div className="row" style={{ gap: 6 }}>
                <Button className="btn-sm" onClick={() => download(asset)}><Download size={13} /> Download</Button>
                <Button className="btn-sm btn-danger" onClick={() => remove(asset)}><Trash2 size={13} /></Button>
              </div>
            </div>
          ))}
          {media.data?.length === 0 && <EmptyState title="No media" description="Upload renders, plots and contracts." action={<Button variant="primary" onClick={() => setUploading(true)}>Upload asset</Button>} />}
        </div>
      )}

      <Modal open={uploading} title="Upload media" subtitle="Files are stored under the tenant storage root." onClose={() => setUploading(false)} wide
        footer={<><Button onClick={() => setUploading(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('media-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Upload</Button></>}>
        <form id="media-form" className="stack" onSubmit={upload}>
          <Field label="File" hint="The uploaded file name is preserved automatically.">
            <input className="input" type="file" required onChange={(event) => setFile(event.target.files?.[0] ?? null)} />
          </Field>
          <div className="form-grid">
            <Field label="Category"><Select value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}>{categories.map((category) => <option key={category}>{category}</option>)}</Select></Field>
            <Field label="Production"><Select value={form.productionId} onChange={(event) => setForm({ ...form, productionId: event.target.value })}><option value="">Unlinked</option>{productions.data?.map((production) => <option key={production.id} value={production.id}>{production.name}</option>)}</Select></Field>
          </div>
          <Field label="Notes"><Textarea value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} /></Field>
        </form>
      </Modal>
    </div>
  );
}
