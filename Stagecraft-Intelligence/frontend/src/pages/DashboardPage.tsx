import {
  Activity, ArrowUpRight, CalendarClock, CheckSquare, Clapperboard, Radio, ShieldAlert,
  Sparkles, Users, Wallet, Wrench,
} from 'lucide-react';
import { Link } from 'react-router-dom';
import { api } from '../lib/api';
import { compactCurrency, formatDateTime, percent, relativeTime, titleCase } from '../lib/format';
import { useAuth } from '../hooks/useAuth';
import { useFetch } from '../hooks/useFetch';
import {
  Badge, Bars, Disclaimer, Donut, ErrorState, Loader, Panel, ProgressBar, SectionTitle,
  Sparkline, Stat,
} from '../components/ui';

export function DashboardPage() {
  const { user, tenant } = useAuth();
  const dashboard = useFetch(() => api.dashboard());

  if (dashboard.loading) return <Loader label="Loading command center" />;
  if (dashboard.error || !dashboard.data) {
    return <ErrorState message={dashboard.error ?? 'No dashboard data'} onRetry={dashboard.reload} />;
  }

  const { kpis, productionHealth, upcomingRehearsals, activity, equipment, safety, crew, budgetPortfolio, disclaimers } = dashboard.data;
  const equipmentSegments = Object.entries(equipment.byCategory ?? {}).slice(0, 5).map(([label, value], index) => ({
    label,
    value,
    color: ['#7c5cff', '#22d3ee', '#ff3d81', '#5cf2a4', '#ffb020'][index % 5],
  }));
  const safetySegments = Object.entries(safety).slice(0, 4).map(([label, value], index) => ({
    label,
    value,
    color: ['#5cf2a4', '#ffb020', '#ff5470', '#7c5cff'][index % 4],
  }));

  return (
    <div className="stack" style={{ gap: 18 }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="eyebrow">COMMAND CENTER · {new Date().toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric' })}</div>
          <h1>Good call, {user?.fullName?.split(' ')[0] ?? 'operator'}.</h1>
          <p>
            {tenant?.name} is running {kpis.activeProductions} active production{kpis.activeProductions === 1 ? '' : 's'}.
            Here is the live pulse of the stage.
          </p>
        </div>
        <div className="page-actions">
          <Link to="/ai" className="btn btn-primary"><Sparkles size={15} /> Ask the AI copilot</Link>
          <button type="button" className="btn" onClick={dashboard.reload}><Activity size={15} /> Refresh</button>
        </div>
      </div>

      <section className="hero">
        <div className="hero-card">
          <div className="row between wrap">
            <span className="badge badge-positive"><span className="badge-dot" /> Show systems nominal</span>
            <span className="mono tiny muted">{kpis.upcomingShows} upcoming shows</span>
          </div>
          <h2 style={{ marginTop: 16 }}>Tonight belongs to the operators.</h2>
          <p>
            {kpis.pendingApprovals} approvals are waiting, {kpis.unapprovedCues} lighting cues need sign-off,
            and {kpis.openIncidents} incidents remain open. Your crews are {percent(kpis.equipmentUtilization)} allocated.
          </p>
          <div className="row wrap mt-3" style={{ gap: 18 }}>
            <div><div className="mono tiny muted">PLANNED BUDGET</div><strong>{compactCurrency(kpis.budgetPlanned)}</strong></div>
            <div><div className="mono tiny muted">FORECAST</div><strong>{compactCurrency(kpis.budgetForecast)}</strong></div>
            <div><div className="mono tiny muted">EQUIPMENT</div><strong>{kpis.equipmentTotal} units</strong></div>
          </div>
          <div className="hero-visual" aria-hidden="true">
            <div className="beam-art"><span /><span /><span /><span /><span /></div>
          </div>
        </div>

        <Panel className="stack" style={{ gap: 12 }}>
          <SectionTitle title="Production health" subtitle="Live signals across the slate" />
          <div className="health-list">
            {productionHealth.slice(0, 4).map((production) => (
              <Link to={`/productions/${production.id}`} key={production.id} className="health-row">
                <div>
                  <div className="name">{production.name}</div>
                  <div className="sub">
                    {production.sceneCount ?? 0} scenes · {production.cueCount ?? 0} cues · rev {production.timelineVersion ?? 1}
                  </div>
                </div>
                <div className="health-meta">
                  <Badge value={production.status} />
                  <ArrowUpRight size={14} className="muted" />
                </div>
              </Link>
            ))}
            {productionHealth.length === 0 && <span className="muted small">No productions yet.</span>}
          </div>
        </Panel>
      </section>

      <div className="kpi-grid">
        <Stat label="Active productions" value={kpis.activeProductions} hint={`${kpis.productionsTotal} total`} icon={<Clapperboard size={16} />} accent="#7c5cff" />
        <Stat label="Venues" value={kpis.venues} hint={`${kpis.stages} stages`} icon={<BuildingIcon />} accent="#22d3ee" />
        <Stat label="Crew active" value={kpis.crewActive} hint={`${crew.available ?? 0} available`} icon={<Users size={16} />} accent="#5cf2a4" />
        <Stat label="Equipment" value={kpis.equipmentTotal} hint={`${percent(kpis.equipmentUtilization)} utilization`} icon={<Wrench size={16} />} accent="#ffb020" />
        <Stat label="Open incidents" value={kpis.openIncidents} hint={`${kpis.criticalRisks} critical risks`} icon={<ShieldAlert size={16} />} accent="#ff5470" />
        <Stat label="Pending approvals" value={kpis.pendingApprovals} hint={`${kpis.pendingAiRecommendations} AI recs`} icon={<CheckSquare size={16} />} accent="#ff3d81" />
      </div>

      <section className="two-col">
        <Panel>
          <SectionTitle
            title="Upcoming rehearsals"
            subtitle="Next calls across all productions"
            action={<Link to="/rehearsals" className="btn btn-ghost btn-sm">View calendar</Link>}
          />
          <div className="timeline">
            {upcomingRehearsals.map((rehearsal) => (
              <div className="timeline-item" key={rehearsal.id}>
                <div className="timeline-time">{formatDateTime(rehearsal.startTime)}</div>
                <div className="timeline-card" style={{ borderColor: rehearsal.accentColor ?? '#7c5cff' }}>
                  <strong>{rehearsal.title}</strong>
                  <p>{rehearsal.productionName ?? 'Production'} · {rehearsal.location ?? 'Stage TBD'}</p>
                  <div className="row wrap mt-2">
                    <Badge value={rehearsal.status} />
                    <span className="mono tiny muted"><CalendarClock size={11} /> {formatDateTime(rehearsal.endTime)}</span>
                  </div>
                </div>
              </div>
            ))}
            {upcomingRehearsals.length === 0 && <span className="muted small">No rehearsals scheduled.</span>}
          </div>
        </Panel>

        <div className="stack">
          <Panel>
            <SectionTitle title="Equipment posture" subtitle="Fleet allocation" />
            <div className="row" style={{ gap: 20, alignItems: 'center', flexWrap: 'wrap' }}>
              <Donut
                segments={equipmentSegments}
                centerValue={String(kpis.equipmentTotal)}
                centerLabel="units"
              />
              <div className="stack" style={{ gap: 8, flex: 1, minWidth: 150 }}>
                {equipmentSegments.map((segment) => (
                  <div key={segment.label} className="row between small">
                    <span className="row" style={{ gap: 7 }}>
                      <span className="color-dot" style={{ color: segment.color }} />
                      {titleCase(segment.label)}
                    </span>
                    <strong>{segment.value}</strong>
                  </div>
                ))}
              </div>
            </div>
          </Panel>

          <Panel>
            <SectionTitle title="Safety ledger" subtitle="Inspections & incidents" />
            <div className="row" style={{ gap: 18, alignItems: 'center' }}>
              <Donut segments={safetySegments} size={120} thickness={12} centerValue={String(kpis.openIncidents)} centerLabel="open" />
              <div className="stack" style={{ gap: 7, flex: 1 }}>
                {safetySegments.map((segment) => (
                  <div key={segment.label} className="row between small">
                    <span className="row" style={{ gap: 7 }}>
                      <span className="color-dot" style={{ color: segment.color }} />
                      {titleCase(segment.label)}
                    </span>
                    <strong>{segment.value}</strong>
                  </div>
                ))}
              </div>
            </div>
          </Panel>
        </div>
      </section>

      <section className="three-col">
        <Panel>
          <SectionTitle title="Budget trajectory" subtitle="Planned vs actual vs forecast" />
          <Bars
            data={[
              { label: 'Planned', value: kpis.budgetPlanned, color: '#7c5cff' },
              { label: 'Actual', value: kpis.budgetActual, color: '#22d3ee' },
              { label: 'Forecast', value: kpis.budgetForecast, color: '#ff3d81' },
            ]}
            format={(value) => compactCurrency(value)}
            height={130}
          />
          <div className="row between mt-3 small">
            <span className="muted">Portfolio margin</span>
            <strong>{percent(budgetPortfolio.marginPercent ?? 0)}</strong>
          </div>
          <div className="mt-2"><ProgressBar value={Math.max(0, Math.min(100, 100 - (budgetPortfolio.variancePercent ?? 0)))} /></div>
        </Panel>

        <Panel>
          <SectionTitle title="Crew availability" subtitle="Bench readiness" />
          <div className="row" style={{ gap: 18 }}>
            <div style={{ flex: 1 }}>
              <div className="stat-value">{crew.available ?? 0}<span className="muted" style={{ fontSize: 13 }}> / {crew.total ?? kpis.crewActive}</span></div>
              <div className="muted small mt-2">Available for dispatch</div>
              <div className="mt-3"><ProgressBar value={crew.total ? ((crew.available ?? 0) / crew.total) * 100 : 0} color="linear-gradient(90deg,#5cf2a4,#22d3ee)" /></div>
            </div>
            <Sparkline values={[3, 5, 4, 7, 6, 9, 8, 10, 7, 11, 9, crew.available ?? 6]} color="#5cf2a4" height={58} />
          </div>
          <div className="row between mt-3 small">
            <span className="muted"><Radio size={12} /> On shift</span>
            <strong>{crew.onShift ?? crew.assigned ?? 0}</strong>
          </div>
        </Panel>

        <Panel>
          <SectionTitle
            title="Live activity"
            subtitle="Audited operator trail"
            action={<Link to="/audit" className="btn btn-ghost btn-sm">Full log</Link>}
          />
          <div className="stack" style={{ gap: 10 }}>
            {activity.slice(0, 5).map((item, index) => (
              <div key={`${item.createdAt}-${index}`} className="row" style={{ alignItems: 'flex-start', gap: 9 }}>
                <span className="status-dot" style={{ marginTop: 5, background: '#7c5cff', boxShadow: '0 0 8px rgba(124,92,255,.7)' }} />
                <div style={{ flex: 1 }}>
                  <div className="small"><strong>{item.action.replace(/_/g, ' ')}</strong> <span className="muted">· {item.entityType ?? 'system'}</span></div>
                  <div className="tiny muted">{item.actorEmail ?? 'system'} · {relativeTime(item.createdAt)}</div>
                </div>
              </div>
            ))}
          </div>
        </Panel>
      </section>

      <Disclaimer>
        {disclaimers?.[0] ?? 'Lighting previews are simulations, not validated photometric calculations. Venue models are layout visualizations, not certified safety simulations.'}
      </Disclaimer>
    </div>
  );
}

function BuildingIcon() {
  return <Wallet size={16} />;
}
