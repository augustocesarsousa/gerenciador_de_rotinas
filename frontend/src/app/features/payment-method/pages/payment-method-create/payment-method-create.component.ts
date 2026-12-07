import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { PaymentMethodService } from '../../services/payment-method.service';
import { PaymentMethodCreateRequest } from '../../models/payment-method.model';

@Component({
  selector: 'app-payment-method-create',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './payment-method-create.component.html',
})
export class PaymentMethodCreateComponent {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly paymentMethodService = inject(PaymentMethodService);
  private readonly toastr = inject(ToastrService);
  private readonly userIdEdit = 1;

  paymentMethodCreateForm: FormGroup = this.fb.group({
    description: ['', [Validators.required, Validators.maxLength(100)]],
  });

  createPaymentMethod(): void {
    if (this.paymentMethodCreateForm.invalid) {
      this.paymentMethodCreateForm.markAllAsTouched();
      return;
    }

    const payload: PaymentMethodCreateRequest = {
      description: this.paymentMethodCreateForm.value.description.trim(),
      userIdEdit: this.userIdEdit,
    };

    this.paymentMethodService.create(payload).subscribe({
      next: () => {
        this.toastr.success('Forma de pagamento cadastrada com sucesso!');
        this.returnToSearch();
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao cadastrar forma de pagamento.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/cadastros/formas-pagamento']);
  }
}
