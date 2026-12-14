export function currency(value: number | null | undefined, code = 'USD'): string {
  if (value === null || value === undefined || Number.isNaN(value)) return '—';
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: code || 'USD',
    maximumFractionDigits: 0,
  }).format(value);
}

export function compactCurrency(value: number | null | undefined, code = 'USD'): string {
  if (value === null || value === undefined || Number.isNaN(value)) return '—';
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: code || 'USD',
    notation: 'compact',
    maximumFractionDigits: 1,
  }).format(value);
}

export function number(value: number | null | undefined): string {
  if (value === null || value === undefined || Number.isNaN(value)) return '—';
  return new Intl.NumberFormat('en-US').format(value);
}

export function percent(value: number | null | undefined, digits = 1): string {
  if (value === null || value === undefined || Number.isNaN(value)) return '—';
  return `${value.toFixed(digits)}%`;
}

export function formatDate(value?: string | null): string {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
}

export function formatDateTime(value?: string | null): string {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString('en-US', {
    month: 'short',
    day: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
  });
}

export function formatTime(value?: string | null): string {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleTimeString('en-US', { hour: 'numeric', minute: '2-digit' });
}

export function relativeTime(value?: string | null): string {
  if (!value) return '—';
  const then = new Date(value).getTime();
  if (Number.isNaN(then)) return value;
  const diff = Date.now() - then;
  const future = diff < 0;
  const seconds = Math.abs(diff) / 1000;
  const units: [number, string][] = [
    [60, 'second'],
    [60, 'minute'],
    [24, 'hour'],
    [7, 'day'],
    [4.345, 'week'],
    [12, 'month'],
  ];
  let amount = seconds;
  let unit = 'second';
  for (const [step, name] of units) {
    if (amount < step) {
      unit = name;
      break;
    }
    amount /= step;
    unit = name === 'week' ? 'week' : name === 'month' ? 'month' : name === 'day' ? 'day' : name === 'hour' ? 'hour' : name === 'minute' ? 'minute' : 'second';
  }
  const rounded = Math.max(1, Math.round(amount));
  if (unit === 'month' && Math.round(amount) >= 12) {
    return future ? 'in over a year' : 'over a year ago';
  }
  const label = `${rounded} ${unit}${rounded === 1 ? '' : 's'}`;
  return future ? `in ${label}` : `${label} ago`;
}

export function initials(name?: string | null): string {
  if (!name) return 'SI';
  return name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase() ?? '')
    .join('');
}

export function titleCase(value?: string | null): string {
  if (!value) return '—';
  return value
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/\b\w/g, (char) => char.toUpperCase());
}

export function parseJson<T>(value: string | null | undefined, fallback: T): T {
  if (!value) return fallback;
  try {
    return JSON.parse(value) as T;
  } catch {
    return fallback;
  }
}

const positive = new Set([
  'ACTIVE', 'PASSED', 'APPROVED', 'LIVE', 'CURRENT', 'COMPLETED', 'AVAILABLE',
  'GOOD', 'EXCELLENT', 'CLEAR', 'LOW', 'RESOLVED', 'ACCEPTED', 'MITIGATED',
  'HEALTHY', 'ON_TRACK',
]);
const warning = new Set([
  'PLANNING', 'DRAFT', 'PENDING', 'SCHEDULED', 'CONDITIONAL', 'MEDIUM',
  'CONFIGURING', 'IN_PROGRESS', 'INVESTIGATING', 'FAIR', 'REVIEW', 'AT_RISK',
  'UNDER_REVIEW', 'ALLOCATED', 'IN_USE', 'RENTED', 'MAINTENANCE',
]);
const danger = new Set([
  'CANCELLED', 'FAILED', 'CRITICAL', 'HIGH', 'REJECTED', 'OPEN', 'OVERDUE',
  'POOR', 'RETIRED', 'BLOCKED', 'MAJOR', 'SEVERE', 'OFFLINE', 'LOST',
]);

export function toneFor(value?: string | null): 'positive' | 'warning' | 'danger' | 'neutral' {
  if (!value) return 'neutral';
  const key = value.toUpperCase();
  if (positive.has(key)) return 'positive';
  if (warning.has(key)) return 'warning';
  if (danger.has(key)) return 'danger';
  return 'neutral';
}

export function fileSize(bytes?: number): string {
  if (!bytes) return '—';
  const units = ['B', 'KB', 'MB', 'GB'];
  let size = bytes;
  let index = 0;
  while (size >= 1024 && index < units.length - 1) {
    size /= 1024;
    index += 1;
  }
  return `${size.toFixed(index === 0 ? 0 : 1)} ${units[index]}`;
}
