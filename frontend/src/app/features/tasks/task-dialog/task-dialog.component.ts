import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { Priority, Task, TaskCategory, TaskRequest } from '../../../core/models';

export interface TaskDialogData {
  task?: Task;
}

@Component({
  selector: 'app-task-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatDatepickerModule,
    MatNativeDateModule,
  ],
  templateUrl: './task-dialog.component.html',
  styleUrl: './task-dialog.component.scss',
})
export class TaskDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly ref = inject(MatDialogRef<TaskDialogComponent>);
  readonly data = inject<TaskDialogData>(MAT_DIALOG_DATA);

  priorities: Priority[] = ['HIGH', 'MEDIUM', 'LOW'];
  categories: TaskCategory[] = [
    'ASSIGNMENT',
    'PROJECT',
    'STUDY',
    'EXAM',
    'PERSONAL',
    'OTHER',
  ];

  form = this.fb.group({
    title: [this.data.task?.title ?? '', Validators.required],
    description: [this.data.task?.description ?? ''],
    deadline: [
      this.data.task?.deadline ? new Date(this.data.task.deadline) : new Date(),
      Validators.required,
    ],
    priority: [this.data.task?.priority ?? ('MEDIUM' as Priority), Validators.required],
    estimatedMinutes: [this.data.task?.estimatedMinutes ?? 60, [Validators.required, Validators.min(15)]],
    category: [this.data.task?.category ?? ('OTHER' as TaskCategory), Validators.required],
  });

  save(): void {
    if (this.form.invalid) return;
    const v = this.form.getRawValue();
    const deadline = (v.deadline as Date).toISOString().slice(0, 10);
    const payload: TaskRequest = {
      title: v.title!,
      description: v.description ?? '',
      deadline,
      priority: v.priority!,
      estimatedMinutes: v.estimatedMinutes!,
      category: v.category!,
    };
    this.ref.close(payload);
  }

  cancel(): void {
    this.ref.close();
  }
}
