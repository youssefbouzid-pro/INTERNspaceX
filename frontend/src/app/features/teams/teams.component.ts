import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { TeamService } from '../../core/services/team.service';
import { Team } from '../../core/models';

@Component({
  selector: 'app-teams',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatListModule,
    MatIconModule,
    MatSnackBarModule,
  ],
  templateUrl: './teams.component.html',
  styleUrl: './teams.component.scss',
})
export class TeamsComponent implements OnInit {
  private readonly teamService = inject(TeamService);
  private readonly fb = inject(FormBuilder);
  private readonly snack = inject(MatSnackBar);

  teams = signal<Team[]>([]);
  form = this.fb.group({
    name: ['', Validators.required],
    memberEmails: [''],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.teamService.list().subscribe((t) => this.teams.set(t));
  }

  create(): void {
    if (this.form.invalid) return;
    const v = this.form.getRawValue();
    const emails = (v.memberEmails ?? '')
      .split(',')
      .map((e) => e.trim())
      .filter(Boolean);
    this.teamService.create(v.name!, emails).subscribe({
      next: () => {
        this.snack.open('Team created', 'OK', { duration: 3000 });
        this.form.reset();
        this.load();
      },
      error: (e) => this.snack.open(e.error?.error ?? 'Error', 'OK', { duration: 4000 }),
    });
  }
}
