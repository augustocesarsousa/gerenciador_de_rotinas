import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { RouterModule } from '@angular/router';
import { PaymentMethodService } from '../../services/payment-method.service';
import { PaymentMethodResponse } from '../../models/payment-method.model';

@Component({
  selector: 'app-payment-method-list',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatPaginatorModule,
  ],
  templateUrl: './payment-method-list.component.html',
})
export class PaymentMethodListComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly paymentMethodService = inject(PaymentMethodService);

  readonly paymentMethods = signal<PaymentMethodResponse[]>([]);
  readonly totalElements = signal<number>(0);
  readonly pageSize = signal<number>(10);
  readonly pageIndex = signal<number>(0);

  readonly displayedColumns: string[] = ['id', 'description', 'status', 'actions'];

  searchForm: FormGroup = this.fb.group({
    description: [''],
    status: [''],
  });

  ngOnInit(): void {
    this.getAllPaymentMethods();
  }

  getAllPaymentMethods(): void {
    const filter = {
      description: this.searchForm.value.description,
      status: this.searchForm.value.status,
    };

    this.paymentMethodService
      .findAll(filter, this.pageIndex(), this.pageSize())
      .subscribe({
        next: (page) => {
          this.paymentMethods.set(page.content);
          this.totalElements.set(page.totalElements);
        },
        error: () => {
          this.paymentMethods.set([]);
          this.totalElements.set(0);
        },
      });
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.getAllPaymentMethods();
  }
}
