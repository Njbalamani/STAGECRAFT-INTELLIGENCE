import { AlertTriangle, CheckCircle2, Plus, ShieldAlert, ShieldCheck } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { formatDate, formatDateTime, titleCase } from '../lib/format';
import type { IncidentRecord, RiskEntry, SafetyInspection, Stage, Venue } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, Disclaimer, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel,
  SectionTitle, Select, Stat, Tabs, Textarea,
} from '../components/ui';

export function SafetyPage() {
  const toast = useToast();
  const inspections = useFetch(() => api.get<SafetyInspection[]>('/api/safety/inspections'));
  const incidents = useFetch(() => api.get<IncidentRecord[]>('/api/safety/incidents'));
  const risks = useFetch(() => api.get<RiskEntry[]>('/api/safety/risks'));
  const venues = useFetch(() => api.get<Venue[]>('/api/venues'));
  const stages = useFetch(() => api.get<Stage[]>('/api/stages'));
  const [tab, setTab] = useState<'inspections' | 'incidents' | 'risks'>('inspections');
  const [incidentModal, setIncidentModal] = useState(false);
  const [riskModal, setRiskModal] = useState(false);
  const [saving, setSaving] = useState(false);
  const [incidentForm, setIncidentForm] = useState({
    venueId: '', stageId: '', occurredAt: '', category: 'RIGGING', severity: 'LOW', status: 'OPEN',
    description: '', actionsTaken: '', locationDetail: '', assignedTo: '',
  });
  const [riskForm, setRiskForm] = useState({
    venueId: '', hazard: '', category: 'FALL', likelihood: 3, impact: 4, status: 'OPEN', mitigation: '', owner: '',
  });

  const openIncidents = incidents.data?.filter((incident) => incident.status !== 'CLOSED' && incident.status !== 'RESOLVED').length ?? 0;
  const criticalRisks = risks.data?.filter((risk) => risk.status === 'OPEN' && (risk.impact ?? 0) >= 4).length ?? 0;
  const passed = inspections.data?.filter((inspection) => inspection.status === 'PASSED').length ?? 0;

  async function submitIncident(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<IncidentRecord>('/api/safety/incidents', incidentForm);
      toast.push('Incident reported', 'success');
      setIncidentModal(false);
      incidents.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not report incident', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function submitRisk(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<RiskEntry>('/api/safety/risks', {
        ...riskForm, likelihood: Number(riskForm.likelihood), impact: Number(riskForm.impact),
        residualScore: Number(riskForm.likelihood) * Number(riskForm.impact),
      });
      toast.push('Risk logged', 'success');
      setRiskModal(false);
      risks.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not log risk', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function approveInspection(inspection: SafetyInspection) {
    try {
      await api.post(`/api/safety/inspections/${inspection.id}/approve`);
      toast.push('Inspection signed off', 'success');
      inspections.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Sign-off failed', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="SAFETY & RISK"
        title="Safety ledger"
        description="Inspections, incidents and a living risk register across every venue and stage."
        actions={
          <>
            <Button onClick={() => setRiskModal(true)}><ShieldAlert size={14} /> Log risk</Button>
            <Button variant="primary" onClick={() => setIncidentModal(true)}><Plus size={15} /> Report incident</Button>
          </>
        }
      />

      <div className="kpi-grid" style={{ marginBottom: 18 }}>
        <Stat label="Inspections" value={inspections.data?.length ?? 0} hint={`${passed} passed`} icon={<ShieldCheck size={16} />} accent="#5cf2a4" />
        <Stat label="Open incidents" value={openIncidents} hint={`${incidents.data?.length ?? 0} total`} icon={<AlertTriangle size={16} />} accent="#ff5470" />
        <Stat label="Risk register" value={risks.data?.length ?? 0} hint={`${criticalRisks} high impact`} icon={<ShieldAlert size={16} />} accent="#ffb020" />
        <Stat label="Venues covered" value={new Set(risks.data?.map((risk) => risk.venueId)).size} hint="risk mapped" icon={<ShieldCheck size={16} />} accent="#22d3ee" />
      </div>

      <div className="row between wrap" style={{ marginBottom: 14 }}>
        <Tabs
          tabs={[
            { id: 'inspections', label: 'Inspections', count: inspections.data?.length },
            { id: 'incidents', label: 'Incidents', count: incidents.data?.length },
            { id: 'risks', label: 'Risk register', count: risks.data?.length },
          ]}
          active={tab}
          onChange={setTab}
        />
      </div>

      {inspections.error && <ErrorState message={inspections.error} onRetry={inspections.reload} />}
      {inspections.loading ? <Loader label="Loading safety ledger" /> : tab === 'inspections' ? (
        <Panel style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Type</th><th>Venue</th><th>Scheduled</th><th>Inspector</th><th>Risk</th><th>Status</th><th /></tr></thead>
              <tbody>
                {inspections.data?.map((inspection) => (
                  <tr key={inspection.id}>
                    <td className="strong">{titleCase(inspection.inspectionType)}<div className="sub">{inspection.findings ?? 'No findings recorded'}</div></td>
                    <td>{venues.data?.find((venue) => venue.id === inspection.venueId)?.name ?? '—'}</td>
                    <td className="mono tiny">{formatDate(inspection.scheduledAt)}</td>
                    <td>{inspection.inspectorName ?? '—'}</td>
                    <td><Badge value={inspection.riskLevel} /></td>
                    <td><Badge value={inspection.status} dot /></td>
                    <td>{inspection.status !== 'PASSED' && <Button className="btn-sm" onClick={() => approveInspection(inspection)}><CheckCircle2 size={13} /> Sign off</Button>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {inspections.data?.length === 0 && <div style={{ padding: 18 }}><EmptyState title="No inspections" description="Schedule a safety inspection to begin the ledger." /></div>}
        </Panel>
      ) : tab === 'incidents' ? (
        <div className="stack">
          {incidents.data?.map((incident) => (
            <Panel key={incident.id}>
              <div className="row between wrap">
                <div>
                  <div className="row wrap" style={{ gap: 8 }}>
                    <strong>{titleCase(incident.category)}</strong>
                    <Badge value={incident.severity} dot />
                    <Badge value={incident.status} />
                  </div>
                  <p className="small muted mt-2">{incident.description ?? 'No description.'}</p>
                  <div className="tiny muted mono mt-2">{formatDateTime(incident.occurredAt)} · {incident.locationDetail ?? 'location n/a'} · reported by {incident.reportedBy ?? '—'}</div>
                </div>
                <div className="small right muted">Actions: {incident.actionsTaken ?? 'none recorded'}</div>
              </div>
            </Panel>
          ))}
          {incidents.data?.length === 0 && <EmptyState title="No incidents" description="Report incidents here as they occur." action={<Button variant="primary" onClick={() => setIncidentModal(true)}>Report incident</Button>} />}
        </div>
      ) : (
        <Panel style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Hazard</th><th>Category</th><th>Likelihood</th><th>Impact</th><th>Score</th><th>Owner</th><th>Status</th></tr></thead>
              <tbody>
                {risks.data?.map((risk) => {
                  const score = (risk.likelihood ?? 0) * (risk.impact ?? 0);
                  return (
                    <tr key={risk.id}>
                      <td className="strong">{risk.hazard}<div className="sub">{risk.mitigation ?? 'No mitigation noted'}</div></td>
                      <td>{titleCase(risk.category)}</td>
                      <td className="mono">{risk.likelihood ?? '—'}</td>
                      <td className="mono">{risk.impact ?? '—'}</td>
                      <td><Badge value={score >= 16 ? 'CRITICAL' : score >= 9 ? 'HIGH' : score >= 4 ? 'MEDIUM' : 'LOW'} /></td>
                      <td>{risk.owner ?? '—'}</td>
                      <td><Badge value={risk.status} dot /></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
          {risks.data?.length === 0 && <div style={{ padding: 18 }}><EmptyState title="Risk register empty" description="Log hazards to track mitigation." action={<Button variant="primary" onClick={() => setRiskModal(true)}>Log risk</Button>} /></div>}
        </Panel>
      )}

      <Panel className="mt-4">
        <SectionTitle title="Safety posture" subtitle="Aggregated register" />
        <div className="row wrap" style={{ gap: 24 }}>
          <div><div className="mono tiny muted">OPEN INCIDENTS</div><strong className="stat-value">{openIncidents}</strong></div>
          <div><div className="mono tiny muted">CRITICAL RISKS</div><strong className="stat-value">{criticalRisks}</strong></div>
          <div><div className="mono tiny muted">PASSED INSPECTIONS</div><strong className="stat-value">{passed}</strong></div>
          <div><div className="mono tiny muted">STAGES TRACKED</div><strong className="stat-value">{stages.data?.length ?? 0}</strong></div>
        </div>
      </Panel>

      <div className="mt-3">
        <Disclaimer>Safety records support professional judgment but do not replace qualified risk assessments or regulatory inspections.</Disclaimer>
      </div>

      <Modal open={incidentModal} title="Report incident" subtitle="Log what happened while it is fresh." onClose={() => setIncidentModal(false)} wide
        footer={<><Button onClick={() => setIncidentModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('incident-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Submit report</Button></>}>
        <form id="incident-form" className="form-grid" onSubmit={submitIncident}>
          <Field label="Venue"><Select required value={incidentForm.venueId} onChange={(event) => setIncidentForm({ ...incidentForm, venueId: event.target.value })}><option value="">Select venue</option>{venues.data?.map((venue) => <option key={venue.id} value={venue.id}>{venue.name}</option>)}</Select></Field>
          <Field label="Stage"><Select value={incidentForm.stageId} onChange={(event) => setIncidentForm({ ...incidentForm, stageId: event.target.value })}><option value="">Select stage</option>{stages.data?.filter((stage) => stage.venueId === incidentForm.venueId).map((stage) => <option key={stage.id} value={stage.id}>{stage.name}</option>)}</Select></Field>
          <Field label="Occurred at"><Input required type="datetime-local" value={incidentForm.occurredAt} onChange={(event) => setIncidentForm({ ...incidentForm, occurredAt: event.target.value })} /></Field>
          <Field label="Category"><Select value={incidentForm.category} onChange={(event) => setIncidentForm({ ...incidentForm, category: event.target.value })}>{['RIGGING', 'SLIP_TRIP', 'ELECTRICAL', 'FIRE', 'CROWD', 'WEATHER', 'EQUIPMENT', 'MEDICAL', 'OTHER'].map((category) => <option key={category}>{category}</option>)}</Select></Field>
          <Field label="Severity"><Select value={incidentForm.severity} onChange={(event) => setIncidentForm({ ...incidentForm, severity: event.target.value })}>{['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'].map((severity) => <option key={severity}>{severity}</option>)}</Select></Field>
          <Field label="Status"><Select value={incidentForm.status} onChange={(event) => setIncidentForm({ ...incidentForm, status: event.target.value })}>{['OPEN', 'INVESTIGATING', 'RESOLVED', 'CLOSED'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <Field label="Location detail"><Input value={incidentForm.locationDetail} onChange={(event) => setIncidentForm({ ...incidentForm, locationDetail: event.target.value })} /></Field>
          <Field label="Assigned to"><Input value={incidentForm.assignedTo} onChange={(event) => setIncidentForm({ ...incidentForm, assignedTo: event.target.value })} /></Field>
          <div className="span-2"><Field label="Description"><Textarea required value={incidentForm.description} onChange={(event) => setIncidentForm({ ...incidentForm, description: event.target.value })} /></Field></div>
          <div className="span-2"><Field label="Actions taken"><Textarea value={incidentForm.actionsTaken} onChange={(event) => setIncidentForm({ ...incidentForm, actionsTaken: event.target.value })} /></Field></div>
        </form>
      </Modal>

      <Modal open={riskModal} title="Log risk" subtitle="Add a hazard to the register." onClose={() => setRiskModal(false)} wide
        footer={<><Button onClick={() => setRiskModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('risk-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Save risk</Button></>}>
        <form id="risk-form" className="form-grid" onSubmit={submitRisk}>
          <Field label="Venue"><Select required value={riskForm.venueId} onChange={(event) => setRiskForm({ ...riskForm, venueId: event.target.value })}><option value="">Select venue</option>{venues.data?.map((venue) => <option key={venue.id} value={venue.id}>{venue.name}</option>)}</Select></Field>
          <Field label="Category"><Select value={riskForm.category} onChange={(event) => setRiskForm({ ...riskForm, category: event.target.value })}>{['FALL', 'RIGGING', 'ELECTRICAL', 'FIRE', 'CROWD', 'WEATHER', 'CHEMICAL', 'NOISE', 'OTHER'].map((category) => <option key={category}>{category}</option>)}</Select></Field>
          <div className="span-2"><Field label="Hazard"><Input required value={riskForm.hazard} onChange={(event) => setRiskForm({ ...riskForm, hazard: event.target.value })} placeholder="Overhead truss load near audience" /></Field></div>
          <Field label="Likelihood (1-5)"><Input type="number" min="1" max="5" value={riskForm.likelihood} onChange={(event) => setRiskForm({ ...riskForm, likelihood: Number(event.target.value) })} /></Field>
          <Field label="Impact (1-5)"><Input type="number" min="1" max="5" value={riskForm.impact} onChange={(event) => setRiskForm({ ...riskForm, impact: Number(event.target.value) })} /></Field>
          <Field label="Owner"><Input value={riskForm.owner} onChange={(event) => setRiskForm({ ...riskForm, owner: event.target.value })} /></Field>
          <Field label="Status"><Select value={riskForm.status} onChange={(event) => setRiskForm({ ...riskForm, status: event.target.value })}>{['OPEN', 'MITIGATED', 'ACCEPTED', 'CLOSED'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <div className="span-2"><Field label="Mitigation"><Textarea value={riskForm.mitigation} onChange={(event) => setRiskForm({ ...riskForm, mitigation: event.target.value })} /></Field></div>
        </form>
      </Modal>
    </div>
  );
}
