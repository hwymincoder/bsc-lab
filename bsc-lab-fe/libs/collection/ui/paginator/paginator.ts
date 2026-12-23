import { Component, computed, input, output } from '@angular/core';

/** Phân trang 10, 20 hoặc 50 dòng (RSD tr.58). Trang đánh số từ 0 như API. */
@Component({
  selector: 'col-paginator',
  templateUrl: './paginator.html',
  styleUrl: './paginator.css',
})
export class Paginator {
  readonly page = input.required<number>();
  readonly size = input.required<number>();
  readonly totalItems = input.required<number>();
  readonly pageChange = output<number>();
  readonly sizeChange = output<number>();

  protected readonly sizes = [10, 20, 50];
  protected readonly from = computed(() => this.page() * this.size() + 1);
  protected readonly to = computed(() =>
    Math.min(this.from() + this.size() - 1, this.totalItems()),
  );
}
