import { Component, input } from '@angular/core';

/** Nhãn ngắn trong bảng và phần đầu hồ sơ. Màu chỉ bổ sung cho chữ, không thay chữ. */
@Component({
  selector: 'col-tag',
  template: `<ng-content />`,
  styleUrl: './tag.css',
  host: { '[class.warning]': "tone() === 'warning'" },
})
export class Tag {
  readonly tone = input<'neutral' | 'warning'>('neutral');
}
