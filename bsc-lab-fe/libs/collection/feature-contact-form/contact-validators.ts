import { AbstractControl, ValidationErrors } from '@angular/forms';

/** Cùng quy tắc với ContactValidator ở backend (RSD tr.36). */

export function contentLength(control: AbstractControl<string>): ValidationErrors | null {
  const length = control.value.trim().length;
  return length < 20 || length > 4000 ? { content: true } : null;
}

export function requiredWhenFollowUp(control: AbstractControl<string>): ValidationErrors | null {
  const needed = control.parent?.get('result')?.value === 'FOLLOW_UP';
  return needed && !control.value ? { followUpRequired: true } : null;
}

export function futureDate(control: AbstractControl<string>): ValidationErrors | null {
  return control.value && new Date(control.value) <= new Date() ? { followUpPast: true } : null;
}
