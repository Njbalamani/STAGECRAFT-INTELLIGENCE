import { CheckCircle2, Mail, Phone, Plus, UserPlus, Users } from 'lucide-react';
import { useMemo, useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { formatDateTime, titleCase } from '../lib/format';
import type { CrewAssignment, CrewMember, ShowProduction } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Avatar, Badge, Button, EmptyState, ErrorState, Field, Input, Loader, Modal, PageHeader, Panel,
  SectionTitle, Select, Stat, Tabs, Textarea,
} from '../components/ui';

const roleOptions = ['STAGE_MANAGER', 'LIGHTING', 'SOUND', 'VIDEO', 'RIGGING', 'CAMERA', 'COSTUME', 'PRODUCTION_ASSISTANT', 'SAFETY', 'GENERAL'];

export function CrewPage() {
  const toast = useToast();
  const crew = useFetch(() => api.get<CrewMember[]>('/api/crew'));
  const assignments = useFetch(() => api.get<CrewAssignment[]>('/api/assignments'));
  const productions = useFetch(() => api.get<ShowProduction[]>('/api/productions'));
  const [tab, setTab] = useState<'roster' | 'assignments'>('roster');
  const [memberModal, setMemberModal] = useState(false);
  const [assignmentModal, setAssignmentModal] = useState(false);
  const [saving, setSaving] = useState(false);
  const [memberForm, setMemberForm] = useState({
    fullName: '', role: 'GENERAL', email: '', phone: '', hourlyRate: 35, dailyRate: 320,
    skills: '', certifications: '', availabilityStatus: 'AVAILABLE', avatarColor: '#7c5cff', notes: '',
  });
  const [assignmentForm, setAssignmentForm] = useState({
    productionId: '', crewMemberId: '', taskTitle: '', department: 'STAGE', shiftStart: '', shiftEnd: '', status: 'ASSIGNED', notes: '',
  });

  const nameById = useMemo(() => {
    const map: Record<string, string> = {};
    crew.data?.forEach((member) => { map[member.id] = member.fullName; });
    return map;
  }, [crew.data]);

  async function submitMember(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<CrewMember>('/api/crew', { ...memberForm, hourlyRate: Number(memberForm.hourlyRate), dailyRate: Number(memberForm.dailyRate) });
      toast.push('Crew member added', 'success');
      setMemberModal(false);
      crew.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not add crew member', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function submitAssignment(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.post<CrewAssignment>('/api/assignments', assignmentForm);
      toast.push('Shift assigned', 'success');
      setAssignmentModal(false);
      assignments.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not assign shift', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function complete(assignment: CrewAssignment) {
    try {
      await api.post(`/api/assignments/${assignment.id}/complete`);
      toast.push('Shift completed', 'success');
      assignments.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not complete shift', 'error');
    }
  }

  const available = crew.data?.filter((member) => member.availabilityStatus === 'AVAILABLE').length ?? 0;
  const assigned = crew.data?.filter((member) => member.availabilityStatus === 'ASSIGNED').length ?? 0;

  return (
    <div>
      <PageHeader
        eyebrow="PEOPLE & CALL SHEETS"
        title="Crew"
        description="Roster, skills, certifications and shift assignments for every department."
        actions={
          <>
            <Button onClick={() => setAssignmentModal(true)}><Plus size={14} /> Assign shift</Button>
            <Button variant="primary" onClick={() => setMemberModal(true)}><UserPlus size={15} /> Add crew</Button>
          </>
        }
      />

      <div className="kpi-grid" style={{ marginBottom: 18 }}>
        <Stat label="Roster" value={crew.data?.length ?? 0} hint="active members" icon={<Users size={16} />} accent="#7c5cff" />
        <Stat label="Available" value={available} hint="ready to dispatch" icon={<CheckCircle2 size={16} />} accent="#5cf2a4" />
        <Stat label="Assigned" value={assigned} hint="on productions" icon={<Users size={16} />} accent="#22d3ee" />
        <Stat label="Shifts" value={assignments.data?.length ?? 0} hint="all call sheets" icon={<Users size={16} />} accent="#ffb020" />
      </div>

      <div className="row between wrap" style={{ marginBottom: 14 }}>
        <Tabs tabs={[{ id: 'roster', label: 'Roster', count: crew.data?.length }, { id: 'assignments', label: 'Assignments', count: assignments.data?.length }]} active={tab} onChange={setTab} />
      </div>

      {crew.error && <ErrorState message={crew.error} onRetry={crew.reload} />}
      {crew.loading ? <Loader label="Loading crew" /> : tab === 'roster' ? (
        <div className="card-grid">
          {crew.data?.map((member) => (
            <div key={member.id} className="item-card" style={{ '--card-accent': member.avatarColor ?? '#7c5cff' } as React.CSSProperties}>
              <div className="item-card-head">
                <div className="row" style={{ gap: 11 }}>
                  <Avatar name={member.fullName} color={member.avatarColor} size={40} />
                  <div><h3>{member.fullName}</h3><p>{titleCase(member.role)}</p></div>
                </div>
                <Badge value={member.availabilityStatus} dot />
              </div>
              <div className="item-meta">
                {member.email && <span><Mail size={12} /> {member.email}</span>}
                {member.phone && <span><Phone size={12} /> {member.phone}</span>}
              </div>
              <div className="chip-row">
                {(member.skills ?? '').split(',').filter(Boolean).slice(0, 4).map((skill) => <span className="chip" key={skill}>{skill.trim()}</span>)}
              </div>
              <div className="row between small">
                <span className="muted">Day rate</span>
                <strong>${member.dailyRate ?? 0}</strong>
              </div>
              <div className="tiny muted mono">Certs · {member.certifications ?? 'none recorded'}</div>
            </div>
          ))}
          {crew.data?.length === 0 && <EmptyState title="No crew yet" description="Build the roster to staff productions." action={<Button variant="primary" onClick={() => setMemberModal(true)}>Add crew</Button>} />}
        </div>
      ) : (
        <Panel style={{ padding: 0 }}>
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Member</th><th>Production</th><th>Task</th><th>Shift</th><th>Status</th><th /></tr></thead>
              <tbody>
                {assignments.data?.map((assignment) => (
                  <tr key={assignment.id}>
                    <td className="strong">{nameById[assignment.crewMemberId] ?? assignment.crewMemberId.slice(0, 8)}<div className="sub">{titleCase(assignment.department)}</div></td>
                    <td>{productions.data?.find((production) => production.id === assignment.productionId)?.name ?? '—'}</td>
                    <td>{assignment.taskTitle ?? 'General call'}</td>
                    <td className="mono tiny">{formatDateTime(assignment.shiftStart)}<br />→ {formatDateTime(assignment.shiftEnd)}</td>
                    <td><Badge value={assignment.status} dot /></td>
                    <td>{assignment.status !== 'COMPLETED' && <Button className="btn-sm" onClick={() => complete(assignment)}><CheckCircle2 size={13} /> Complete</Button>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {assignments.data?.length === 0 && <div style={{ padding: 18 }}><EmptyState title="No assignments" description="Schedule the first shift." action={<Button variant="primary" onClick={() => setAssignmentModal(true)}>Assign shift</Button>} /></div>}
        </Panel>
      )}

      <Modal open={memberModal} title="Add crew member" subtitle="Roster entry with rates and certifications." onClose={() => setMemberModal(false)} wide
        footer={<><Button onClick={() => setMemberModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('member-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Save member</Button></>}>
        <form id="member-form" className="form-grid" onSubmit={submitMember}>
          <Field label="Full name"><Input required value={memberForm.fullName} onChange={(event) => setMemberForm({ ...memberForm, fullName: event.target.value })} /></Field>
          <Field label="Role"><Select value={memberForm.role} onChange={(event) => setMemberForm({ ...memberForm, role: event.target.value })}>{roleOptions.map((role) => <option key={role}>{role}</option>)}</Select></Field>
          <Field label="Email"><Input type="email" value={memberForm.email} onChange={(event) => setMemberForm({ ...memberForm, email: event.target.value })} /></Field>
          <Field label="Phone"><Input value={memberForm.phone} onChange={(event) => setMemberForm({ ...memberForm, phone: event.target.value })} /></Field>
          <Field label="Hourly rate"><Input type="number" value={memberForm.hourlyRate} onChange={(event) => setMemberForm({ ...memberForm, hourlyRate: Number(event.target.value) })} /></Field>
          <Field label="Day rate"><Input type="number" value={memberForm.dailyRate} onChange={(event) => setMemberForm({ ...memberForm, dailyRate: Number(event.target.value) })} /></Field>
          <Field label="Availability"><Select value={memberForm.availabilityStatus} onChange={(event) => setMemberForm({ ...memberForm, availabilityStatus: event.target.value })}>{['AVAILABLE', 'ASSIGNED', 'ON_LEAVE', 'OFFLINE'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <Field label="Avatar color"><Input type="color" value={memberForm.avatarColor} onChange={(event) => setMemberForm({ ...memberForm, avatarColor: event.target.value })} /></Field>
          <div className="span-2"><Field label="Skills (comma separated)"><Input value={memberForm.skills} onChange={(event) => setMemberForm({ ...memberForm, skills: event.target.value })} placeholder="Rigging, Counterweight, Automation" /></Field></div>
          <div className="span-2"><Field label="Certifications"><Input value={memberForm.certifications} onChange={(event) => setMemberForm({ ...memberForm, certifications: event.target.value })} placeholder="ETCP Rigger, First Aid" /></Field></div>
          <div className="span-2"><Field label="Notes"><Textarea value={memberForm.notes} onChange={(event) => setMemberForm({ ...memberForm, notes: event.target.value })} /></Field></div>
        </form>
      </Modal>

      <Modal open={assignmentModal} title="Assign shift" subtitle="Link a crew member to a production call." onClose={() => setAssignmentModal(false)} wide
        footer={<><Button onClick={() => setAssignmentModal(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('assignment-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Assign</Button></>}>
        <form id="assignment-form" className="form-grid" onSubmit={submitAssignment}>
          <Field label="Production"><Select required value={assignmentForm.productionId} onChange={(event) => setAssignmentForm({ ...assignmentForm, productionId: event.target.value })}><option value="">Select production</option>{productions.data?.map((production) => <option key={production.id} value={production.id}>{production.name}</option>)}</Select></Field>
          <Field label="Crew member"><Select required value={assignmentForm.crewMemberId} onChange={(event) => setAssignmentForm({ ...assignmentForm, crewMemberId: event.target.value })}><option value="">Select crew</option>{crew.data?.map((member) => <option key={member.id} value={member.id}>{member.fullName}</option>)}</Select></Field>
          <Field label="Task"><Input value={assignmentForm.taskTitle} onChange={(event) => setAssignmentForm({ ...assignmentForm, taskTitle: event.target.value })} placeholder="Load-in rigging" /></Field>
          <Field label="Department"><Select value={assignmentForm.department} onChange={(event) => setAssignmentForm({ ...assignmentForm, department: event.target.value })}>{['STAGE', 'LIGHTING', 'SOUND', 'VIDEO', 'RIGGING', 'COSTUME', 'SAFETY', 'LOGISTICS'].map((department) => <option key={department}>{department}</option>)}</Select></Field>
          <Field label="Shift start"><Input required type="datetime-local" value={assignmentForm.shiftStart} onChange={(event) => setAssignmentForm({ ...assignmentForm, shiftStart: event.target.value })} /></Field>
          <Field label="Shift end"><Input required type="datetime-local" value={assignmentForm.shiftEnd} onChange={(event) => setAssignmentForm({ ...assignmentForm, shiftEnd: event.target.value })} /></Field>
          <Field label="Status"><Select value={assignmentForm.status} onChange={(event) => setAssignmentForm({ ...assignmentForm, status: event.target.value })}>{['ASSIGNED', 'CONFIRMED', 'COMPLETED', 'ABSENT', 'CANCELLED'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <div className="span-2"><Field label="Notes"><Textarea value={assignmentForm.notes} onChange={(event) => setAssignmentForm({ ...assignmentForm, notes: event.target.value })} /></Field></div>
        </form>
      </Modal>

      <SectionTitle title="Certification compliance" subtitle="Crew records support, but do not replace, formal certification verification." />
    </div>
  );
}
