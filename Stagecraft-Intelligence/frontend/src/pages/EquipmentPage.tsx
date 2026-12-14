import { Package, Plus, RefreshCw, Wrench } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { compactCurrency, formatDate, titleCase } from '../lib/format';
import type { EquipmentAsset, MaintenanceRecord, ShowProduction } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel, SectionTitle,
  Select, Stat, Tabs, Textarea,
} from '../components/ui';

export function EquipmentPage() {
  const toast = useToast();
  const equipment = useFetch(() => api.get<EquipmentAsset[]>('/api/equipment'));
  const maintenance = useFetch(() => api.get<MaintenanceRecord[]>('/api/maintenance'));
  const productions = useFetch(() => api.get<ShowProduction[]>('/api/productions'));
  const [tab, setTab] = useState<'inventory' | 'maintenance'>('inventory');
  const [assetModal, setAssetModal] = useState(false);
  const [maintModal, setMaintModal] = useState(false);
  const [allocateTarget, setAllocateTarget] = useState<EquipmentAsset | null>(null);
  const [productionId, setProductionId] = useState('');
  const [saving, setSaving] = useState(false);
  const [assetForm, setAssetForm] = useState({
    name: '', assetTag: '', category: 'LIGHTING', manufacturer: '', model: '', condition: 'GOOD', status: 'AVAILABLE',
    location: 'Warehouse A', dailyRate: 120, replacementValue: 8000, notes: '',
  });
  const [maintForm, setMaintForm] = useState({ equipmentId: '', type: 'PREVENTIVE', status: 'SCHEDULED', performedAt: '', nextDueAt: '', technician: '', cost: 0, notes: '' });

  const totalValue = equipment.data?.reduce((sum, asset) => sum + (asset.replacementValue ?? 0), 0) ?? 0;
  const inUse = equipment.data?.filter((asset) => asset.status === 'ALLOCATED' || asset.status === 'RENTED_OUT' || asset.status === 'IN_MAINTENANCE').length ?? 0;
  const needsService = equipment.data?.filter((asset) => asset.condition === 'POOR' || asset.condition === 'FAIR').length ?? 0;

  async function submitAsset(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<EquipmentAsset>('/api/equipment', {
        ...assetForm, dailyRate: Number(assetForm.dailyRate), replacementValue: Number(assetForm.replacementValue),
      });
      toast.push('Asset added', 'success');
      setAssetModal(false);
      equipment.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not add asset', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function submitMaintenance(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<MaintenanceRecord>('/api/maintenance', { ...maintForm, cost: Number(maintForm.cost) });
      toast.push('Maintenance logged', 'success');
      setMaintModal(false);
      maintenance.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not log maintenance', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function allocate() {
    if (!allocateTarget || !productionId) return;
    try {
      await api.post(`/api/equipment/${allocateTarget.id}/allocate?productionId=${productionId}`);
      toast.push('Asset allocated', 'success');
      setAllocateTarget(null);
      equipment.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Allocation failed', 'error');
    }
  }

  async function release(asset: EquipmentAsset) {
    try {
      await api.post(`/api/equipment/${asset.id}/release`);
      toast.push('Asset released', 'success');
      equipment.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Release failed', 'error');
    }
  }

  async function completeMaintenance(record: MaintenanceRecord) {
    try {
      await api.post(`/api/maintenance/${record.id}/complete`);
      toast.push('Maintenance completed', 'success');
      maintenance.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Completion failed', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="FLEET & MAINTENANCE"
        title="Equipment"
        description="Every fixture, console, rigging motor and speaker — tracked from warehouse to strike."
        actions={
          <>
            <Button onClick={() => setMaintModal(true)}><Wrench size={14} /> Log maintenance</Button>
            <Button variant="primary" onClick={() => setAssetModal(true)}><Plus size={15} /> Add asset</Button>
          </>
        }
      />

      <div className="kpi-grid" style={{ marginBottom: 18 }}>
        <Stat label="Assets" value={equipment.data?.length ?? 0} hint={`${inUse} allocated`} icon={<Package size={16} />} accent="#7c5cff" />
        <Stat label="Replacement value" value={compactCurrency(totalValue)} hint="insured fleet" icon={<Package size={16} />} accent="#22d3ee" />
        <Stat label="Service watch" value={needsService} hint="fair or poor condition" icon={<Wrench size={16} />} accent="#ffb020" />
        <Stat label="Open maintenance" value={maintenance.data?.filter((record) => record.status !== 'COMPLETED').length ?? 0} hint="scheduled jobs" icon={<Wrench size={16} />} accent="#ff3d81" />
      </div>

      <div className="row between wrap" style={{ marginBottom: 14 }}>
        <Tabs tabs={[{ id: 'inventory', label: 'Inventory', count: equipment.data?.length }, { id: 'maintenance', label: 'Maintenance', count: maintenance.data?.length }]} active={tab} onChange={setTab} />
        <Button className="btn-sm" onClick={() => { equipment.reload(); maintenance.reload(); }}><RefreshCw size={13} /> Refresh</Button>
      </div>

      {(equipment.error || maintenance.error) && <ErrorState message={equipment.error ?? maintenance.error ?? ''} onRetry={equipment.reload} />}
      {equipment.loading ? <Loader label="Loading fleet" /> : tab === 'inventory' ? (
        <Panel style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Asset</th><th>Category</th><th>Condition</th><th>Status</th><th>Location</th><th>Day rate</th><th /></tr></thead>
              <tbody>
                {equipment.data?.map((asset) => (
                  <tr key={asset.id}>
                    <td className="strong">{asset.name}<div className="sub">{asset.assetTag} · {asset.manufacturer} {asset.model}</div></td>
                    <td>{titleCase(asset.category)}</td>
                    <td><Badge value={asset.condition} /></td>
                    <td><Badge value={asset.status} dot /></td>
                    <td className="small">{asset.location ?? '—'}<div className="sub">Serviced {formatDate(asset.lastServicedAt)}</div></td>
                    <td className="mono">${asset.dailyRate ?? 0}</td>
                    <td>
                      <div className="row" style={{ gap: 6 }}>
                        {(asset.status === 'AVAILABLE' || asset.status === 'ALLOCATED') ? (
                          <Button className="btn-sm" onClick={() => setAllocateTarget(asset)}>Allocate</Button>
                        ) : (
                          <Button className="btn-sm" onClick={() => release(asset)}>Release</Button>
                        )}
                        <Button className="btn-sm" onClick={() => { setMaintForm({ ...maintForm, equipmentId: asset.id }); setMaintModal(true); }}><Wrench size={13} /></Button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {equipment.data?.length === 0 && <div style={{ padding: 18 }}><EmptyState title="No equipment" description="Register the first asset." action={<Button variant="primary" onClick={() => setAssetModal(true)}>Add asset</Button>} /></div>}
        </Panel>
      ) : (
        <Panel style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Asset</th><th>Type</th><th>Performed</th><th>Next due</th><th>Technician</th><th>Cost</th><th>Status</th><th /></tr></thead>
              <tbody>
                {maintenance.data?.map((record) => (
                  <tr key={record.id}>
                    <td className="strong">{equipment.data?.find((asset) => asset.id === record.equipmentId)?.name ?? record.equipmentId.slice(0, 8)}</td>
                    <td>{titleCase(record.type)}</td>
                    <td className="mono tiny">{formatDate(record.performedAt)}</td>
                    <td className="mono tiny">{formatDate(record.nextDueAt)}</td>
                    <td>{record.technician ?? '—'}</td>
                    <td className="mono">{compactCurrency(record.cost)}</td>
                    <td><Badge value={record.status} dot /></td>
                    <td>{record.status !== 'COMPLETED' && <Button className="btn-sm" onClick={() => completeMaintenance(record)}>Complete</Button>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {maintenance.data?.length === 0 && <div style={{ padding: 18 }}><EmptyState title="No maintenance records" description="Log preventive work and inspections." action={<Button variant="primary" onClick={() => setMaintModal(true)}>Log maintenance</Button>} /></div>}
        </Panel>
      )}

      <Modal open={assetModal} title="Add equipment" subtitle="Inventory entry for the fleet." onClose={() => setAssetModal(false)} wide
        footer={<><Button onClick={() => setAssetModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('asset-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Save asset</Button></>}>
        <form id="asset-form" className="form-grid" onSubmit={submitAsset}>
          <Field label="Name"><Input required value={assetForm.name} onChange={(event) => setAssetForm({ ...assetForm, name: event.target.value })} placeholder="Robe BMFL #4" /></Field>
          <Field label="Asset tag"><Input value={assetForm.assetTag} onChange={(event) => setAssetForm({ ...assetForm, assetTag: event.target.value })} placeholder="LGT-0042" /></Field>
          <Field label="Category"><Select value={assetForm.category} onChange={(event) => setAssetForm({ ...assetForm, category: event.target.value })}>{['LIGHTING', 'SOUND', 'LED_DISPLAY', 'STAGE_STRUCTURE', 'VIDEO', 'CAMERA', 'CABLE', 'ACCESSORY'].map((category) => <option key={category}>{category}</option>)}</Select></Field>
          <Field label="Condition"><Select value={assetForm.condition} onChange={(event) => setAssetForm({ ...assetForm, condition: event.target.value })}>{['EXCELLENT', 'GOOD', 'FAIR', 'POOR'].map((condition) => <option key={condition}>{condition}</option>)}</Select></Field>
          <Field label="Manufacturer"><Input value={assetForm.manufacturer} onChange={(event) => setAssetForm({ ...assetForm, manufacturer: event.target.value })} /></Field>
          <Field label="Model"><Input value={assetForm.model} onChange={(event) => setAssetForm({ ...assetForm, model: event.target.value })} /></Field>
          <Field label="Status"><Select value={assetForm.status} onChange={(event) => setAssetForm({ ...assetForm, status: event.target.value })}>{['AVAILABLE', 'ALLOCATED', 'IN_MAINTENANCE', 'RENTED_OUT', 'RENTED_IN', 'RETIRED'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <Field label="Location"><Input value={assetForm.location} onChange={(event) => setAssetForm({ ...assetForm, location: event.target.value })} /></Field>
          <Field label="Day rate"><Input type="number" value={assetForm.dailyRate} onChange={(event) => setAssetForm({ ...assetForm, dailyRate: Number(event.target.value) })} /></Field>
          <Field label="Replacement value"><Input type="number" value={assetForm.replacementValue} onChange={(event) => setAssetForm({ ...assetForm, replacementValue: Number(event.target.value) })} /></Field>
          <div className="span-2"><Field label="Notes"><Textarea value={assetForm.notes} onChange={(event) => setAssetForm({ ...assetForm, notes: event.target.value })} /></Field></div>
        </form>
      </Modal>

      <Modal open={maintModal} title="Log maintenance" subtitle="Preventive and corrective service records." onClose={() => setMaintModal(false)} wide
        footer={<><Button onClick={() => setMaintModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('maint-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Save record</Button></>}>
        <form id="maint-form" className="form-grid" onSubmit={submitMaintenance}>
          <Field label="Asset"><Select required value={maintForm.equipmentId} onChange={(event) => setMaintForm({ ...maintForm, equipmentId: event.target.value })}><option value="">Select asset</option>{equipment.data?.map((asset) => <option key={asset.id} value={asset.id}>{asset.name}</option>)}</Select></Field>
          <Field label="Type"><Select value={maintForm.type} onChange={(event) => setMaintForm({ ...maintForm, type: event.target.value })}>{['PREVENTIVE', 'REPAIR', 'INSPECTION', 'CALIBRATION'].map((type) => <option key={type}>{type}</option>)}</Select></Field>
          <Field label="Performed at"><Input type="datetime-local" value={maintForm.performedAt} onChange={(event) => setMaintForm({ ...maintForm, performedAt: event.target.value })} /></Field>
          <Field label="Next due"><Input type="datetime-local" value={maintForm.nextDueAt} onChange={(event) => setMaintForm({ ...maintForm, nextDueAt: event.target.value })} /></Field>
          <Field label="Technician"><Input value={maintForm.technician} onChange={(event) => setMaintForm({ ...maintForm, technician: event.target.value })} /></Field>
          <Field label="Cost"><Input type="number" value={maintForm.cost} onChange={(event) => setMaintForm({ ...maintForm, cost: Number(event.target.value) })} /></Field>
          <Field label="Status"><Select value={maintForm.status} onChange={(event) => setMaintForm({ ...maintForm, status: event.target.value })}>{['SCHEDULED', 'IN_PROGRESS', 'COMPLETED'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <div className="span-2"><Field label="Notes"><Textarea value={maintForm.notes} onChange={(event) => setMaintForm({ ...maintForm, notes: event.target.value })} /></Field></div>
        </form>
      </Modal>

      <Modal open={Boolean(allocateTarget)} title={`Allocate ${allocateTarget?.name ?? ''}`} subtitle="Assign this asset to a production." onClose={() => setAllocateTarget(null)}
        footer={<><Button onClick={() => setAllocateTarget(null)}>Cancel</Button><Button variant="primary" onClick={allocate} disabled={!productionId}>Allocate</Button></>}>
        <Field label="Production"><Select value={productionId} onChange={(event) => setProductionId(event.target.value)}><option value="">Select production</option>{productions.data?.map((production) => <option key={production.id} value={production.id}>{production.name}</option>)}</Select></Field>
      </Modal>

      <SectionTitle title="Maintenance intelligence" subtitle="The AI studio can score failure risk from this history." />
    </div>
  );
}
