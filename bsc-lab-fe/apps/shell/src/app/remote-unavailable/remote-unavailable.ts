import { Component } from '@angular/core';

/** Hiện khi shell chạy nhưng remote chưa chạy, để người dùng không gặp trang trắng. */
@Component({
  selector: 'shell-remote-unavailable',
  template: `
    <div class="alert danger" role="alert">
      Chưa mở được chức năng này. Hãy thử tải lại trang sau ít phút.
      <button type="button" class="button secondary" (click)="reload()">Tải lại trang</button>
    </div>
  `,
})
export class RemoteUnavailable {
  protected reload(): void {
    location.reload();
  }
}
