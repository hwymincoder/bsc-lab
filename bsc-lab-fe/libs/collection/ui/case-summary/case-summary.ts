import { DecimalPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import {
  CaseFile,
  CUSTOMER_TYPE_LABELS,
  DEBT_TYPE_LABELS,
  PRIORITY_LABELS,
  RECOVERY_STAGE_LABELS,
} from '@bsc-lab/collection/shared-data';
import { Tag } from '../tag/tag';

/** Thông tin định danh và chỉ số chính của hồ sơ (CW-02, CW-03). */
@Component({
  selector: 'col-case-summary',
  imports: [DecimalPipe, Tag],
  templateUrl: './case-summary.html',
  styleUrl: './case-summary.css',
})
export class CaseSummary {
  readonly caseFile = input.required<CaseFile>();

  protected readonly stageLabels = RECOVERY_STAGE_LABELS;
  protected readonly priorityLabels = PRIORITY_LABELS;
  protected readonly debtTypeLabels = DEBT_TYPE_LABELS;
  protected readonly customerTypeLabels = CUSTOMER_TYPE_LABELS;
}
