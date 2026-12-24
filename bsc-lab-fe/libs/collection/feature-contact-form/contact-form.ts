import { DatePipe } from '@angular/common';
import {
  afterRenderEffect,
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  input,
  linkedSignal,
  signal,
} from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiError, CaseFileApi, ContactApi, toApiError } from '@bsc-lab/collection/data-access';
import {
  CaseFile,
  CONTACT_RESULT_LABELS,
  CONTACT_RESULTS_BY_TYPE,
  CONTACT_TYPE_LABELS,
  ContactCreateRequest,
  ContactResult,
  ContactType,
} from '@bsc-lab/collection/shared-data';
import { CaseSummary } from '@bsc-lab/collection/ui';
import { firstValueFrom } from 'rxjs';
import { contentLength, futureDate, requiredWhenFollowUp } from './contact-validators';

type FieldName = 'contactType' | 'result' | 'phone' | 'content' | 'followUpAt';

const CLIENT_ERRORS: Record<string, string> = {
  contactType: 'Hãy chọn loại hình tác nghiệp.',
  result: 'Hãy chọn kết quả.',
  content: 'Nội dung phải từ 20 đến 4.000 ký tự.',
  followUpRequired: 'Kết quả Cần theo dõi phải có lịch theo dõi tiếp.',
  followUpPast: 'Lịch theo dõi tiếp phải ở tương lai.',
};

/** Màn hình Ghi nhận liên hệ (CW-16, RSD tr.35-36). */
@Component({
  selector: 'col-contact-form',
  imports: [CaseSummary, DatePipe, ReactiveFormsModule],
  templateUrl: './contact-form.html',
  styleUrl: './contact-form.css',
})
export class ContactForm {
  readonly caseId = input.required<string>();

  private readonly contactApi = inject(ContactApi);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);

  protected readonly caseFile = inject(CaseFileApi).getById(this.caseId);
  protected readonly loadError = computed(() => {
    const error = this.caseFile.error();
    return error && toApiError(error);
  });

  protected readonly form = inject(NonNullableFormBuilder).group({
    contactType: ['' as ContactType | '', Validators.required],
    result: ['' as ContactResult | '', Validators.required],
    phone: '',
    content: ['', contentLength],
    followUpAt: ['', [requiredWhenFollowUp, futureDate]],
  });
  protected readonly value = toSignal(this.form.valueChanges, { initialValue: this.form.value });

  protected readonly contactTypes = Object.keys(CONTACT_TYPE_LABELS) as ContactType[];
  protected readonly results = computed<readonly ContactResult[]>(() => {
    const type = this.value().contactType;
    return type ? CONTACT_RESULTS_BY_TYPE[type] : [];
  });
  protected readonly contentCount = computed(() => this.value().content?.trim().length ?? 0);
  protected readonly followUpNeeded = computed(() => this.value().result === 'FOLLOW_UP');
  protected readonly contactTypeLabels = CONTACT_TYPE_LABELS;
  protected readonly resultLabels = CONTACT_RESULT_LABELS;

  protected readonly saving = signal(false);
  /** Lỗi của lần lưu gần nhất, tự bỏ khi chuyển sang hồ sơ khác. */
  protected readonly failure = linkedSignal<string, ApiError | undefined>({
    source: this.caseId,
    computation: () => undefined,
  });

  constructor() {
    const { contactType, result, phone, followUpAt } = this.form.controls;

    // Đổi loại hình thì bỏ kết quả không còn dùng được (BR-16-01).
    contactType.valueChanges.pipe(takeUntilDestroyed()).subscribe((type) => {
      if (type && result.value && !CONTACT_RESULTS_BY_TYPE[type].includes(result.value)) {
        result.setValue('');
      }
    });
    // Kết quả quyết định lịch theo dõi có bắt buộc hay không (BR-16-03).
    result.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe(() => followUpAt.updateValueAndValidity());

    // Chuyển thẳng sang form hồ sơ khác thì Angular dùng lại component này, nên phải tự xóa form.
    effect(() => {
      this.caseId();
      this.form.reset();
    });
    effect(() => {
      const customerPhone = this.caseFile.hasValue() ? this.caseFile.value()?.phone : undefined;
      if (customerPhone && phone.pristine) {
        phone.setValue(customerPhone);
      }
    });
    // Lỗi máy chủ trả về chỉ hiện trên trường sau khi vẽ lại, nên chờ vẽ xong mới đưa con trỏ tới.
    afterRenderEffect({
      write: () => {
        if (this.failure()) {
          this.focusFirstError();
        }
      },
    });
  }

  protected errorOf(name: FieldName): string | undefined {
    const control = this.form.controls[name];
    if (!control.errors || !(control.touched || control.dirty)) {
      return undefined;
    }
    const [key, detail] = Object.entries(control.errors)[0];
    return key === 'server' ? detail : (CLIENT_ERRORS[key] ?? CLIENT_ERRORS[name]);
  }

  protected async save(caseFile: CaseFile): Promise<void> {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      this.focusFirstError();
      return;
    }
    this.saving.set(true);
    this.failure.set(undefined);
    try {
      await firstValueFrom(this.contactApi.create(caseFile.caseId, this.toRequest(caseFile)));
      await this.router.navigate(['../../..'], {
        relativeTo: this.route,
        queryParamsHandling: 'preserve',
        info: { notice: `Đã ghi nhận liên hệ với ${caseFile.customerName}, đang chờ kiểm soát.` },
      });
    } catch (error) {
      this.showFailure(toApiError(error));
    } finally {
      this.saving.set(false);
    }
  }

  /** Lấy phiên bản mới của hồ sơ; nội dung đang nhập vẫn giữ nguyên (BR-16-05). */
  protected reloadCase(): void {
    this.failure.set(undefined);
    this.caseFile.reload();
  }

  private toRequest(caseFile: CaseFile): ContactCreateRequest {
    const { contactType, result, phone, content, followUpAt } = this.form.getRawValue();
    return {
      contactType: contactType as ContactType,
      result: result as ContactResult,
      phone: phone.trim() || null,
      content: content.trim(),
      followUpAt: followUpAt ? new Date(followUpAt).toISOString() : null,
      caseRowVersion: caseFile.rowVersion,
    };
  }

  private showFailure(error: ApiError): void {
    this.failure.set(error);
    for (const { field, message } of error.errors) {
      this.form.get(field)?.setErrors({ server: message });
    }
  }

  private focusFirstError(): void {
    this.host.nativeElement.querySelector<HTMLElement>('.ng-invalid[formControlName]')?.focus();
  }
}
