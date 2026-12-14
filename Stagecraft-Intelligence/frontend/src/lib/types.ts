export type Role =
  | 'PLATFORM_ADMIN'
  | 'PRODUCER'
  | 'TECHNICAL_DIRECTOR'
  | 'LIGHTING_DESIGNER'
  | 'CREW'
  | 'SAFETY_OFFICER'
  | 'FINANCE'
  | 'VIEWER';

export interface User {
  id: string;
  tenantId: string;
  email: string;
  fullName: string;
  role: Role;
  avatarColor?: string;
  phone?: string;
  active?: boolean;
  lastLoginAt?: string;
}

export interface Tenant {
  id: string;
  name: string;
  slug: string;
  plan: string;
  region: string;
  accentColor: string;
  logoText?: string;
  seatLimit?: number;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  user: User;
  tenant: Tenant;
}

export interface MeResponse {
  user: User;
  tenant: Tenant;
}

export interface Venue {
  id: string;
  name: string;
  city?: string;
  country?: string;
  address?: string;
  capacity?: number;
  venueType?: string;
  description?: string;
  contactEmail?: string;
  timezone?: string;
  latitude?: number;
  longitude?: number;
  thumbnailColor?: string;
  digitalTwinJson?: string;
  stageCount?: number;
  createdAt?: string;
}

export interface Stage {
  id: string;
  venueId: string;
  name: string;
  width?: number;
  depth?: number;
  height?: number;
  stageType?: string;
  status?: string;
  notes?: string;
  gridSize?: number;
}

export interface StageLayout {
  id: string;
  stageId: string;
  venueId: string;
  name: string;
  revision: number;
  current: boolean;
  sceneGraphJson?: string;
  cameraJson?: string;
  notes?: string;
  createdBy?: string;
  updatedAt?: string;
}

export interface SceneObject {
  id: string;
  name: string;
  type: string;
  assetType?: string;
  position?: { x: number; y: number; z: number };
  rotation?: { x: number; y: number; z: number };
  scale?: { x: number; y: number; z: number };
  width?: number;
  height?: number;
  depth?: number;
  colorHex?: string;
  groupId?: string;
  locked?: boolean;
  hidden?: boolean;
}

export interface SceneGraph {
  version?: string;
  objects?: SceneObject[];
  environment?: {
    gridSize?: number;
    snapEnabled?: boolean;
    background?: string;
    stageDimensions?: { width: number; depth: number; height: number };
  };
  notices?: string[];
}

export interface LightingFixture {
  id: string;
  stageId: string;
  name: string;
  manufacturer?: string;
  model?: string;
  fixtureType?: string;
  dmxUniverse?: number;
  dmxAddress?: number;
  channelCount?: number;
  powerWatts?: number;
  positionX?: number;
  positionY?: number;
  positionZ?: number;
  rotationDegrees?: number;
  panDegrees?: number;
  tiltDegrees?: number;
  zoomDegrees?: number;
  colorHex?: string;
  intensity?: number;
  active?: boolean;
}

export interface LightingPreset {
  id: string;
  stageId: string;
  name: string;
  description?: string;
  colorHex?: string;
  favorite?: boolean;
  configJson?: string;
  createdBy?: string;
}

export interface LightingCue {
  id: string;
  productionId: string;
  sceneId?: string;
  presetId?: string;
  cueNumber?: number;
  label?: string;
  fadeSeconds?: number;
  startOffsetSeconds?: number;
  approved?: boolean;
  approvedBy?: string;
  notes?: string;
}

export interface ShowProduction {
  id: string;
  name: string;
  description?: string;
  venueId?: string;
  stageId?: string;
  status?: string;
  startDate?: string;
  endDate?: string;
  showTime?: string;
  director?: string;
  producer?: string;
  accentColor?: string;
  thumbnailColor?: string;
  tagsJson?: string;
  budgetCap?: number;
  createdAt?: string;
}

export interface ProductionTimeline {
  id: string;
  productionId: string;
  name: string;
  revision: number;
  status: string;
  notes?: string;
  startAt?: string;
  startOffsetSeconds?: number;
  approvedBy?: string;
  approvedAt?: string;
  createdBy?: string;
}

export interface ProductionScene {
  id: string;
  timelineId: string;
  name: string;
  sceneType?: string;
  orderIndex?: number;
  startOffsetSeconds?: number;
  durationSeconds?: number;
  description?: string;
  crewNotes?: string;
  notes?: string;
  lightingPresetId?: string;
  colorHex?: string;
}

export interface Rehearsal {
  id: string;
  productionId: string;
  title: string;
  rehearsalType?: string;
  startTime: string;
  endTime: string;
  location?: string;
  status?: string;
  notes?: string;
  leadName?: string;
}

export interface CrewMember {
  id: string;
  fullName: string;
  role?: string;
  email?: string;
  phone?: string;
  hourlyRate?: number;
  dailyRate?: number;
  skills?: string;
  certifications?: string;
  avatarColor?: string;
  active?: boolean;
  availabilityStatus?: string;
  notes?: string;
}

export interface CrewAssignment {
  id: string;
  productionId: string;
  crewMemberId: string;
  taskTitle?: string;
  department?: string;
  shiftStart: string;
  shiftEnd: string;
  status?: string;
  notes?: string;
  hourlyRate?: number;
}

