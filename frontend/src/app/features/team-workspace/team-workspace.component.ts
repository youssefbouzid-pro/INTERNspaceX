import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { MatTabsModule } from '@angular/material/tabs';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { TeamService } from '../../core/services/team.service';
import { TaskService } from '../../core/services/task.service';
import { TeamFileService } from '../../core/services/team-file.service';
import { ReportService } from '../../core/services/report.service';
import { ChatService } from '../../core/services/chat.service';
import { TeamTaskService } from '../../core/services/team-task.service';
import { WorkspaceService } from '../../core/services/workspace.service';
import { DashboardRefreshService } from '../../core/services/dashboard-refresh.service';
import { WebsocketService } from '../../core/services/websocket.service';
import {
  ChatMessage,
  FileType,
  Task,
  Team,
  TeamFile,
  Report,
  User,
  Workspace,
} from '../../core/models';

@Component({
  selector: 'app-team-workspace',
  standalone: true,
  imports: [
    MatTabsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatChipsModule,
    MatTooltipModule,
    MatSnackBarModule,
    FormsModule,
    DatePipe,
  ],
  templateUrl: './team-workspace.component.html',
  styleUrl: './team-workspace.component.scss',
})
export class TeamWorkspaceComponent implements OnInit, OnDestroy {
  readonly auth = inject(AuthService);
  private readonly teams = inject(TeamService);
  private readonly taskService = inject(TaskService);
  private readonly files = inject(TeamFileService);
  private readonly reports = inject(ReportService);
  private readonly chat = inject(ChatService);
  private readonly teamTasks = inject(TeamTaskService);
  private readonly workspaceService = inject(WorkspaceService);
  private readonly dashboardRefresh = inject(DashboardRefreshService);
  private readonly ws = inject(WebsocketService);
  private readonly snack = inject(MatSnackBar);

  team = signal<Team | null>(null);
  workspace = signal<Workspace | null>(null);
  members = signal<User[]>([]);
  fileList = signal<TeamFile[]>([]);
  reportList = signal<Report[]>([]);
  messages = signal<ChatMessage[]>([]);
  taskList = signal<Task[]>([]);
  chatInput = '';
  reportTitle = '';
  reportContent = '';
  uploadType: FileType = 'PROJECT';

  ngOnInit(): void {
    const teamId = this.auth.currentUser()?.teamId;
    if (!teamId) return;
    this.teams.list().subscribe((list) => {
      this.team.set(list.find((x) => x.id === teamId) ?? null);
    });
    this.workspaceService.mine().subscribe({
      next: (w) => this.workspace.set(w),
      error: () => {},
    });
    this.teams.members(teamId).subscribe((m) => this.members.set(m));
    this.loadFiles(teamId);
    this.loadReports(teamId);
    this.loadChat(teamId);
    this.loadTasks(teamId);
    try {
      this.ws.subscribe<ChatMessage>(`/topic/chat/${teamId}`, (msg) => {
        this.messages.update((m) => [...m, msg]);
      });
    } catch {
      /* optional */
    }
  }

  ngOnDestroy(): void {
    this.ws.disconnect();
  }

  loadFiles(teamId: string): void {
    this.files.list(teamId).subscribe((f) => this.fileList.set(f));
  }

  loadReports(teamId: string): void {
    this.reports.list(teamId).subscribe((r) => this.reportList.set(r));
  }

  loadChat(teamId: string): void {
    this.chat.history(teamId).subscribe((m) => this.messages.set(m));
  }

  loadTasks(teamId: string): void {
    this.taskService.list().subscribe((all) => {
      const teamTasks = all.filter((t) => t.teamId === teamId);
      this.taskList.set(teamTasks);
    });
  }

  canDownload(): boolean {
    return !!this.auth.currentUser()?.teamId;
  }

  downloadFile(file: TeamFile): void {
    if (!this.canDownload()) return;
    this.files.download(file.id, file.fileName).subscribe({
      error: () => this.snack.open('Download failed', 'OK', { duration: 4000 }),
    });
  }

  onFileSelected(event: Event): void {
    const teamId = this.auth.currentUser()?.teamId;
    const input = event.target as HTMLInputElement;
    if (!teamId || !input.files?.length) return;
    this.files.upload(teamId, input.files[0], this.uploadType).subscribe(() => this.loadFiles(teamId));
  }

  submitReport(): void {
    const teamId = this.auth.currentUser()?.teamId;
    if (!teamId || !this.reportTitle) return;
    this.reports.create({ title: this.reportTitle, content: this.reportContent, teamId }).subscribe(() => {
      this.reportTitle = '';
      this.reportContent = '';
      this.loadReports(teamId);
    });
  }

  sendMessage(): void {
    const teamId = this.auth.currentUser()?.teamId;
    if (!teamId || !this.chatInput.trim()) return;
    this.chat.send(teamId, this.chatInput).subscribe((msg) => {
      this.messages.update((m) => [...m, msg]);
      this.chatInput = '';
    });
  }

  updateTaskStatus(task: Task, status: 'TODO' | 'IN_PROGRESS' | 'DONE'): void {
    this.teamTasks.updateStatus(task.id, status).subscribe({
      next: () => {
        const teamId = this.auth.currentUser()?.teamId;
        if (teamId) {
          this.loadTasks(teamId);
          this.dashboardRefresh.notify();
        }
      },
      error: () => {
        this.taskService.toggle(task.id).subscribe(() => {
          const teamId = this.auth.currentUser()?.teamId;
          if (teamId) {
            this.loadTasks(teamId);
            this.dashboardRefresh.notify();
          }
        });
      },
    });
  }
}
