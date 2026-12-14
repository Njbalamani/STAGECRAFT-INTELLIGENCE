import { ScrollText, Search } from 'lucide-react';
import { useMemo, useState } from 'react';
import { api } from '../lib/api';
import { formatDateTime, relativeTime, titleCase } from '../lib/format';
import type { AuditLog } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import {
  Badge, Button, ErrorState, Input, Loader, PageHeader, Panel, Stat,
} from '../components/ui';

export function AuditPage() {
  const audit = useFetch(() => api.get<AuditLog[]>('/api/audit?limit=100'));
  const [query, setQuery] = useState('');
  const [outcome, setOutcome] = useState('ALL');

  const filtered = useMemo(() => {
    const text = query.trim().toLowerCase();
    return (audit.data ?? []).filter((log) => {
      if (outcome !== 'ALL' && (log.outcome ?? '').toUpperCase() !== outcome) return false;
      if (!text) return true;
      return [log.action, log.entityType, log.actorEmail, log.actorRole, log.requestPath, log.ipAddress]
        .filter(Boolean)
        .some((value) => String(value).toLowerCase().includes(text));
    });
  }, [audit.data, query, outcome]);

  const actors = new Set(audit.data?.map((log) => log.actorEmail)).size;

  return (
    <div>
      <PageHeader
        eyebrow="IMMUTABLE OPERATOR TRAIL"
        title="Audit log"
        description="Every mutation, decision and authentication event, tenant-scoped and time-ordered."
        actions={<Button onClick={audit.reload}>Refresh</Button>}
      />

      <div className="kpi-grid" style={{ marginBottom: 18 }}>
        <Stat label="Events" value={audit.data?.length ?? 0} hint="latest 100" icon={<ScrollText size={16} />} accent="#7c5cff" />
        <Stat label="Actors" value={actors} hint="unique operators" icon={<ScrollText size={16} />} accent="#22d3ee" />
        <Stat label="Denied" value={audit.data?.filter((log) => (log.outcome ?? '').toUpperCase() === 'DENIED' || (log.outcome ?? '').toUpperCase() === 'FAILURE').length ?? 0} hint="blocked or failed" icon={<ScrollText size={16} />} accent="#ff5470" />
        <Stat label="Entity types" value={new Set(audit.data?.map((log) => log.entityType)).size} hint="touched domains" icon={<ScrollText size={16} />} accent="#ffb020" />
      </div>

      <Panel style={{ padding: 0 }}>
        <div className="row wrap" style={{ padding: 14, gap: 10 }}>
          <div className="row" style={{ gap: 7, flex: 1, minWidth: 220 }}>
            <Search size={15} className="muted" />
            <Input placeholder="Search action, actor, path, IP…" value={query} onChange={(event) => setQuery(event.target.value)} />
          </div>
          <select className="input select" style={{ maxWidth: 160 }} value={outcome} onChange={(event) => setOutcome(event.target.value)}>
            {['ALL', 'SUCCESS', 'FAILURE', 'DENIED'].map((option) => <option key={option}>{option}</option>)}
          </select>
          <span className="mono tiny muted">{filtered.length} events</span>
        </div>
        {audit.error && <div style={{ padding: 14 }}><ErrorState message={audit.error} onRetry={audit.reload} /></div>}
        {audit.loading ? <Loader label="Loading audit trail" /> : (
          <div className="table-wrap" style={{ border: 0 }}>
            <table className="table" style={{ minWidth: 820 }}>
              <thead><tr><th>When</th><th>Action</th><th>Actor</th><th>Entity</th><th>Request</th><th>Outcome</th><th>IP</th></tr></thead>
              <tbody>
                {filtered.map((log) => (
                  <tr key={log.id}>
                    <td><div className="mono tiny">{formatDateTime(log.createdAt)}</div><div className="sub">{relativeTime(log.createdAt)}</div></td>
                    <td className="strong">{titleCase(log.action)}<div className="sub">{log.details ?? ''}</div></td>
                    <td>{log.actorEmail ?? 'system'}<div className="sub">{titleCase(log.actorRole)}</div></td>
                    <td className="mono tiny">{log.entityType ?? '—'}<div className="sub">{log.entityId?.slice(0, 8) ?? ''}</div></td>
                    <td className="mono tiny">{log.requestMethod ?? '—'} {log.requestPath ?? ''}</td>
                    <td><Badge value={log.outcome ?? 'SUCCESS'} dot /></td>
                    <td className="mono tiny">{log.ipAddress ?? '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            {filtered.length === 0 && <div className="state-box" style={{ margin: 14 }}>No events match this filter.</div>}
          </div>
        )}
      </Panel>
    </div>
  );
}
