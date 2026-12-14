import { Box, Copy, Eye, EyeOff, Layers, Lock, Plus, RotateCcw, Save, Send, Trash2, Unlock } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { api } from '../lib/api';
import { parseJson } from '../lib/format';
import type { SceneGraph, SceneObject, Stage, StageLayout } from '../lib/types';
import { StageScene } from '../three/StageScene';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Button, Disclaimer, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel,
  SectionTitle, Select, Textarea,
} from '../components/ui';

const palette = [
  { type: 'TRUSS', color: '#7c5cff', label: 'Truss span' },
  { type: 'RISER', color: '#22d3ee', label: 'Riser' },
  { type: 'LED_WALL', color: '#ff3d81', label: 'LED wall' },
  { type: 'BACKDROP', color: '#5cf2a4', label: 'Backdrop' },
  { type: 'PODIUM', color: '#ffb020', label: 'Podium' },
  { type: 'SPEAKER', color: '#a3b1d6', label: 'Speaker stack' },
];

function uid() {
  return typeof crypto !== 'undefined' && 'randomUUID' in crypto ? crypto.randomUUID() : `obj-${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

function makeObject(assetType: string, color: string, index: number): SceneObject {
  return {
    id: uid(),
    name: `${assetType.toLowerCase().replace(/_/g, ' ')} ${index + 1}`,
    type: 'SET_PIECE',
    assetType,
    position: { x: (index % 4) * 3 - 4.5, y: 0.5, z: Math.floor(index / 4) * 2 - 2 },
    rotation: { x: 0, y: 0, z: 0 },
    scale: { x: 1, y: 1, z: 1 },
    width: assetType === 'LED_WALL' ? 6 : 3,
    height: assetType === 'LED_WALL' ? 4 : 1,
    depth: 1.2,
    colorHex: color,
    locked: false,
    hidden: false,
  };
}

export function StageDesignerPage() {
  const toast = useToast();
  const stages = useFetch(() => api.get<Stage[]>('/api/stages'));
  const [stageId, setStageId] = useState('');
  const activeStageId = stageId || stages.data?.[0]?.id || '';
  const layouts = useFetch(
    () => api.get<StageLayout[]>(`/api/stages/${activeStageId}/layouts`),
    [activeStageId],
    Boolean(activeStageId),
  );
  const [layoutId, setLayoutId] = useState('');
  const activeLayout = layouts.data?.find((layout) => layout.id === layoutId)
    ?? layouts.data?.find((layout) => layout.current)
    ?? layouts.data?.[0]
    ?? null;
  const [objects, setObjects] = useState<SceneObject[]>([]);
  const [selectedObjectId, setSelectedObjectId] = useState<string | null>(null);
  const [dirty, setDirty] = useState(false);
  const [saving, setSaving] = useState(false);
  const [customizing, setCustomizing] = useState(false);
  const [objectForm, setObjectForm] = useState({ name: '', assetType: 'TRUSS', color: '#7c5cff' });

  const activeStage = stages.data?.find((stage) => stage.id === activeStageId);

  useEffect(() => {
    const graph = parseJson<SceneGraph>(activeLayout?.sceneGraphJson, { objects: [] });
    setObjects(graph.objects ?? []);
    setSelectedObjectId(graph.objects?.[0]?.id ?? null);
    setDirty(false);
  }, [activeLayout?.id, activeLayout?.sceneGraphJson]);

  const selectedObject = useMemo(
    () => objects.find((object) => object.id === selectedObjectId) ?? null,
    [objects, selectedObjectId],
  );

  function updateObject(patch: Partial<SceneObject>) {
    if (!selectedObject) return;
    setObjects((current) => current.map((object) => object.id === selectedObject.id ? { ...object, ...patch } : object));
    setDirty(true);
  }

  function addObject(assetType: string, color: string) {
    const object = makeObject(assetType, color, objects.length);
    setObjects((current) => [...current, object]);
    setSelectedObjectId(object.id);
    setDirty(true);
  }

  function removeObject(id: string) {
    setObjects((current) => current.filter((object) => object.id !== id));
    setSelectedObjectId((current) => current === id ? null : current);
    setDirty(true);
  }

  function duplicateObject(object: SceneObject) {
    const clone: SceneObject = { ...object, id: uid(), name: `${object.name} copy`, position: { x: (object.position?.x ?? 0) + 1.5, y: object.position?.y ?? 0.5, z: object.position?.z ?? 0 } };
    setObjects((current) => [...current, clone]);
    setSelectedObjectId(clone.id);
    setDirty(true);
  }

  async function saveLayout() {
    if (!activeLayout) return;
    setSaving(true);
    try {
      const graph: SceneGraph = {
        version: '2.0',
        objects,
        environment: { gridSize: activeStage?.gridSize ?? 1, snapEnabled: true, background: '#05060a' },
        notices: ['Simulated layout visualization.'],
      };
      await api.put(`/api/layouts/${activeLayout.id}`, { ...activeLayout, sceneGraphJson: JSON.stringify(graph) });
      toast.push('Layout saved', 'success');
      setDirty(false);
      layouts.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Save failed', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function createVersion() {
    if (!activeLayout) return;
    setSaving(true);
    try {
      const graph = JSON.stringify({ version: '2.0', objects });
      await api.post(`/api/layouts/${activeLayout.id}/versions`, { name: `${activeLayout.name} · snapshot`, sceneGraphJson: graph });
      toast.push('New revision created', 'success');
      layouts.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Version failed', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function createLayout() {
    if (!activeStageId) return;
    try {
      const graph = JSON.stringify({ version: '2.0', objects: [] });
      const created = await api.post<StageLayout>(`/api/stages/${activeStageId}/layouts`, { name: 'Concept A', sceneGraphJson: graph });
      toast.push('Layout created', 'success');
      setLayoutId(created.id);
      layouts.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not create layout', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="3D SCENE WORKBENCH"
        title="Stage Designer"
        description="Compose stage geometry on a metric grid, revision layouts and preview them in a cinematic 3D twin."
        actions={
          <>
            <Select value={stageId || activeStageId} onChange={(event) => { setStageId(event.target.value); setLayoutId(''); }} style={{ maxWidth: 220 }}>
              {stages.data?.map((stage) => <option key={stage.id} value={stage.id}>{stage.name}</option>)}
            </Select>
            {activeLayout && <Button onClick={createVersion} loading={saving}><Send size={14} /> New revision</Button>}
            <Button variant="primary" onClick={saveLayout} disabled={!dirty || !activeLayout} loading={saving}><Save size={15} /> Save layout</Button>
          </>
        }
      />

      {stages.error && <ErrorState message={stages.error} onRetry={stages.reload} />}
      {stages.loading && <Loader label="Loading stages" />}
      {!stages.loading && !activeStageId && <EmptyState title="No stages available" description="Register a stage before designing a layout." />}

      {activeStageId && (
        <div className="studio">
          <aside className="studio-side">
            <Panel>
              <SectionTitle title="Asset palette" subtitle="Click to drop on stage" />
              <div className="stack" style={{ gap: 7 }}>
                {palette.map((asset) => (
                  <button key={asset.type} type="button" className="asset-item" onClick={() => addObject(asset.type, asset.color)}>
                    <span className="asset-swatch" style={{ background: `${asset.color}33`, borderColor: `${asset.color}88` }} />
                    <div><strong>{asset.label}</strong><span>{asset.type}</span></div>
                  </button>
                ))}
                <button type="button" className="asset-item" onClick={() => setCustomizing(true)}>
                  <span className="asset-swatch" style={{ background: 'rgba(255,255,255,.06)' }} />
                  <div><strong>Custom piece</strong><span>define geometry</span></div>
                </button>
              </div>
            </Panel>
            <Panel>
              <SectionTitle title="Layouts" subtitle={`${layouts.data?.length ?? 0} revisions`} />
              <div className="stack" style={{ gap: 6 }}>
                {layouts.data?.map((layout) => (
                  <button key={layout.id} type="button" className={`asset-item ${activeLayout?.id === layout.id ? 'asset-item-active' : ''}`} onClick={() => setLayoutId(layout.id)}>
                    <div style={{ flex: 1 }}><strong>{layout.name}</strong><span>rev {layout.revision} {layout.current ? '· current' : ''}</span></div>
                    {layout.current && <span className="badge badge-positive"><span className="badge-dot" /></span>}
                  </button>
                ))}
                {layouts.data?.length === 0 && <Button onClick={createLayout}><Plus size={14} /> Create layout</Button>}
              </div>
            </Panel>
          </aside>

          <section className="stack">
            <StageScene accent={selectedObject?.colorHex ?? '#7c5cff'} objects={objects} />
            <Panel>
              <SectionTitle title="Scene graph" subtitle={`${objects.length} objects · ${dirty ? 'unsaved changes' : 'saved'}`} action={<span className="mono tiny muted">{activeStage?.name} · grid {activeStage?.gridSize ?? 1} m</span>} />
              <div className="table-wrap">
                <table className="table">
                  <thead><tr><th>Object</th><th>Type</th><th>Position</th><th>Size</th><th>State</th><th /></tr></thead>
                  <tbody>
                    {objects.map((object) => (
                      <tr key={object.id} className="row-click" onClick={() => setSelectedObjectId(object.id)}>
                        <td className="strong">{object.name}</td>
                        <td><span className="chip"><span className="color-dot" style={{ color: object.colorHex }} /> {object.assetType ?? object.type}</span></td>
                        <td className="mono tiny">{(object.position?.x ?? 0).toFixed(1)}, {(object.position?.y ?? 0).toFixed(1)}, {(object.position?.z ?? 0).toFixed(1)}</td>
                        <td className="mono tiny">{object.width ?? 1} × {object.height ?? 1} × {object.depth ?? 1}</td>
                        <td>{object.locked ? <Lock size={13} /> : <Unlock size={13} />} {object.hidden ? <EyeOff size={13} /> : <Eye size={13} />}</td>
                        <td>
                          <div className="row" style={{ gap: 4 }}>
                            <button type="button" className="icon-btn" onClick={(event) => { event.stopPropagation(); duplicateObject(object); }}><Copy size={13} /></button>
                            <button type="button" className="icon-btn" onClick={(event) => { event.stopPropagation(); removeObject(object.id); }}><Trash2 size={13} /></button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Panel>
          </section>

          <aside className="studio-side">
            <Panel>
              <SectionTitle title="Inspector" subtitle={selectedObject ? selectedObject.name : 'Select an object'} action={selectedObject ? <Box size={16} className="accent" /> : <Layers size={16} className="muted" />} />
              {selectedObject ? (
                <div className="stack" style={{ gap: 10 }}>
                  <Field label="Name"><Input value={selectedObject.name} onChange={(event) => updateObject({ name: event.target.value })} /></Field>
                  <div className="form-grid">
                    <Field label="X"><Input type="number" step="0.1" value={selectedObject.position?.x ?? 0} onChange={(event) => updateObject({ position: { ...selectedObject.position!, x: Number(event.target.value) } })} /></Field>
                    <Field label="Y"><Input type="number" step="0.1" value={selectedObject.position?.y ?? 0} onChange={(event) => updateObject({ position: { ...selectedObject.position!, y: Number(event.target.value) } })} /></Field>
                    <Field label="Z"><Input type="number" step="0.1" value={selectedObject.position?.z ?? 0} onChange={(event) => updateObject({ position: { ...selectedObject.position!, z: Number(event.target.value) } })} /></Field>
                    <Field label="Rotate Y°"><Input type="number" step="5" value={selectedObject.rotation?.y ?? 0} onChange={(event) => updateObject({ rotation: { ...selectedObject.rotation!, y: Number(event.target.value) } })} /></Field>
                    <Field label="Width"><Input type="number" step="0.5" value={selectedObject.width ?? 1} onChange={(event) => updateObject({ width: Number(event.target.value) })} /></Field>
                    <Field label="Height"><Input type="number" step="0.5" value={selectedObject.height ?? 1} onChange={(event) => updateObject({ height: Number(event.target.value) })} /></Field>
                    <Field label="Depth"><Input type="number" step="0.5" value={selectedObject.depth ?? 1} onChange={(event) => updateObject({ depth: Number(event.target.value) })} /></Field>
                    <Field label="Color"><Input type="color" value={selectedObject.colorHex ?? '#7c5cff'} onChange={(event) => updateObject({ colorHex: event.target.value })} /></Field>
                  </div>
                  <div className="row" style={{ gap: 8 }}>
                    <Button className="btn-sm" onClick={() => updateObject({ locked: !selectedObject.locked })}>{selectedObject.locked ? <Unlock size={13} /> : <Lock size={13} />} {selectedObject.locked ? 'Unlock' : 'Lock'}</Button>
                    <Button className="btn-sm" onClick={() => updateObject({ hidden: !selectedObject.hidden })}>{selectedObject.hidden ? <Eye size={13} /> : <EyeOff size={13} />} {selectedObject.hidden ? 'Show' : 'Hide'}</Button>
                    <Button className="btn-sm" onClick={() => duplicateObject(selectedObject)}><Copy size={13} /> Clone</Button>
                  </div>
                </div>
              ) : (
                <div className="muted small">Pick an object from the palette or scene graph to edit transform values.</div>
              )}
            </Panel>
            <Panel>
              <SectionTitle title="Stage" subtitle="Geometric envelope" />
              <div className="detail-list">
                <li><span>Width</span><strong>{activeStage?.width ?? '—'} m</strong></li>
                <li><span>Depth</span><strong>{activeStage?.depth ?? '—'} m</strong></li>
                <li><span>Height</span><strong>{activeStage?.height ?? '—'} m</strong></li>
                <li><span>Type</span><strong>{activeStage?.stageType ?? '—'}</strong></li>
                <li><span>Layout revision</span><strong>{activeLayout?.revision ?? '—'}</strong></li>
              </div>
              <Button className="mt-3" onClick={() => { setObjects([]); setDirty(true); }}><RotateCcw size={14} /> Clear scene</Button>
            </Panel>
            <Disclaimer>Layout visualization only — not a certified rigging or safety simulation.</Disclaimer>
          </aside>
        </div>
      )}

      <Modal open={customizing} title="Custom set piece" subtitle="Add bespoke geometry." onClose={() => setCustomizing(false)}
        footer={<><Button onClick={() => setCustomizing(false)}>Cancel</Button><Button variant="primary" onClick={() => { addObject(objectForm.assetType, objectForm.color); setCustomizing(false); }}>Add to scene</Button></>}>
        <Field label="Name"><Input value={objectForm.name} onChange={(event) => setObjectForm({ ...objectForm, name: event.target.value })} placeholder="Hero platform" /></Field>
        <Field label="Type"><Select value={objectForm.assetType} onChange={(event) => setObjectForm({ ...objectForm, assetType: event.target.value })}>{['TRUSS', 'RISER', 'LED_WALL', 'BACKDROP', 'PODIUM', 'SPEAKER', 'CUSTOM'].map((type) => <option key={type}>{type}</option>)}</Select></Field>
        <Field label="Color"><Input type="color" value={objectForm.color} onChange={(event) => setObjectForm({ ...objectForm, color: event.target.value })} /></Field>
        <Textarea placeholder="Designer notes (not stored in geometry)" />
      </Modal>
    </div>
  );
}
