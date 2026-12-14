import { BarChart3, Plus, RefreshCw, Wallet } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { compactCurrency, percent, titleCase } from '../lib/format';
import type { BudgetAnalysis, ProductionBudget, ShowProduction } from '../lib/types';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Badge, Bars, Button, Disclaimer, EmptyState, ErrorState, Field, Input, KeyValue, Loader, Modal, PageHeader,
  Panel, ProgressBar, SectionTitle, Select, Stat,
} from '../components/ui';

export function BudgetsPage() {
  const toast = useToast();
  const budgets = useFetch(() => api.get<ProductionBudget[]>('/api/budgets'));
  const productions = useFetch(() => api.get<ShowProduction[]>('/api/productions'));
  const [analysisId, setAnalysisId] = useState<string | null>(null);
  const analysis = useFetch(
    () => api.get<BudgetAnalysis>(`/api/budgets/${analysisId}/analysis`),
    [analysisId],
    Boolean(analysisId),
  );
  const [creating, setCreating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    productionId: '', name: 'Production budget', currency: 'USD', status: 'DRAFT',
    plannedEquipment: 120000, plannedCrew: 80000, plannedVendor: 30000, plannedOther: 20000,
    actualEquipment: 0, actualCrew: 0, actualVendor: 0, actualOther: 0, contingencyPercent: 10, notes: '',
  });

  const totalPlanned = budgets.data?.reduce((sum, budget) => sum + plannedTotal(budget), 0) ?? 0;
  const totalActual = budgets.data?.reduce((sum, budget) => sum + actualTotal(budget), 0) ?? 0;

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      const payload = Object.fromEntries(Object.entries(form).map(([key, value]) => [key, typeof value === 'string' && key !== 'name' && key !== 'currency' && key !== 'status' && key !== 'notes' && key !== 'productionId' ? Number(value) : value]));
      await api.post<ProductionBudget>('/api/budgets', payload);
      toast.push('Budget created', 'success');
      setCreating(false);
      budgets.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not create budget', 'error');
    } finally {
      setSaving(false);
    }
  }

  async function newRevision(budget: ProductionBudget) {
    try {
      await api.post(`/api/budgets/${budget.id}/revisions`, {});
      toast.push('Revision created', 'success');
      budgets.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Revision failed', 'error');
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="FINANCIAL CONTROL"
        title="Budgets"
        description="Planned versus actual across equipment, crew, vendors and contingency — with AI cost forecasting."
        actions={
          <>
            <Button onClick={() => budgets.reload()}><RefreshCw size={14} /> Refresh</Button>
            <Button variant="primary" onClick={() => setCreating(true)}><Plus size={15} /> New budget</Button>
          </>
        }
      />

      <div className="kpi-grid" style={{ marginBottom: 18 }}>
        <Stat label="Budgets" value={budgets.data?.length ?? 0} hint="production envelopes" icon={<Wallet size={16} />} accent="#7c5cff" />
        <Stat label="Planned" value={compactCurrency(totalPlanned)} hint="portfolio total" icon={<Wallet size={16} />} accent="#22d3ee" />
        <Stat label="Actual" value={compactCurrency(totalActual)} hint={`${percent(totalPlanned ? (totalActual / totalPlanned) * 100 : 0)} consumed`} icon={<BarChart3 size={16} />} accent="#ffb020" />
        <Stat label="Approved" value={budgets.data?.filter((budget) => budget.status === 'APPROVED').length ?? 0} hint="locked versions" icon={<BarChart3 size={16} />} accent="#5cf2a4" />
      </div>

      {budgets.error && <ErrorState message={budgets.error} onRetry={budgets.reload} />}
      {budgets.loading ? <Loader label="Loading budgets" /> : budgets.data?.length === 0 ? (
        <EmptyState title="No budgets" description="Create a production budget envelope." action={<Button variant="primary" onClick={() => setCreating(true)}>New budget</Button>} />
      ) : (
        <div className="stack">
          {budgets.data?.map((budget) => {
            const planned = plannedTotal(budget);
            const actual = actualTotal(budget);
            const consumption = planned ? (actual / planned) * 100 : 0;
            return (
              <Panel key={budget.id}>
                <div className="row between wrap" style={{ alignItems: 'flex-start', gap: 14 }}>
                  <div>
                    <div className="row wrap" style={{ gap: 8 }}>
                      <h3 style={{ fontSize: 17 }}>{budget.name}</h3>
                      <Badge value={budget.status} dot />
                      <span className="badge">REV {budget.revision}</span>
                    </div>
                    <p className="small muted mt-2">
                      {productions.data?.find((production) => production.id === budget.productionId)?.name ?? 'Production'} · {budget.currency}
                    </p>
                  </div>
                  <div className="row wrap">
                    <Button className="btn-sm" onClick={() => setAnalysisId(budget.id)}><BarChart3 size={13} /> Analysis</Button>
                    <Button className="btn-sm" onClick={() => newRevision(budget)}>New revision</Button>
                  </div>
                </div>
                <div className="grid grid-4 mt-3">
                  <div><div className="mono tiny muted">PLANNED</div><strong>{compactCurrency(planned, budget.currency)}</strong></div>
                  <div><div className="mono tiny muted">ACTUAL</div><strong>{compactCurrency(actual, budget.currency)}</strong></div>
                  <div><div className="mono tiny muted">CONTINGENCY</div><strong>{budget.contingencyPercent ?? 0}%</strong></div>
                  <div><div className="mono tiny muted">CONSUMPTION</div><strong>{percent(consumption)}</strong></div>
                </div>
                <div className="mt-3">
                  <ProgressBar value={consumption} color={consumption > 100 ? 'linear-gradient(90deg,#ff5470,#ff3d81)' : undefined} />
                </div>
              </Panel>
            );
          })}
        </div>
      )}

      <Modal open={Boolean(analysisId)} title="Budget analysis" subtitle="Category-level forecast versus plan." onClose={() => setAnalysisId(null)} wide
        footer={<><Button onClick={() => setAnalysisId(null)}>Close</Button></>}>
        {analysis.loading && <Loader label="Running budget analysis" />}
        {analysis.error && <ErrorState message={analysis.error} onRetry={analysis.reload} />}
        {analysis.data && (
          <div className="stack">
            <div className="banner">
              <div><h3>{analysis.data.budgetName}</h3><p>Revision {analysis.data.version} · {analysis.data.currency}</p></div>
              <Badge value={analysis.data.health} dot />
            </div>
            <div className="grid grid-4">
              <div><div className="mono tiny muted">PLANNED</div><strong>{compactCurrency(analysis.data.plannedTotal, analysis.data.currency)}</strong></div>
              <div><div className="mono tiny muted">ACTUAL</div><strong>{compactCurrency(analysis.data.actualTotal, analysis.data.currency)}</strong></div>
              <div><div className="mono tiny muted">FORECAST</div><strong>{compactCurrency(analysis.data.forecastTotal, analysis.data.currency)}</strong></div>
              <div><div className="mono tiny muted">VARIANCE</div><strong>{percent(analysis.data.variancePercent)}</strong></div>
            </div>
            <Bars
              height={150}
              data={analysis.data.categoryBreakdown.map((category) => ({ label: titleCase(category.category), value: category.forecast, color: '#7c5cff' }))}
              format={(value) => compactCurrency(value, analysis.data?.currency)}
            />
            <div className="table-wrap">
              <table className="table">
                <thead><tr><th>Category</th><th>Planned</th><th>Actual</th><th>Forecast</th></tr></thead>
                <tbody>
                  {analysis.data.categoryBreakdown.map((category) => (
                    <tr key={category.category}>
                      <td>{titleCase(category.category)}</td>
                      <td className="mono">{compactCurrency(category.planned, analysis.data?.currency)}</td>
                      <td className="mono">{compactCurrency(category.actual, analysis.data?.currency)}</td>
                      <td className="mono">{compactCurrency(category.forecast, analysis.data?.currency)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <KeyValue items={[
              { label: 'Margin', value: compactCurrency(analysis.data.margin, analysis.data.currency) },
              { label: 'Margin %', value: percent(analysis.data.marginPercent) },
              { label: 'Variance', value: compactCurrency(analysis.data.variance, analysis.data.currency) },
              { label: 'Variance %', value: percent(analysis.data.variancePercent) },
            ]} />
            <Disclaimer>Forecasts are planning estimates, not audited financial statements.</Disclaimer>
          </div>
        )}
      </Modal>

      <Modal open={creating} title="New budget" subtitle="Plan the production envelope." onClose={() => setCreating(false)} wide
        footer={<><Button onClick={() => setCreating(false)}>Cancel</Button><Button variant="primary" loading={saving} onClick={() => document.getElementById('budget-form')?.dispatchEvent(new Event('submit', { cancelable: true, bubbles: true }))}>Create budget</Button></>}>
        <form id="budget-form" className="form-grid" onSubmit={submit}>
          <Field label="Production"><Select required value={form.productionId} onChange={(event) => setForm({ ...form, productionId: event.target.value })}><option value="">Select production</option>{productions.data?.map((production) => <option key={production.id} value={production.id}>{production.name}</option>)}</Select></Field>
          <Field label="Budget name"><Input required value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} /></Field>
          <Field label="Currency"><Input value={form.currency} onChange={(event) => setForm({ ...form, currency: event.target.value })} /></Field>
          <Field label="Status"><Select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}>{['DRAFT', 'SUBMITTED', 'APPROVED', 'REVISED'].map((status) => <option key={status}>{status}</option>)}</Select></Field>
          <Field label="Planned equipment"><Input type="number" value={form.plannedEquipment} onChange={(event) => setForm({ ...form, plannedEquipment: Number(event.target.value) })} /></Field>
          <Field label="Planned crew"><Input type="number" value={form.plannedCrew} onChange={(event) => setForm({ ...form, plannedCrew: Number(event.target.value) })} /></Field>
          <Field label="Planned vendor"><Input type="number" value={form.plannedVendor} onChange={(event) => setForm({ ...form, plannedVendor: Number(event.target.value) })} /></Field>
          <Field label="Planned other"><Input type="number" value={form.plannedOther} onChange={(event) => setForm({ ...form, plannedOther: Number(event.target.value) })} /></Field>
          <Field label="Contingency %"><Input type="number" value={form.contingencyPercent} onChange={(event) => setForm({ ...form, contingencyPercent: Number(event.target.value) })} /></Field>
        </form>
      </Modal>

      <SectionTitle title="Financial governance" subtitle="Budget revisions preserve history; approvals are audited." />
    </div>
  );
}

function plannedTotal(budget: ProductionBudget) {
  return (budget.plannedEquipment ?? 0) + (budget.plannedCrew ?? 0) + (budget.plannedVendor ?? 0) + (budget.plannedOther ?? 0);
}

function actualTotal(budget: ProductionBudget) {
  return (budget.actualEquipment ?? 0) + (budget.actualCrew ?? 0) + (budget.actualVendor ?? 0) + (budget.actualOther ?? 0);
}
