import { Building2, Cpu, Save, ShieldCheck, Users } from 'lucide-react';
import { useEffect, useState, type FormEvent } from 'react';
import { api } from '../lib/api';
import { titleCase } from '../lib/format';
import type { Tenant, User } from '../lib/types';
import { useAuth } from '../hooks/useAuth';
import { useFetch } from '../hooks/useFetch';
import { useToast } from '../components/Toast';
import {
  Avatar, Badge, Button, ErrorState, Field, Input, KeyValue, Loader, PageHeader, Panel, SectionTitle, Select,
} from '../components/ui';

export function SettingsPage() {
  const { user, tenant, refresh } = useAuth();
  const toast = useToast();
  const tenantData = useFetch(() => api.get<Tenant>('/api/tenant'));
  const users = useFetch(() => api.get<User[]>('/api/users'));
  const ai = useFetch(() => api.get<Record<string, unknown>>('/api/ai/health'));
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({ name: '', slug: '', plan: 'ENTERPRISE', region: 'us-east', accentColor: '#7c5cff', logoText: 'SI', seatLimit: 50 });

  useEffect(() => {
    const data = tenantData.data ?? tenant;
    if (data) {
      setForm({
        name: data.name,
        slug: data.slug,
        plan: data.plan,
        region: data.region,
        accentColor: data.accentColor ?? '#7c5cff',
        logoText: data.logoText ?? 'SI',
        seatLimit: data.seatLimit ?? 50,
      });
    }
  }, [tenantData.data, tenant]);

  async function save(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    try {
      await api.put('/api/tenant', { ...form, seatLimit: Number(form.seatLimit) });
      toast.push('Workspace updated', 'success');
      await refresh();
      tenantData.reload();
    } catch (error) {
      toast.push(error instanceof Error ? error.message : 'Could not update workspace', 'error');
    } finally {
      setSaving(false);
    }
  }

  return (
    <div>
      <PageHeader
        eyebrow="WORKSPACE CONTROL"
        title="Workspace"
        description="Tenant identity, team access and platform connectivity."
      />

      <div className="two-col">
        <div className="stack">
          <Panel glow>
            <SectionTitle title="Tenant profile" subtitle="Branding flows into the entire console." action={<Building2 size={18} className="accent" />} />
            {tenantData.error && <ErrorState message={tenantData.error} onRetry={tenantData.reload} />}
            {tenantData.loading ? <Loader label="Loading workspace" /> : (
              <form className="stack" onSubmit={save}>
                <div className="form-grid">
                  <Field label="Workspace name"><Input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} /></Field>
                  <Field label="Slug"><Input value={form.slug} onChange={(event) => setForm({ ...form, slug: event.target.value })} /></Field>
                  <Field label="Plan"><Select value={form.plan} onChange={(event) => setForm({ ...form, plan: event.target.value })}>{['STARTER', 'PROFESSIONAL', 'ENTERPRISE'].map((plan) => <option key={plan}>{plan}</option>)}</Select></Field>
                  <Field label="Region"><Select value={form.region} onChange={(event) => setForm({ ...form, region: event.target.value })}>{['us-east', 'us-west', 'eu-central', 'ap-southeast'].map((region) => <option key={region}>{region}</option>)}</Select></Field>
                  <Field label="Accent color"><Input type="color" value={form.accentColor} onChange={(event) => setForm({ ...form, accentColor: event.target.value })} /></Field>
                  <Field label="Logo text"><Input maxLength={4} value={form.logoText} onChange={(event) => setForm({ ...form, logoText: event.target.value.toUpperCase() })} /></Field>
                  <Field label="Seat limit"><Input type="number" value={form.seatLimit} onChange={(event) => setForm({ ...form, seatLimit: Number(event.target.value) })} /></Field>
                </div>
                <div className="row between">
                  <span className="mono tiny muted">Tenant ID {user?.tenantId?.slice(0, 8)}</span>
                  <Button variant="primary" type="submit" loading={saving}><Save size={15} /> Save workspace</Button>
                </div>
              </form>
            )}
          </Panel>

          <Panel>
            <SectionTitle title="Team access" subtitle={`${users.data?.length ?? 0} seat${(users.data?.length ?? 0) === 1 ? '' : 's'} in use`} action={<Users size={18} className="accent" />} />
            {users.loading ? <Loader label="Loading users" /> : (
              <div className="table-wrap">
                <table className="table">
                  <thead><tr><th>Member</th><th>Role</th><th>Email</th><th>Status</th></tr></thead>
                  <tbody>
                    {users.data?.map((member) => (
                      <tr key={member.id}>
                        <td><div className="row" style={{ gap: 9 }}><Avatar name={member.fullName} color={member.avatarColor} size={30} /><strong>{member.fullName}</strong></div></td>
                        <td>{titleCase(member.role)}</td>
                        <td className="mono tiny">{member.email}</td>
                        <td><Badge value={member.active === false ? 'INACTIVE' : 'ACTIVE'} dot /></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </Panel>
        </div>

        <div className="stack">
          <Panel>
            <SectionTitle title="Platform services" subtitle="Connectivity snapshot" action={<Cpu size={18} className="accent" />} />
            <div className="stack" style={{ gap: 9 }}>
              <div className="row between"><span className="small muted">API backend</span><Badge value="ONLINE" dot /></div>
              <div className="row between"><span className="small muted">AI model service</span><Badge value={String(ai.data?.status ?? 'offline').toUpperCase() === 'ONLINE' ? 'ONLINE' : 'OFFLINE'} dot /></div>
              <div className="row between"><span className="small muted">Database</span><Badge value="POSTGRES / H2" /></div>
              <div className="row between"><span className="small muted">Event bus</span><Badge value="STOMP / TENANT TOPICS" /></div>
              <div className="row between"><span className="small muted">Object storage</span><Badge value="LOCAL ROOT" /></div>
            </div>
            <pre className="code-block mt-3">{JSON.stringify(ai.data ?? { status: 'unknown' }, null, 2)}</pre>
          </Panel>

          <Panel>
            <SectionTitle title="Current session" subtitle="Signed-in identity" action={<ShieldCheck size={18} className="accent" />} />
            <div className="row" style={{ gap: 12 }}>
              <Avatar name={user?.fullName} color={user?.avatarColor} size={44} />
              <div><strong>{user?.fullName}</strong><div className="small muted">{user?.email}</div></div>
            </div>
            <KeyValue items={[
              { label: 'Role', value: titleCase(user?.role) },
              { label: 'Tenant', value: tenant?.name ?? '—' },
              { label: 'Plan', value: tenant?.plan ?? '—' },
              { label: 'Region', value: tenant?.region ?? '—' },
            ]} />
          </Panel>

          <Panel>
            <SectionTitle title="Compliance posture" subtitle="Operator-facing notices" />
            <ul className="detail-list">
              <li><span>Audit trail</span><strong>Enabled</strong></li>
              <li><span>Tenant isolation</span><strong>Row-level discriminator</strong></li>
              <li><span>Auth</span><strong>JWT · stateless</strong></li>
              <li><span>Lighting previews</span><strong>Simulated</strong></li>
              <li><span>Venue models</span><strong>Visualization only</strong></li>
            </ul>
          </Panel>
        </div>
      </div>
    </div>
  );
}
