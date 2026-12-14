import { CheckCircle2, Filter, Lightbulb, Plus, Zap } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { titleCase } from '../lib/format';
import type { LightingCue, LightingFixture, LightingPreset, ShowProduction, Stage } from '../lib/types';
import { StageScene } from '../three/StageScene';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, Disclaimer, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel,
  ProgressBar, SectionTitle, Select, Tabs, Textarea,
} from '../components/ui';

export function LightingPage() {
  const toast = useToast();
  const stages = useFetch(() => api.get<Stage[]>('/api/stages'));
  const productions = useFetch(() => api.get<ShowProduction[]>('/api/productions'));
  const notice = useFetch(() => api.get<{ disclaimer?: string; standard?: string }>('/api/lighting/simulation-notice'));
  const [stageId, setStageId] = useState('');
  const activeStageId = stageId || stages.data?.[0]?.id || '';
  const [productionId, setProductionId] = useState('');
  const activeProductionId = productionId || productions.data?.[0]?.id || '';
  const fixtures = useFetch(
    () => api.get<LightingFixture[]>(`/api/fixtures${activeStageId ? `?stageId=${activeStageId}` : ''}`),
    [activeStageId],
    Boolean(activeStageId),
  );
  const presets = useFetch(
    () => api.get<LightingPreset[]>(`/api/presets${activeStageId ? `?stageId=${activeStageId}` : ''}`),
    [activeStageId],
    Boolean(activeStageId),
  );
  const cues = useFetch(
    () => api.get<LightingCue[]>(`/api/cues${activeProductionId ? `?productionId=${activeProductionId}` : ''}`),
    [activeProductionId],
    Boolean(activeProductionId),
  );
  const [tab, setTab] = useState<'fixtures' | 'presets' | 'cues'>('fixtures');
  const [accent, setAccent] = useState('#7c5cff');
  const [intensity, setIntensity] = useState(78);
  const [fixtureModal, setFixtureModal] = useState(false);
  const [presetModal, setPresetModal] = useState(false);
  const [cueModal, setCueModal] = useState(false);
  const [saving, setSaving] = useState(false);
  const [fixtureForm, setFixtureForm] = useState({
    name: '', manufacturer: 'Robe', model: 'BMFL', fixtureType: 'MOVING_HEAD', dmxUniverse: 1, dmxAddress: 1,
    powerWatts: 1200, positionX: 0, positionY: 7, positionZ: -5, colorHex: '#7c5cff', intensity: 80,
  });
  const [presetForm, setPresetForm] = useState({ name: '', description: '', colorHex: '#7c5cff', favorite: true });
  const [cueForm, setCueForm] = useState({ label: '', cueNumber: 1, fadeSeconds: 2, startOffsetSeconds: 0, notes: '' });

  const activeFixtures = fixtures.data ?? [];
  const activePreset = presets.data?.find((preset) => preset.colorHex === accent);

  async function submitFixture(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<LightingFixture>('/api/fixtures', { ...fixtureForm, stageId: activeStageId });
      toast.push('Fixture added to rig', 'success');
      setFixtureModal(false);
      fixtures.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not add fixture', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function submitPreset(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<LightingPreset>('/api/presets', { ...presetForm, stageId: activeStageId, configJson: JSON.stringify({ intensity, fixtures: activeFixtures.map((fixture) => fixture.id) }) });
      toast.push('Look saved', 'success');
      setPresetModal(false);
      presets.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not save preset', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function submitCue(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<LightingCue>('/api/cues', { ...cueForm, productionId: activeProductionId, presetId: activePreset?.id ?? null });
      toast.push('Cue added', 'success');
      setCueModal(false);
      cues.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not add cue', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function testFixture(fixture: LightingFixture) {
    try {
      await api.post(`/api/fixtures/${fixture.id}/test`);
      setAccent(fixture.colorHex ?? '#7c5cff');
      setIntensity(fixture.intensity ?? 80);
      toast.push(`Testing ${fixture.name}`, 'info');
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Test pulse failed', 'error');
    }
  }

  async function approveCue(cue: LightingCue) {
    try {
      await api.post(`/api/cues/${cue.id}/approve`);
      toast.push('Cue approved', 'success');
      cues.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Approval failed', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="LIGHTING STUDIO"
        title="Lighting"
        description="Rigs, looks and cue stacks — rendered as simulated beams over the stage twin."
        actions={
          <>
            <Select value={stageId || activeStageId} onChange={(event) => setStageId(event.target.value)} style={{ maxWidth: 200 }}>
              {stages.data?.map((stage) => <option key={stage.id} value={stage.id}>{stage.name}</option>)}
            </Select>
            <Button onClick={() => setPresetModal(true)}><Lightbulb size={14} /> Save look</Button>
            <Button variant="primary" onClick={() => setFixtureModal(true)}><Plus size={15} /> Add fixture</Button>
          </>
        }
      />

      <div className="two-col">
        <div className="stack">
          <StageScene accent={accent} intensity={intensity} />
          <Panel className="row between wrap" style={{ padding: 14 }}>
            <div className="row" style={{ gap: 14 }}>
              <span className="badge badge-positive"><span className="badge-dot" /> PREVIEW ENGINE</span>
              <span className="small muted">{activeFixtures.length} fixtures loaded</span>
              <span className="mono tiny muted">accent {accent.toUpperCase()}</span>
            </div>
            <div className="row" style={{ gap: 10 }}>
              <span className="mono tiny muted">INTENSITY</span>
              <input type="range" min={0} max={100} value={intensity} onChange={(event) => setIntensity(Number(event.target.value))} style={{ width: 140 }} />
              <strong className="mono small">{intensity}%</strong>
            </div>
          </Panel>
          <Disclaimer>{notice.data?.disclaimer ?? 'Lighting previews are simulations, not validated photometric calculations. Visual preview does not validate DMX levels, power load, heat or photometric output.'}</Disclaimer>
        </div>

        <div className="stack">
          <Panel>
            <SectionTitle title="Active look" subtitle="Palette from presets and fixtures" />
            <div className="row wrap" style={{ gap: 8 }}>
              {(presets.data ?? []).map((preset) => (
                <button key={preset.id} type="button" className="asset-item" style={{ width: 'auto', padding: '7px 10px' }} onClick={() => setAccent(preset.colorHex ?? '#7c5cff')}>
                  <span className="asset-swatch" style={{ background: preset.colorHex ?? '#7c5cff', width: 16, height: 16 }} />
                  <strong style={{ fontSize: 11 }}>{preset.name}</strong>
                </button>
              ))}
              {['#7c5cff', '#22d3ee', '#ff3d81', '#5cf2a4', '#ffb020', '#ffffff'].map((swatch) => (
                <button key={swatch} type="button" aria-label={`Set accent ${swatch}`} onClick={() => setAccent(swatch)} style={{ width: 28, height: 28, borderRadius: 8, background: swatch, border: accent === swatch ? '2px solid #fff' : '1px solid rgba(255,255,255,.2)', cursor: 'pointer' }} />
              ))}
            </div>
            <div className="detail-list mt-3">
              <li><span>Fixtures</span><strong>{activeFixtures.length}</strong></li>
              <li><span>Total load</span><strong>{activeFixtures.reduce((sum, fixture) => sum + (fixture.powerWatts ?? 0), 0).toLocaleString()} W</strong></li>
              <li><span>Cue stack</span><strong>{cues.data?.length ?? 0} cues</strong></li>
              <li><span>Approved</span><strong>{cues.data?.filter((cue) => cue.approved).length ?? 0}</strong></li>
            </div>
            <div className="mt-3">
              <ProgressBar value={cues.data?.length ? ((cues.data.filter((cue) => cue.approved).length / cues.data.length) * 100) : 0} />
            </div>
          </Panel>

          <Panel>
            <SectionTitle title="Production cue list" subtitle="Approve cues before the show" action={<Select value={productionId || activeProductionId} onChange={(event) => setProductionId(event.target.value)} style={{ maxWidth: 170 }}>{productions.data?.map((production) => <option key={production.id} value={production.id}>{production.name}</option>)}</Select>} />
            <div className="stack" style={{ gap: 8 }}>
              {cues.data?.slice(0, 6).map((cue) => (
                <div key={cue.id} className="row between" style={{ padding: '7px 0', borderBottom: '1px solid rgba(255,255,255,.05)' }}>
                  <div>
                    <strong className="small">Q{cue.cueNumber ?? '—'} · {cue.label ?? 'Untitled cue'}</strong>
                    <div className="tiny muted mono">fade {cue.fadeSeconds ?? 0}s · offset {cue.startOffsetSeconds ?? 0}s</div>
                  </div>
                  {cue.approved ? <Badge value="APPROVED" /> : <Button className="btn-sm" onClick={() => approveCue(cue)}><CheckCircle2 size={13} /> Approve</Button>}
                </div>
              ))}
              {cues.data?.length === 0 && <span className="muted small">No cues for this production.</span>}
              <Button onClick={() => setCueModal(true)}><Plus size={14} /> Add cue</Button>
            </div>
          </Panel>
        </div>
      </div>

      <div className="row between wrap mt-4" style={{ marginBottom: 12 }}>
        <Tabs
          tabs={[
            { id: 'fixtures', label: 'Fixtures', count: fixtures.data?.length },
            { id: 'presets', label: 'Presets', count: presets.data?.length },
            { id: 'cues', label: 'Cues', count: cues.data?.length },
          ]}
          active={tab}
          onChange={setTab}
        />
        <span className="mono tiny muted"><Filter size={11} /> {titleCase(activeStageId ? 'filtered by stage' : 'all stages')}</span>
      </div>

      {(fixtures.error || presets.error) && <ErrorState message={fixtures.error ?? presets.error ?? ''} onRetry={fixtures.reload} />}
      {fixtures.loading && <Loader label="Loading rig" />}

      {tab === 'fixtures' && (
        <Panel style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Fixture</th><th>Type</th><th>DMX</th><th>Position</th><th>Power</th><th>Color</th><th /></tr></thead>
              <tbody>
                {activeFixtures.map((fixture) => (
                  <tr key={fixture.id}>
                    <td className="strong">{fixture.name}<div className="sub">{fixture.manufacturer} {fixture.model}</div></td>
                    <td>{titleCase(fixture.fixtureType)}</td>
                    <td className="mono">{fixture.dmxUniverse}.{fixture.dmxAddress}</td>
                    <td className="mono tiny">{fixture.positionX ?? 0}, {fixture.positionY ?? 0}, {fixture.positionZ ?? 0}</td>
                    <td className="mono">{fixture.powerWatts ?? 0} W</td>
                    <td><span className="chip"><span className="color-dot" style={{ color: fixture.colorHex ?? '#7c5cff' }} /> {fixture.colorHex}</span></td>
                    <td><Button className="btn-sm" onClick={() => testFixture(fixture)}><Zap size={13} /> Test</Button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {activeFixtures.length === 0 && <div style={{ padding: 18 }}><EmptyState title="No fixtures on this stage" description="Add a moving head or wash to start the rig." action={<Button variant="primary" onClick={() => setFixtureModal(true)}>Add fixture</Button>} /></div>}
        </Panel>
      )}

      {tab === 'presets' && (
        <div className="card-grid">
          {presets.data?.map((preset) => (
            <button key={preset.id} type="button" className="item-card" style={{ textAlign: 'left', '--card-accent': preset.colorHex ?? '#7c5cff' } as React.CSSProperties} onClick={() => setAccent(preset.colorHex ?? '#7c5cff')}>
              <div className="item-card-head"><h3>{preset.name}</h3><Badge value={preset.favorite ? 'FAVORITE' : 'LOOK'} /></div>
              <p>{preset.description ?? 'No look notes.'}</p>
              <div className="row between mt-2"><span className="mono tiny muted">by {preset.createdBy ?? 'system'}</span><span className="asset-swatch" style={{ background: preset.colorHex ?? '#7c5cff' }} /></div>
            </button>
          ))}
          {presets.data?.length === 0 && <EmptyState title="No presets" description="Capture a look to reuse across cues." action={<Button variant="primary" onClick={() => setPresetModal(true)}>Save look</Button>} />}
        </div>
      )}

      {tab === 'cues' && (
        <Panel style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Q#</th><th>Label</th><th>Fade</th><th>Offset</th><th>Approved by</th><th>Status</th><th /></tr></thead>
              <tbody>
                {cues.data?.map((cue) => (
                  <tr key={cue.id}>
                    <td className="mono strong">{cue.cueNumber ?? '—'}</td>
                    <td>{cue.label ?? 'Untitled cue'}<div className="sub">{cue.notes ?? ''}</div></td>
                    <td className="mono">{cue.fadeSeconds ?? 0}s</td>
                    <td className="mono">{cue.startOffsetSeconds ?? 0}s</td>
                    <td className="small">{cue.approvedBy ?? '—'}</td>
                    <td><Badge value={cue.approved ? 'APPROVED' : 'PENDING'} dot /></td>
                    <td>{!cue.approved && <Button className="btn-sm" onClick={() => approveCue(cue)}><CheckCircle2 size={13} /> Approve</Button>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {cues.data?.length === 0 && <div style={{ padding: 18 }}><EmptyState title="No cues" description="Build the cue stack for this production." action={<Button variant="primary" onClick={() => setCueModal(true)}>Add cue</Button>} /></div>}
        </Panel>
      )}

      <Modal open={fixtureModal} title="Add fixture" subtitle="DMX-aware rig inventory." onClose={() => setFixtureModal(false)} wide
        footer={<><Button onClick={() => setFixtureModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('fixture-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Add fixture</Button></>}>
        <form id="fixture-form" className="form-grid" onSubmit={submitFixture}>
          <Field label="Name"><Input required value={fixtureForm.name} onChange={(event) => setFixtureForm({ ...fixtureForm, name: event.target.value })} placeholder="FH-01" /></Field>
          <Field label="Type"><Select value={fixtureForm.fixtureType} onChange={(event) => setFixtureForm({ ...fixtureForm, fixtureType: event.target.value })}>{['MOVING_HEAD', 'WASH', 'SPOT', 'BEAM', 'STROBE', 'LED_BAR', 'LASER'].map((type) => <option key={type}>{type}</option>)}</Select></Field>
          <Field label="Manufacturer"><Input value={fixtureForm.manufacturer} onChange={(event) => setFixtureForm({ ...fixtureForm, manufacturer: event.target.value })} /></Field>
          <Field label="Model"><Input value={fixtureForm.model} onChange={(event) => setFixtureForm({ ...fixtureForm, model: event.target.value })} /></Field>
          <Field label="DMX universe"><Input type="number" value={fixtureForm.dmxUniverse} onChange={(event) => setFixtureForm({ ...fixtureForm, dmxUniverse: Number(event.target.value) })} /></Field>
          <Field label="DMX address"><Input type="number" value={fixtureForm.dmxAddress} onChange={(event) => setFixtureForm({ ...fixtureForm, dmxAddress: Number(event.target.value) })} /></Field>
          <Field label="Power (W)"><Input type="number" value={fixtureForm.powerWatts} onChange={(event) => setFixtureForm({ ...fixtureForm, powerWatts: Number(event.target.value) })} /></Field>
          <Field label="Intensity"><Input type="number" value={fixtureForm.intensity} onChange={(event) => setFixtureForm({ ...fixtureForm, intensity: Number(event.target.value) })} /></Field>
          <Field label="X"><Input type="number" step="0.5" value={fixtureForm.positionX} onChange={(event) => setFixtureForm({ ...fixtureForm, positionX: Number(event.target.value) })} /></Field>
          <Field label="Y (height)"><Input type="number" step="0.5" value={fixtureForm.positionY} onChange={(event) => setFixtureForm({ ...fixtureForm, positionY: Number(event.target.value) })} /></Field>
          <Field label="Z"><Input type="number" step="0.5" value={fixtureForm.positionZ} onChange={(event) => setFixtureForm({ ...fixtureForm, positionZ: Number(event.target.value) })} /></Field>
          <Field label="Color"><Input type="color" value={fixtureForm.colorHex} onChange={(event) => setFixtureForm({ ...fixtureForm, colorHex: event.target.value })} /></Field>
        </form>
      </Modal>

      <Modal open={presetModal} title="Save look" subtitle="Capture the current palette as a reusable preset." onClose={() => setPresetModal(false)}
        footer={<><Button onClick={() => setPresetModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('preset-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Save look</Button></>}>
        <form id="preset-form" className="stack" onSubmit={submitPreset}>
          <Field label="Name"><Input required value={presetForm.name} onChange={(event) => setPresetForm({ ...presetForm, name: event.target.value })} placeholder="Neon wash" /></Field>
          <Field label="Description"><Textarea value={presetForm.description} onChange={(event) => setPresetForm({ ...presetForm, description: event.target.value })} /></Field>
          <Field label="Color"><Input type="color" value={presetForm.colorHex} onChange={(event) => setPresetForm({ ...presetForm, colorHex: event.target.value })} /></Field>
        </form>
      </Modal>

      <Modal open={cueModal} title="Add cue" subtitle="Cues drive the show timeline." onClose={() => setCueModal(false)}
        footer={<><Button onClick={() => setCueModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('cue-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Add cue</Button></>}>
        <form id="cue-form" className="form-grid" onSubmit={submitCue}>
          <Field label="Cue number"><Input type="number" value={cueForm.cueNumber} onChange={(event) => setCueForm({ ...cueForm, cueNumber: Number(event.target.value) })} /></Field>
          <Field label="Label"><Input required value={cueForm.label} onChange={(event) => setCueForm({ ...cueForm, label: event.target.value })} placeholder="Opening blackout" /></Field>
          <Field label="Fade (s)"><Input type="number" value={cueForm.fadeSeconds} onChange={(event) => setCueForm({ ...cueForm, fadeSeconds: Number(event.target.value) })} /></Field>
          <Field label="Offset (s)"><Input type="number" value={cueForm.startOffsetSeconds} onChange={(event) => setCueForm({ ...cueForm, startOffsetSeconds: Number(event.target.value) })} /></Field>
          <div className="span-2"><Field label="Notes"><Textarea value={cueForm.notes} onChange={(event) => setCueForm({ ...cueForm, notes: event.target.value })} /></Field></div>
        </form>
      </Modal>
    </div>
  );
}
