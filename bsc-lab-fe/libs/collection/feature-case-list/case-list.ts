import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, input, linkedSignal, numberAttribute } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CaseFileApi } from '@bsc-lab/collection/data-access';
import {
  CaseFilePage,
  CUSTOMER_TYPE_LABELS,
  DEBT_TYPE_LABELS,
  PRIORITY_LABELS,
  RECOVERY_STAGE_LABELS,
} from '@bsc-lab/collection/shared-data';
import { Paginator, Tag } from '@bsc-lab/collection/ui';

/** Màn hình Danh sách hồ sơ nợ. Từ khóa và trang nằm trên URL nên mở lại vẫn đúng chỗ. */
@Component({
  selector: 'col-case-list',
  imports: [DatePipe, DecimalPipe, Paginator, RouterLink, Tag],
  templateUrl: './case-list.html',
  styleUrl: './case-list.css',
})
export class CaseList {
  readonly keyword = input('', { transform: (value: string | undefined) => value ?? '' });
  readonly page = input(0, { transform: (value: unknown) => numberAttribute(value, 0) });
  readonly size = input(10, { transform: (value: unknown) => numberAttribute(value, 10) });

  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  /** Lời báo từ màn hình trước. Dùng info nên tải lại trang thì không hiện lại. */
  protected readonly notice = (
    this.router.currentNavigation()?.extras.info as { notice?: string } | undefined
  )?.notice;

  protected readonly cases = inject(CaseFileApi).search(() => ({
    keyword: this.keyword(),
    page: this.page(),
    size: this.size(),
  }));

  /** Giữ trang đang xem trong lúc tải trang mới, để bảng không nháy. */
  protected readonly shown = linkedSignal<CaseFilePage | undefined, CaseFilePage | undefined>({
    source: () => (this.cases.hasValue() ? this.cases.value() : undefined),
    computation: (latest, previous) => latest ?? previous?.value,
  });

  protected readonly stageLabels = RECOVERY_STAGE_LABELS;
  protected readonly priorityLabels = PRIORITY_LABELS;
  protected readonly debtTypeLabels = DEBT_TYPE_LABELS;
  protected readonly customerTypeLabels = CUSTOMER_TYPE_LABELS;

  protected show(queryParams: { keyword?: string | null; page?: number; size?: number }): void {
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      queryParamsHandling: 'merge',
    });
  }
}
