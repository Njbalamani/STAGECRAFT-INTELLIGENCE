import { Activity, AlertTriangle, BrainCircuit, CheckCircle2, FileText, Sparkles, Wand2, XCircle } from 'lucide-react';
import { useState } from 'react';
import { api } from '../lib/api';
import { formatDateTime, titleCase } from '../lib/format';
import type { AiRecommendation, ShowProduction } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Button, Disclaimer, EmptyState, ErrorState, Field, Loader, Modal, PageHeader, Panel, SectionTitle,
  Select, Tabs, Textarea,
} from '../components/ui';

type Action = 'forecast' | 'conflicts' | 'cost' | 'report' | 'maintenance';

export function AiStudioPage() {
  const toast = useToast();
  const health = useFetch(() => api.get<Record<string, unknown>>('/api/ai/health'));
  const models = useFetch(() => api.get<Record<string, unknown>>('/api/ai/models'));
  const productions = useFetch(() => api.get<ShowProduction[]>('/api/productions'));
  const recommendations = useFetch(() => api.get<AiRecommendation[]>('/api/ai/recommendations'));
  const [productionId, setProductionId] = useState('');
  const [summarizeText, setSummarizeText] = useState('');
  const [summary, setSummary] = useState<unknown>(null);
  const [result, setResult] = useState<{ action: Action; data: unknown } | null>(null);
  const [running, setRunning] = useState<Action | 'summarize' | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [decisionFor, setDecisionFor] = useState<AiRecommendation | null>(null);
  const [decisionKind, setDecisionKind] = useState<'approve' | 'reject'>('approve');
  const [comment, setComment] = useState('');

  const activeProductionId = productionId || productions.data?.[0]?.id || '';
  const activeProduction = productions.data?.find((production) => production.id === activeProductionId);
  const online = health.data?.status === 'online' || health.data?.status === 'ok' || Boolean(models.data?.models && Array.isArray(models.data.models) && (models.data.models as unknown[]).length);

  async function run(action: Action) {
    if (!activeProductionId) {
      toast.push('Select a production first', 'error');
      return;
    }
    setRunning(action);
    setError(null);
    try {
      const data = await api.post<unknown>(`/api/ai/${action}/${activeProductionId}`);
      setResult({ action, data });
    } catch (err) {
      const message = err instanceof Error ? err.message : 'AI service unavailable';
      setError(message);
      toast.push(message, 'error');
    } finally {
      setRunning(null);
    }
  }

  async function summarize() {
    if (!summarizeText.trim()) return;
    setRunning('summarize');
    setError(null);
    try {
      const data = await api.post<unknown>('/api/ai/summarize', { text: summarizeText, maxSentences: 4 });
      setSummary(data);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Summarization unavailable';
      setError(message);
      toast.push(message, 'error');
    } finally {
      setRunning(null);
    }
  }

  async function decide() {
    if (!decisionFor) return;
    try {
      await api.post(`/api/ai/recommendations/${decisionFor.id}/decision`, { approved: decisionKind === 'approve', comment });
      toast.push('Recommendation decided', 'success');
      setDecisionFor(null);
      recommendations.reload();
    } catch (err) {
      toast.push(err instanceof Error ? err.message : 'Decision failed', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="AI PRODUCTION COPILOT"
        title="AI Studio"
        description="Forecast budgets, detect timeline conflicts, summarize show notes and score maintenance risk."
        actions={
          <>
            <span className={`badge ${online ? 'badge-positive' : 'badge-warning'}`}><span className="badge-dot" /> {online ? 'ENGINE ONLINE' : 'ENGINE OFFLINE'}</span>
            <Select value={productionId || activeProductionId} onChange={(event) => setProductionId(event.target.value)} style={{ maxWidth: 220 }}>
              {productions.data?.map((production) => <option key={production.id} value={production.id}>{production.name}</option>)}
            </Select>
          </>
        }
      />

      <div className="two-col">
        <div className="stack">
          <Panel glow>
            <SectionTitle
              title={activeProduction ? `${activeProduction.name} · intelligence run` : 'Intelligence run'}
              subtitle="Each request goes through the FastAPI model service with graceful fallback."
              action={<BrainCircuit size={20} className="accent" />}
            />
            <div className="card-grid" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(180px, 1fr))' }}>
              {([
                { id: 'forecast', label: 'Forecast budget', icon: <Activity size={16} />, desc: 'Predict final cost from burn rate' },
                { id: 'conflicts', label: 'Detect conflicts', icon: <AlertTriangle size={16} />, desc: 'Overlapping cues and shifts' },
                { id: 'cost', label: 'Cost model', icon: <FileText size={16} />, desc: 'Category-level estimate' },
                { id: 'report', label: 'Production report', icon: <Wand2 size={16} />, desc: 'Executive narrative' },
              ] as { id: Action; label: string; icon: React.ReactNode; desc: string }[]).map((action) => (
                <button key={action.id} type="button" className="item-card" style={{ textAlign: 'left', cursor: 'pointer' }} onClick={() => run(action.id)} disabled={running !== null}>
                  <div className="row between"><strong className="small">{action.label}</strong><span className="accent">{action.icon}</span></div>
                  <p className="tiny muted">{action.desc}</p>
                  {running === action.id && <span className="loader" style={{ padding: 0 }}><span className="spin">◌</span> Running…</span>}
                </button>
              ))}
            </div>
            {error && <div className="warn-banner mt-3"><AlertTriangle size={15} /> {error}. The platform continues to work — AI actions degrade gracefully with a 503.</div>}
            {result && (
              <div className="mt-3">
                <SectionTitle title={`${titleCase(result.action)} result`} subtitle="Raw model payload" />
                <pre className="code-block">{JSON.stringify(result.data, null, 2)}</pre>
              </div>
            )}
          </Panel>

          <Panel>
            <SectionTitle title="Summarize show notes" subtitle="Extractive summarizer for production documents." action={<Sparkles size={18} className="accent" />} />
            <Field label="Source text">
              <Textarea value={summarizeText} onChange={(event) => setSummarizeText(event.target.value)} placeholder="Paste rehearsal notes, meeting minutes or risk observations…" />
            </Field>
            <div className="row between mt-2">
              <span className="mono tiny muted">{summarizeText.split(/\s+/).filter(Boolean).length} words</span>
              <Button variant="primary" loading={running === 'summarize'} onClick={summarize}>Summarize</Button>
            </div>
            {summary ? <pre className="code-block mt-3">{JSON.stringify(summary, null, 2)}</pre> : null}
          </Panel>
        </div>

        <div className="stack">
          <Panel>
            <SectionTitle title="Engine status" subtitle="FastAPI health and registered models" action={<button className="btn btn-ghost btn-sm" onClick={() => { health.reload(); models.reload(); }}>Refresh</button>} />
            {health.loading ? <Loader label="Probing engine" /> : (
              <>
                <div className={`state-box ${online ? '' : 'state-error'}`} style={{ padding: 14 }}>
                  {online ? <CheckCircle2 size={20} style={{ color: 'var(--mint)' }} /> : <XCircle size={20} />}
                  <div>
                    <strong>{online ? 'AI engine reachable' : 'AI engine unavailable'}</strong>
                    <p>Backend proxies calls to the Python model service.</p>
                  </div>
                </div>
                <pre className="code-block mt-3">{JSON.stringify({ health: health.data, models: models.data }, null, 2)}</pre>
              </>
            )}
          </Panel>

          <Panel>
            <SectionTitle title="Recommendation queue" subtitle="Human-in-the-loop decisions" action={<Badge value={`${recommendations.data?.filter((item) => item.status === 'PENDING').length ?? 0} PENDING`} />} />
            <div className="stack" style={{ gap: 9 }}>
              {recommendations.data?.slice(0, 6).map((recommendation) => (
                <div key={recommendation.id} className="item-card" style={{ padding: 12 }}>
                  <div className="row between" style={{ gap: 8 }}>
                    <strong className="small">{titleCase(recommendation.kind)}</strong>
                    <Badge value={recommendation.status} dot />
                  </div>
                  <p className="tiny muted">{recommendation.rationale ?? recommendation.prompt ?? 'No rationale captured.'}</p>
                  <div className="row between mt-2">
                    <span className="mono tiny muted">{recommendation.modelName ?? 'model'} · {recommendation.confidence ? `${Math.round(recommendation.confidence * 100)}%` : '—'}</span>
                    {recommendation.status === 'PENDING' && (
                      <div className="row" style={{ gap: 5 }}>
                        <button type="button" className="icon-btn" onClick={() => { setDecisionFor(recommendation); setDecisionKind('approve'); setComment(''); }} title="Approve"><CheckCircle2 size={14} /></button>
                        <button type="button" className="icon-btn" onClick={() => { setDecisionFor(recommendation); setDecisionKind('reject'); setComment(''); }} title="Reject"><XCircle size={14} /></button>
                      </div>
                    )}
                  </div>
                </div>
              ))}
              {recommendations.data?.length === 0 && <EmptyState title="No recommendations" description="Generate a report to seed the queue." />}
            </div>
          </Panel>

          <Disclaimer>AI output is decision support only. Photometric, structural and safety conclusions require qualified human review.</Disclaimer>
        </div>
      </div>

      <Modal open={Boolean(decisionFor)} title={decisionKind === 'approve' ? 'Approve recommendation' : 'Reject recommendation'} subtitle={decisionFor ? titleCase(decisionFor.kind) : ''} onClose={() => setDecisionFor(null)}
        footer={<><Button onClick={() => setDecisionFor(null)}>Cancel</Button><Button variant={decisionKind === 'approve' ? 'primary' : 'danger'} onClick={decide}>{decisionKind === 'approve' ? 'Approve' : 'Reject'}</Button></>}>
        <Textarea placeholder="Decision comment" value={comment} onChange={(event) => setComment(event.target.value)} />
        {decisionFor?.createdAt && <span className="mono tiny muted">Created {formatDateTime(decisionFor.createdAt)}</span>}
      </Modal>
    </div>
  );
}
