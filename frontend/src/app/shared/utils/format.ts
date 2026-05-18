import { Priority } from '../../core/models';

export function formatMinutes(minutes: number): string {
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  if (h === 0) return `${m}m`;
  if (m === 0) return `${h}h`;
  return `${h}h ${m}m`;
}

export function priorityColor(priority: Priority): string {
  switch (priority) {
    case 'HIGH':
      return 'warn';
    case 'MEDIUM':
      return 'accent';
    default:
      return 'primary';
  }
}

export function mondayOfWeek(d = new Date()): string {
  const date = new Date(d);
  const day = date.getDay();
  const diff = date.getDate() - day + (day === 0 ? -6 : 1);
  date.setDate(diff);
  return date.toISOString().slice(0, 10);
}
