import { ArrowRight, LockKeyhole, Mail, ShieldCheck, Sparkles } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { ApiError } from '../lib/api';
import { useAuth } from '../hooks/useAuth';
import { Button, Field, Input } from '../components/ui';

const demos = [
  { email: 'admin@stagecraft.io', password: 'Admin#2026', role: 'Administrator' },
  { email: 'producer@stagecraft.io', password: 'Producer#2026', role: 'Producer' },
  { email: 'lighting@stagecraft.io', password: 'Lighting#2026', role: 'Lighting designer' },
  { email: 'safety@stagecraft.io', password: 'Safety#2026', role: 'Safety officer' },
];

export function LoginPage() {
  const { login, token } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('admin@stagecraft.io');
  const [password, setPassword] = useState('Admin#2026');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  if (token) {
    navigate('/', { replace: true });
  }

  async function submit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError(null);
    try {
      await login(email.trim(), password);
      navigate('/', { replace: true });
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Unable to sign in');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-screen">
      <section className="login-hero">
        <div className="login-stage-art" aria-hidden="true">
          <i /><i /><i /><i /><i /><i />
        </div>
        <div className="brand">
          <div className="brand-mark"><span /><span /><span /></div>
          <div className="brand-text"><strong>STAGECRAFT</strong><em>INTELLIGENCE</em></div>
        </div>
        <div className="login-copy">
          <div className="eyebrow">THE PRODUCTION OPERATING SYSTEM</div>
          <h1>Every stage.<br /><span>One intelligence.</span></h1>
          <p>
            Plan venues in 3D, design lighting cues, orchestrate crews and equipment,
            control budgets and safety — with an AI copilot watching the whole show.
          </p>
          <div className="login-stats">
            <div><strong>3D</strong><span>Stage twins</span></div>
            <div><strong>24</strong><span>Asset classes</span></div>
            <div><strong>AI</strong><span>Forecast & risk</span></div>
            <div><strong>∞</strong><span>Productions</span></div>
          </div>
        </div>
        <div className="login-foot">SIMULATION PREVIEWS · MULTI-TENANT · AUDITED WORKFLOWS · OPENAPI</div>
      </section>

      <section className="login-panel">
        <form className="login-card" onSubmit={submit}>
          <div>
            <div className="eyebrow">SECURE ACCESS</div>
            <h2>Enter the control room</h2>
            <p>Sign in to your production workspace.</p>
          </div>

          <Field label="Email">
            <div className="row" style={{ gap: 8 }}>
              <Mail size={15} className="muted" />
              <Input
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                placeholder="you@stagecraft.io"
                autoComplete="email"
                required
              />
            </div>
          </Field>
          <Field label="Password">
            <div className="row" style={{ gap: 8 }}>
              <LockKeyhole size={15} className="muted" />
              <Input
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                placeholder="••••••••"
                autoComplete="current-password"
                required
              />
            </div>
          </Field>

          {error && <div className="login-error">{error}</div>}

          <Button type="submit" variant="primary" loading={loading}>
            Launch command center <ArrowRight size={15} />
          </Button>

          <div className="demo-accounts">
            <div className="demo-title"><Sparkles size={11} /> Demo accounts — one click</div>
            {demos.map((demo) => (
              <button
                key={demo.email}
                type="button"
                className="demo-row"
                onClick={() => {
                  setEmail(demo.email);
                  setPassword(demo.password);
                }}
              >
                <strong>{demo.role}</strong>
                <span>{demo.email}</span>
              </button>
            ))}
          </div>

          <div className="row small muted" style={{ justifyContent: 'center', gap: 6 }}>
            <ShieldCheck size={14} /> JWT secured · tenant isolated · fully audited
          </div>
        </form>
      </section>
    </div>
  );
}
