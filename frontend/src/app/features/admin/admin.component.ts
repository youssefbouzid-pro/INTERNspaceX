import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatListModule } from '@angular/material/list';
import { Role, Team, User } from '../../core/models';
import { AdminService } from '../../core/services/admin.service';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatTableModule,
    MatChipsModule,
    MatButtonModule,
    MatIconModule,
    MatTabsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatListModule,
  ],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.scss',
})
export class AdminComponent implements OnInit {
  private readonly adminService = inject(AdminService);
  private readonly fb = inject(FormBuilder);

  users = signal<User[]>([]);
  teams = signal<Team[]>([]);
  dashboard = signal<Record<string, number>>({});
  showUserForm = false;
  showTeamForm = false;
  userColumns = ['fullName', 'email', 'role', 'score', 'actions'];

  searchForm = this.fb.group({ search: [''] });

  userForm = this.fb.group({
    fullName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    role: ['STUDENT' as Role, Validators.required],
  });

  teamForm = this.fb.group({
    name: ['', Validators.required],
    description: [''],
    teamLeaderId: [''],
    engineerSupervisorId: [''],
    memberIds: [[] as string[]],
  });

  students = () => this.users().filter((u) => u.role === 'STUDENT');
  engineers = () => this.users().filter((u) => u.role === 'ENGINEER');

  ngOnInit(): void {
    this.loadUsers();
    this.adminService.teams().subscribe((t) => this.teams.set(t));
    this.adminService.dashboard().subscribe((d) => this.dashboard.set(d));
  }

  loadUsers(): void {
    const search = this.searchForm.value.search?.trim();
    this.adminService.users(search || undefined).subscribe((u) => this.users.set(u));
  }

  saveUser(): void {
    if (this.userForm.invalid) {
      this.userForm.markAllAsTouched();
      return;
    }
    const v = this.userForm.getRawValue();
    this.adminService
      .createUser({
        fullName: v.fullName!,
        email: v.email!,
        password: v.password!,
        role: v.role!,
      })
      .subscribe(() => {
        this.showUserForm = false;
        this.userForm.reset({ role: 'STUDENT' });
        this.loadUsers();
      });
  }

  deleteUser(id: string): void {
    if (confirm('Delete this user?')) {
      this.adminService.deleteUser(id).subscribe(() => this.loadUsers());
    }
  }

  saveTeam(): void {
    if (this.teamForm.invalid) {
      this.teamForm.markAllAsTouched();
      return;
    }
    const v = this.teamForm.getRawValue();
    this.adminService
      .createTeam({
        name: v.name!,
        description: v.description ?? '',
        teamLeaderId: v.teamLeaderId || undefined,
        engineerSupervisorId: v.engineerSupervisorId || undefined,
        memberIds: v.memberIds ?? [],
      })
      .subscribe(() => {
        this.showTeamForm = false;
        this.teamForm.reset();
        this.adminService.teams().subscribe((t) => this.teams.set(t));
      });
  }

  deleteTeam(id: string): void {
    if (confirm('Delete this team?')) {
      this.adminService.deleteTeam(id).subscribe(() =>
        this.adminService.teams().subscribe((t) => this.teams.set(t))
      );
    }
  }
}