export interface EquipmentAsset {
  id: string;
  name: string;
  assetTag?: string;
  category?: string;
  manufacturer?: string;
  model?: string;
  condition?: string;
  status?: string;
  location?: string;
  vendorId?: string;
  dailyRate?: number;
  replacementValue?: number;
  purchaseDate?: string;
  lastServicedAt?: string;
  notes?: string;
}

export interface MaintenanceRecord {
  id: string;
  equipmentId: string;
  type?: string;
  status?: string;
  performedAt?: string;
  nextDueAt?: string;
  technician?: string;
  cost?: number;
  notes?: string;
}

export interface Vendor {
  id: string;
  name: string;
  category?: string;
  contactName?: string;
  email?: string;
  phone?: string;
  rating?: number;
  active?: boolean;
  paymentTerms?: string;
  notes?: string;
}

export interface ProductionBudget {
  id: string;
  productionId: string;
  name: string;
  revision: number;
  status: string;
  currency: string;
  plannedEquipment: number;
  plannedCrew: number;
  plannedVendor: number;
  plannedOther: number;
  actualEquipment: number;
  actualCrew: number;
  actualVendor: number;
  actualOther: number;
  contingencyPercent?: number;
  notes?: string;
  approvedBy?: string;
  createdBy?: string;
}

export interface BudgetAnalysis {
  budgetId: string;
  productionId: string;
  budgetName: string;
  version: number;
  currency: string;
  plannedTotal: number;
  actualTotal: number;
  forecastTotal: number;
  variance: number;
  variancePercent: number;
  margin: number;
  marginPercent: number;
  health: string;
  categoryBreakdown: { category: string; planned: number; actual: number; forecast: number }[];
  notes?: string[];
}

export interface SafetyInspection {
  id: string;
  venueId: string;
  stageId?: string;
  productionId?: string;
  inspectionType: string;
  scheduledAt?: string;
  completedAt?: string;
  inspectorName?: string;
  status: string;
  findings?: string;
  riskLevel?: string;
  checklistJson?: string;
  approvedBy?: string;
  approvedAt?: string;
}

export interface IncidentRecord {
  id: string;
  venueId: string;
  productionId?: string;
  occurredAt: string;
  reportedBy?: string;
  severity: string;
  category: string;
  description?: string;
  actionsTaken?: string;
  status: string;
  resolutionNotes?: string;
  closedAt?: string;
  assignedTo?: string;
  locationDetail?: string;
}

export interface RiskEntry {
  id: string;
  venueId: string;
  productionId?: string;
  hazard: string;
  category: string;
  likelihood?: number;
  impact?: number;
  mitigation?: string;
  owner?: string;
  status: string;
  reviewDate?: string;
  residualNotes?: string;
  residualScore?: number;
}

export interface ApprovalRequest {
  id: string;
  productionId?: string;
  type: string;
  status: string;
  entityType?: string;
  entityId?: string;
  title: string;
  description?: string;
  requestedBy?: string;
  assignedTo?: string;
  decidedBy?: string;
  decidedAt?: string;
  decisionComment?: string;
  createdAt?: string;
  dueAt?: string;
}

export interface MediaAsset {
  id: string;
  name?: string;
  fileName?: string;
  originalName?: string;
  category?: string;
  contentType?: string;
  size?: number;
  sizeBytes?: number;
  scanStatus?: string;
  storageKey?: string;
  entityType?: string;
  entityId?: string;
  checksum?: string;
  uploadedBy?: string;
  url?: string;
  storagePath?: string;
  productionId?: string;
  description?: string;
  createdAt?: string;
  notes?: string;
}

export interface AuditLog {
  id: string;
  action: string;
  entityType?: string;
  entityId?: string;
  actorEmail?: string;
  actorRole?: string;
  details?: string;
  outcome?: string;
  ipAddress?: string;
  requestMethod?: string;
  requestPath?: string;
  createdAt: string;
}

export interface AiRecommendation {
  id: string;
  productionId?: string;
  kind: string;
  prompt?: string;
  recommendationJson?: string;
  rationale?: string;
  status: string;
  modelName?: string;
  confidence?: number;
  requestedBy?: string;
  decidedBy?: string;
  decidedAt?: string;
  decisionComment?: string;
  createdAt?: string;
}

export interface DashboardSnapshot {
  generatedAt: string;
  kpis: {
    activeProductions: number;
    productionsTotal: number;
    upcomingShows: number;
    venues: number;
    stages: number;
    crewActive: number;
    equipmentTotal: number;
    equipmentUtilization: number;
    pendingApprovals: number;
    unapprovedCues: number;
    openIncidents: number;
    criticalRisks: number;
    pendingAiRecommendations: number;
    budgetPlanned: number;
    budgetActual: number;
    budgetForecast: number;
  };
  productionHealth: {
    id: string;
    name: string;
    status: string;
    startDate?: string;
    accentColor?: string;
    sceneCount?: number;
    cueCount?: number;
    approvedCues?: number;
    timelineVersion?: number;
    budgetStatus?: string;
    budgetVariancePercent?: number;
  }[];
  upcomingRehearsals: {
    id: string;
    title: string;
    startTime: string;
    endTime: string;
    location?: string;
    status?: string;
    productionName?: string;
    accentColor?: string;
  }[];
  activity: { action: string; entityType?: string; actorEmail?: string; createdAt: string; outcome?: string }[];
  equipment: Record<string, number>;
  safety: Record<string, number>;
  crew: Record<string, number>;
  budgetPortfolio: Record<string, number>;
  disclaimers: string[];
}
