import { CheckCircle2, Clock, FileCheck2, XCircle } from 'lucide-react';
import { useState } from 'react';
import { api } from '../lib/api';
import { formatDateTime, relativeTime, titleCase } from '../lib/format';
import type { ApprovalRequest } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, EmptyState, ErrorState, Loader, Modal, PageHeader, Panel, SectionTitle, Stat, Tabs, Textarea,
} from '../components/ui';

const statusTabs = [
  { id: 'PENDING', label: 'Pending' },
  { id: 'APPROVED', label: 'Approved' },
  { id: 'REJECTED', label: 'Rejected' },
  { id: 'ALL', label: 'All' },
] as const;

export function ApprovalsPage() {
  const toast = useToast();
  const approvals = useFetch(() => api.get<ApprovalRequest[]>('/api/approvals'));
  const [tab, setTab] = useState<'PENDING' | 'APPROVED' | 'REJECTED' | 'ALL'>('PENDING');
  const [target, setTarget] = useState<ApprovalRequest | null>(null);
  const [decision, setDecision] = useState<'approve' | 'reject'>('approve');
  const [comment, setComment] = useState('');
  const [saving, setSaving] = useState(false);

  const filtered = (approvals.data ?? []).filter((approval) => tab === 'ALL' || approval.status === tab);
  const pending = approvals.data?.filter((approval) => approval.status === 'PENDING').length ?? 0;

  function open(request: ApprovalRequest, kind: 'approve' | 'reject') {
    setTarget(request);
    setDecision(kind);
    setComment('');
  }

  async function submit() {
    if (!target) return;
    setSaving(true);
    try {
      await api.post(`/api/approvals/${target.id}/decision`, { approved: decision === 'approve', comment });
      toast.push(decision === 'approve' ? 'Approved' : 'Rejected', 'success');
      setTarget(null);
      approvals.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Decision failed', 'error');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="GOVERNANCE QUEUE"
        title="Approvals"
        description="Cue locks, budget revisions, timeline sign-offs and AI recommendations awaiting a decision."
      />

      <div className="kpi-grid" style={{ marginBottom: 18 }}>
        <Stat label="Pending" value={pending} hint="awaiting decision" icon={<Clock size={16} />} accent="#ffb020" />
        <Stat label="Approved" value={approvals.data?.filter((approval) => approval.status === 'APPROVED').length ?? 0} hint="cleared" icon={<CheckCircle2 size={16} />} accent="#5cf2a4" />
        <Stat label="Rejected" value={approvals.data?.filter((approval) => approval.status === 'REJECTED').length ?? 0} hint="sent back" icon={<XCircle size={16} />} accent="#ff5470" />
        <Stat label="Total" value={approvals.data?.length ?? 0} hint="all requests" icon={<FileCheck2 size={16} />} accent="#7c5cff" />
      </div>

      <div className="row between wrap" style={{ marginBottom: 14 }}>
        <Tabs
          tabs={statusTabs.map((item) => ({ ...item, count: item.id === 'ALL' ? approvals.data?.length : approvals.data?.filter((approval) => approval.status === item.id).length }))}
          active={tab}
          onChange={setTab}
        />
      </div>

      {approvals.error && <ErrorState message={approvals.error} onRetry={approvals.reload} />}
      {approvals.loading ? <Loader label="Loading approvals" /> : (
        <div className="stack">
          {filtered.map((approval) => (
            <Panel key={approval.id} className="row between wrap" style={{ alignItems: 'flex-start' }}>
              <div style={{ flex: 1, minWidth: 260 }}>
                <div className="row wrap" style={{ gap: 8 }}>
                  <strong>{approval.title}</strong>
                  <Badge value={approval.type} />
                  <Badge value={approval.status} dot />
                </div>
                <p className="small muted mt-2">{approval.description ?? 'No description.'}</p>
                <div className="tiny muted mono mt-2">
                  requested by {approval.requestedBy ?? '—'} · created {relativeTime(approval.createdAt)}
                  {approval.dueAt ? ` · due ${formatDateTime(approval.dueAt)}` : ''}
                  {approval.entityType ? ` · ${titleCase(approval.entityType)}` : ''}
                </div>
                {approval.decisionComment && (
                  <div className="tiny muted mt-2">Decision: {approval.decisionComment} — {approval.decidedBy ?? '—'}</div>
                )}
              </div>
              {approval.status === 'PENDING' && (
                <div className="row" style={{ gap: 8 }}>
                  <Button variant="primary" className="btn-sm" onClick={() => open(approval, 'approve')}><CheckCircle2 size={13} /> Approve</Button>
                  <Button variant="danger" className="btn-sm" onClick={() => open(approval, 'reject')}><XCircle size={13} /> Reject</Button>
                </div>
              )}
            </Panel>
          ))}
          {filtered.length === 0 && <EmptyState title="Queue clear" description="Nothing awaits a decision in this view." />}
        </div>
      )}

      <Modal open={Boolean(target)} title={decision === 'approve' ? 'Approve request' : 'Reject request'} subtitle={target?.title} onClose={() => setTarget(null)}
        footer={<><Button onClick={() => setTarget(null)}>Cancel</Button><Button variant={decision === 'approve' ? 'primary' : 'danger'} loading={saving} onClick={submit}>{decision === 'approve' ? 'Approve' : 'Reject'}</Button></>}>
        <Textarea placeholder="Decision comment (optional)" value={comment} onChange={(event) => setComment(event.target.value)} />
      </Modal>

      <SectionTitle title="Audit-linked decisions" subtitle="Every approval decision is written to the immutable audit trail." />
    </div>
  );
}
