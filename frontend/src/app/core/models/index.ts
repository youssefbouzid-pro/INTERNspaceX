export type Role = 'STUDENT' | 'ENGINEER' | 'USER' | 'ADMIN';
export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE';
export type FileType = 'TASK' | 'PROJECT' | 'REPORT';
export type Priority = 'HIGH' | 'MEDIUM' | 'LOW';
export type TaskCategory =
  | 'ASSIGNMENT'
  | 'PROJECT'
  | 'STUDY'
  | 'EXAM'
  | 'PERSONAL'
  | 'OTHER';

export interface AuthResponse {
  token: string;
  userId: string;
  email: string;
  fullName: string;
  role: Role;
  score?: number;
  teamLeader?: boolean;
  teamId?: string;
}

export interface Task {
  id: string;
  ownerId: string;
  title: string;
  description?: string;
  deadline: string;
  priority: Priority;
  estimatedMinutes: number;
  category: TaskCategory;
  completed: boolean;
  status?: TaskStatus;
  assignedToId?: string;
  teamId?: string;
  dueDate?: string;
  approved?: boolean;
  sharedWithUserIds?: string[];
}

export interface TaskRequest {
  title: string;
  description?: string;
  deadline: string;
  priority: Priority;
  estimatedMinutes: number;
  category: TaskCategory;
  teamId?: string;
  sharedWithUserIds?: string[];
}

export interface ScheduledBlock {
  taskId: string;
  taskTitle: string;
  priority: Priority;
  durationMinutes: number;
  category: TaskCategory;
}

export interface DayPlan {
  date: string;
  dayName: string;
  blocks: ScheduledBlock[];
  totalMinutes: number;
  overloaded: boolean;
}

export interface WeeklyPlan {
  id?: string;
  userId: string;
  weekStart: string;
  weekEnd: string;
  days: DayPlan[];
  totalScheduledMinutes: number;
  unscheduledMinutes: number;
  generatedAt?: string;
}

export interface ScheduleSuggestion {
  overloadedDays: string[];
  recommendations: string[];
  estimatedFreeMinutes: number;
}

export interface Notification {
  id: string;
  userId: string;
  type: string;
  title: string;
  message: string;
  relatedTaskId?: string;
  read: boolean;
  createdAt: string;
}

export interface ProgressStats {
  totalTasks: number;
  completedTasks: number;
  completionPercentage: number;
  totalEstimatedMinutes: number;
  completedMinutes: number;
  pomodoroSessionsThisWeek: number;
  weeklyScheduledMinutes: number;
  weeklyCapacityMinutes: number;
}

export interface PomodoroSession {
  id: string;
  userId: string;
  taskId?: string;
  workMinutes: number;
  breakMinutes: number;
  completed: boolean;
  startedAt: string;
  endedAt?: string;
}

export interface Team {
  id: string;
  name: string;
  description?: string;
  ownerId: string;
  teamLeaderId?: string;
  engineerSupervisorId?: string;
  memberIds: string[];
  workspaceId?: string;
  createdAt?: string;
}

export interface Workspace {
  id: string;
  teamId: string;
  name: string;
  createdAt?: string;
}

export interface FocusStats {
  taskId: string;
  totalSeconds: number;
  sessionSeconds: number;
  activeSessionId?: string;
  status?: string;
}

export interface FocusSession {
  id: string;
  userId: string;
  taskId: string;
  status: 'ACTIVE' | 'PAUSED' | 'COMPLETED';
  accumulatedSeconds: number;
  startedAt: string;
  endedAt?: string;
}

export interface User {
  id: string;
  email: string;
  fullName: string;
  role: Role;
  score?: number;
  teamLeader?: boolean;
  teamId?: string;
}

export interface TeamFile {
  id: string;
  fileName: string;
  filePath: string;
  uploadedById: string;
  teamId: string;
  type: FileType;
  createdAt: string;
}

export interface Report {
  id: string;
  title: string;
  content?: string;
  authorId: string;
  taskId?: string;
  teamId: string;
  attachments: string[];
  createdAt: string;
}

export interface ChatMessage {
  id: string;
  senderId: string;
  teamId: string;
  content: string;
  fileName?: string;
  timestamp: string;
}

export interface LeaderboardEntry {
  rank: number;
  userId: string;
  fullName: string;
  score: number;
  teamId?: string;
  teamName?: string;
  teamLeader: boolean;
}

export interface DashboardData {
  score: number;
  teamLeader: boolean;
  team?: Team;
  workspace?: Workspace;
  taskStats: Record<string, number>;
  recentTasks?: Task[];
  recentFiles: TeamFile[];
  recentMessages: ChatMessage[];
  recentNotifications: Notification[];
  weeklyActivity: { day: string; actions: number }[];
  scoreHistory: { week: string; score: number }[];
}

export interface AdminUserRequest {
  fullName: string;
  email: string;
  password?: string;
  role?: Role;
  teamId?: string;
}

export interface AdminTeamRequest {
  name: string;
  description?: string;
  teamLeaderId?: string;
  engineerSupervisorId?: string;
  memberIds?: string[];
}
