import { ChangeDetectorRef, Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { PaymentMethodService } from '../../services/payment-method.service';
import { PaymentMethodResponse, PaymentMethodUpdateRequest, Status } from '../../models/payment-method.model';

@Component({
  selector: 'app-payment-method-edit',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatRadioModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './payment-method-edit.component.html',
})
export class PaymentMethodEditComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly paymentMethodService = inject(PaymentMethodService);
  private readonly toastr = inject(ToastrService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly userIdEdit = 1;

  readonly formReady = signal<boolean>(false);
  readonly isLoading = signal<boolean>(true);

  paymentMethodEditForm: FormGroup = this.fb.group({
    id: [{ value: '', disabled: true }],
    status: ['ACTIVE' as Status, [Validators.required]],
    description: ['', [Validators.required, Validators.maxLength(100)]],
    createdAt: [{ value: '', disabled: true }],
    updatedAt: [{ value: '', disabled: true }],
  });

  paymentMethodId!: number;

  ngOnInit(): void {
    const idParam = this.activatedRoute.snapshot.paramMap.get('id');
    if (idParam) {
      this.paymentMethodId = Number(idParam);
      this.getPaymentMethodById(this.paymentMethodId);
    } else {
      this.toastr.error('Identificador de forma de pagamento não fornecido.');
      this.returnToSearch();
    }
  }

  getPaymentMethodById(id: number): void {
    this.isLoading.set(true);
    this.paymentMethodService.findById(id).subscribe({
      next: (response) => {
        this.paymentMethodEditForm.patchValue({
          id: response.id,
          status: response.status,
          description: response.description,
          createdAt: this.formatDate(response.createdAt),
          updatedAt: this.formatDate(response.updatedAt),
        });
        this.isLoading.set(false);
        this.formReady.set(true);
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isLoading.set(false);
        const detail = err?.error?.detail || 'Forma de pagamento não encontrada.';
        this.toastr.error(detail);
        this.returnToSearch();
      },
    });
  }

  formatDate(dateString?: string): string {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleString('pt-BR');
  }

  editPaymentMethod(): void {
    if (this.paymentMethodEditForm.invalid) {
      this.paymentMethodEditForm.markAllAsTouched();
      return;
    }

    const payload: PaymentMethodUpdateRequest = {
      description: this.paymentMethodEditForm.value.description.trim(),
      status: this.paymentMethodEditForm.value.status,
      userIdEdit: this.userIdEdit,
    };

    this.paymentMethodService.update(this.paymentMethodId, payload).subscribe({
      next: () => {
        this.toastr.success('Forma de pagamento atualizada com sucesso!');
        this.returnToSearch();
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao atualizar forma de pagamento.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/cadastros/formas-pagamento']);
  }
}
