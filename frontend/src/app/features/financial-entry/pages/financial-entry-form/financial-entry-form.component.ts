import { ChangeDetectorRef, Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatRadioModule } from '@angular/material/radio';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { FinancialEntryService } from '../../services/financial-entry.service';
import {
  FinancialEntryCreateRequest,
  FinancialEntryResponse,
  FinancialEntryStatus,
  FinancialEntryUpdateRequest,
  OperationType,
} from '../../models/financial-entry.model';
import { BankAccountService } from '../../../bank-account/services/bank-account.service';
import { BankAccountResponse } from '../../../bank-account/models/bank-account.model';
import { PersonService } from '../../../person/services/person.service';
import { IPerson } from '../../../person/interfaces/person.interface';
import { PaymentMethodService } from '../../../payment-method/services/payment-method.service';
import { PaymentMethodResponse } from '../../../payment-method/models/payment-method.model';
import { EntryTypeService } from '../../../entry-type/services/entry-type.service';
import { EntryTypeResponse } from '../../../entry-type/models/entry-type.model';
import { EntryReasonService } from '../../../entry-reason/services/entry-reason.service';
import { EntryReasonResponse } from '../../../entry-reason/models/entry-reason.model';
import { ProjectService } from '../../../project/services/project.service';
import { ProjectResponse } from '../../../project/models/project.model';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-financial-entry-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatRadioModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './financial-entry-form.component.html',
})
export class FinancialEntryFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly financialEntryService = inject(FinancialEntryService);
  private readonly bankAccountService = inject(BankAccountService);
  private readonly personService = inject(PersonService);
  private readonly paymentMethodService = inject(PaymentMethodService);
  private readonly entryTypeService = inject(EntryTypeService);
  private readonly entryReasonService = inject(EntryReasonService);
  private readonly projectService = inject(ProjectService);
  private readonly toastr = inject(ToastrService);
  private readonly cdr = inject(ChangeDetectorRef);

  readonly isEditMode = signal<boolean>(false);
  readonly formReady = signal<boolean>(false);
  readonly isLoading = signal<boolean>(true);
  readonly entryStatus = signal<FinancialEntryStatus>('CONFIRMED');

  readonly bankAccounts = signal<BankAccountResponse[]>([]);
  readonly persons = signal<IPerson[]>([]);
  readonly paymentMethods = signal<PaymentMethodResponse[]>([]);
  readonly entryTypes = signal<EntryTypeResponse[]>([]);
  readonly entryReasons = signal<EntryReasonResponse[]>([]);
  readonly projects = signal<ProjectResponse[]>([]);

  entryId!: number;

  entryForm: FormGroup = this.fb.group({
    id: [{ value: '', disabled: true }],
    operationType: ['CREDIT' as OperationType, [Validators.required]],
    bankAccountId: ['', [Validators.required]],
    personId: ['', [Validators.required]],
    amount: ['', [Validators.required, Validators.min(0.01)]],
    paymentDate: ['', [Validators.required]],
    competenceDate: ['', [Validators.required]],
    paymentMethodId: ['', [Validators.required]],
    entryTypeId: ['', [Validators.required]],
    entryReasonId: ['', [Validators.required]],
    projectId: [null],
    documentNumber: ['', [Validators.maxLength(60)]],
    description: ['', [Validators.maxLength(255)]],
    createdAt: [{ value: '', disabled: true }],
    updatedAt: [{ value: '', disabled: true }],
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEditMode.set(true);
      this.entryId = Number(idParam);
    }

    this.loadDropdownsAndInit();
  }

  loadDropdownsAndInit(): void {
    this.isLoading.set(true);

    forkJoin({
      bankAccounts: this.bankAccountService.findAll({ status: 'ACTIVE' }, 0, 100),
      persons: this.personService.getAllPersons({ status: 'ACTIVE' }, 0, 100),
      paymentMethods: this.paymentMethodService.findActive(),
      entryTypes: this.entryTypeService.findActive(),
      entryReasons: this.entryReasonService.findActive(),
      projects: this.projectService.findActive(),
    }).subscribe({
      next: (results) => {
        this.bankAccounts.set(results.bankAccounts.content || []);
        this.persons.set(results.persons.content || []);
        this.paymentMethods.set(results.paymentMethods || []);
        this.entryTypes.set(results.entryTypes || []);
        this.entryReasons.set(results.entryReasons || []);
        this.projects.set(results.projects || []);

        if (this.isEditMode()) {
          this.loadEntryForEdit(this.entryId);
        } else {
          // Preencher datas padrão com o dia atual
          const today = new Date().toISOString().split('T')[0];
          this.entryForm.patchValue({
            paymentDate: today,
            competenceDate: today,
          });
          this.isLoading.set(false);
          this.formReady.set(true);
        }
      },
      error: () => {
        this.toastr.error('Erro ao carregar dados auxiliares do formulário.');
        this.isLoading.set(false);
      },
    });
  }

  loadEntryForEdit(id: number): void {
    this.financialEntryService.findById(id).subscribe({
      next: (entry) => {
        this.entryStatus.set(entry.status);

        this.entryForm.patchValue({
          id: entry.id,
          operationType: entry.operationType,
          bankAccountId: entry.bankAccountId,
          personId: entry.personId,
          amount: entry.amount,
          paymentDate: entry.paymentDate,
          competenceDate: entry.competenceDate,
          paymentMethodId: entry.paymentMethodId,
          entryTypeId: entry.entryTypeId,
          entryReasonId: entry.entryReasonId,
          projectId: entry.projectId || null,
          documentNumber: entry.documentNumber || '',
          description: entry.description || '',
          createdAt: this.formatDate(entry.createdAt),
          updatedAt: this.formatDate(entry.updatedAt),
        });

        if (entry.status === 'CANCELLED') {
          this.entryForm.disable();
        }

        this.isLoading.set(false);
        this.formReady.set(true);
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isLoading.set(false);
        const detail = err?.error?.detail || 'Lançamento financeiro não encontrado.';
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

  saveEntry(): void {
    if (this.entryForm.invalid) {
      this.entryForm.markAllAsTouched();
      return;
    }

    const val = this.entryForm.getRawValue();

    if (this.isEditMode()) {
      const updatePayload: FinancialEntryUpdateRequest = {
        operationType: val.operationType,
        bankAccountId: Number(val.bankAccountId),
        personId: Number(val.personId),
        paymentMethodId: Number(val.paymentMethodId),
        entryTypeId: Number(val.entryTypeId),
        entryReasonId: Number(val.entryReasonId),
        projectId: val.projectId ? Number(val.projectId) : null,
        amount: Number(val.amount),
        paymentDate: val.paymentDate,
        competenceDate: val.competenceDate,
        documentNumber: val.documentNumber?.trim() || null,
        description: val.description?.trim() || null,
        userIdEdit: 1,
      };

      this.financialEntryService.update(this.entryId, updatePayload).subscribe({
        next: () => {
          this.toastr.success('Lançamento financeiro atualizado com sucesso!');
          this.returnToSearch();
        },
        error: (err) => {
          const detail = err?.error?.detail || 'Erro ao atualizar lançamento financeiro.';
          this.toastr.error(detail);
        },
      });
    } else {
      const createPayload: FinancialEntryCreateRequest = {
        operationType: val.operationType,
        bankAccountId: Number(val.bankAccountId),
        personId: Number(val.personId),
        paymentMethodId: Number(val.paymentMethodId),
        entryTypeId: Number(val.entryTypeId),
        entryReasonId: Number(val.entryReasonId),
        projectId: val.projectId ? Number(val.projectId) : null,
        amount: Number(val.amount),
        paymentDate: val.paymentDate,
        competenceDate: val.competenceDate,
        documentNumber: val.documentNumber?.trim() || null,
        description: val.description?.trim() || null,
        userIdEdit: 1,
      };

      this.financialEntryService.create(createPayload).subscribe({
        next: () => {
          this.toastr.success('Lançamento financeiro cadastrado com sucesso!');
          this.returnToSearch();
        },
        error: (err) => {
          const detail = err?.error?.detail || 'Erro ao cadastrar lançamento financeiro.';
          this.toastr.error(detail);
        },
      });
    }
  }

  cancelEntry(): void {
    if (!confirm('Tem certeza de que deseja cancelar este lançamento financeiro? Essa operação efetuará o estorno do saldo bancário.')) {
      return;
    }

    this.financialEntryService.cancel(this.entryId, 1).subscribe({
      next: () => {
        this.toastr.warning('Lançamento financeiro cancelado com sucesso!');
        this.loadEntryForEdit(this.entryId);
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao cancelar lançamento financeiro.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/lancamentos']);
  }
}
