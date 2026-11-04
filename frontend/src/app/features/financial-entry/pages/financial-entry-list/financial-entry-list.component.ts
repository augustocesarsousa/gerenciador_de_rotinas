import { Component, OnInit, computed, inject, signal } from '@angular/core';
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
import { FinancialEntryService } from '../../services/financial-entry.service';
import { FinancialEntryResponse } from '../../models/financial-entry.model';
import { BankAccountService } from '../../../bank-account/services/bank-account.service';
import {
  AccountBalanceSummaryItem,
  BalanceSummaryResponse,
} from '../../../bank-account/models/bank-account.model';
import { EntryTypeService } from '../../../entry-type/services/entry-type.service';
import { EntryTypeResponse } from '../../../entry-type/models/entry-type.model';
import { EntryReasonService } from '../../../entry-reason/services/entry-reason.service';
import { EntryReasonResponse } from '../../../entry-reason/models/entry-reason.model';
import { ProjectService } from '../../../project/services/project.service';
import { ProjectResponse } from '../../../project/models/project.model';

@Component({
  selector: 'app-financial-entry-list',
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
  templateUrl: './financial-entry-list.component.html',
})
export class FinancialEntryListComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly financialEntryService = inject(FinancialEntryService);
  private readonly bankAccountService = inject(BankAccountService);
  private readonly entryTypeService = inject(EntryTypeService);
  private readonly entryReasonService = inject(EntryReasonService);
  private readonly projectService = inject(ProjectService);

  readonly financialEntries = signal<FinancialEntryResponse[]>([]);
  readonly bankAccounts = signal<AccountBalanceSummaryItem[]>([]);
  readonly entryTypes = signal<EntryTypeResponse[]>([]);
  readonly entryReasons = signal<EntryReasonResponse[]>([]);
  readonly projects = signal<ProjectResponse[]>([]);

  readonly balanceSummary = signal<BalanceSummaryResponse | null>(null);
  readonly selectedBankAccountId = signal<number | null>(null);

  readonly displayedBalance = computed<number>(() => {
    const summary = this.balanceSummary();
    if (!summary) {
      return 0;
    }
    const accountId = this.selectedBankAccountId();
    if (!accountId) {
      return summary.totalBalance;
    }
    const account = summary.accounts.find((a) => a.id === accountId);
    return account ? account.currentBalance : summary.totalBalance;
  });

  readonly totalElements = signal<number>(0);
  readonly pageSize = signal<number>(10);
  readonly pageIndex = signal<number>(0);

  readonly displayedColumns: string[] = [
    'paymentDate',
    'operationType',
    'bankAccount',
    'person',
    'entryType',
    'entryReason',
    'project',
    'amount',
    'status',
    'actions',
  ];

  searchForm: FormGroup = this.fb.group({
    startDate: [''],
    endDate: [''],
    bankAccountId: [''],
    operationType: [''],
    entryTypeId: [''],
    entryReasonId: [''],
    projectId: [''],
    status: [''],
  });

  ngOnInit(): void {
    this.loadAuxiliaryData();
    this.setupAccountChangeListener();
  }

  setupAccountChangeListener(): void {
    this.searchForm.get('bankAccountId')?.valueChanges.subscribe((value) => {
      const accountId = value ? Number(value) : null;
      this.selectedBankAccountId.set(accountId);
    });
  }

  loadAuxiliaryData(): void {
    this.bankAccountService.getBalanceSummary().subscribe({
      next: (summary) => {
        this.balanceSummary.set(summary);
        this.bankAccounts.set(summary.accounts);
      },
      error: () => {
        this.balanceSummary.set(null);
        this.bankAccounts.set([]);
      },
    });

    this.entryTypeService.findActive().subscribe({
      next: (types) => this.entryTypes.set(types),
    });

    this.entryReasonService.findActive().subscribe({
      next: (reasons) => this.entryReasons.set(reasons),
    });

    this.projectService.findActive().subscribe({
      next: (projs) => this.projects.set(projs),
    });
  }

  onSearch(): void {
    this.pageIndex.set(0);
    this.getAllFinancialEntries();
  }

  getAllFinancialEntries(): void {
    const formVal = this.searchForm.value;
    const filter = {
      startDate: formVal.startDate || undefined,
      endDate: formVal.endDate || undefined,
      bankAccountId: formVal.bankAccountId ? Number(formVal.bankAccountId) : undefined,
      operationType: formVal.operationType || undefined,
      entryTypeId: formVal.entryTypeId ? Number(formVal.entryTypeId) : undefined,
      entryReasonId: formVal.entryReasonId ? Number(formVal.entryReasonId) : undefined,
      projectId: formVal.projectId ? Number(formVal.projectId) : undefined,
      status: formVal.status || undefined,
    };

    this.financialEntryService
      .findAll(filter, this.pageIndex(), this.pageSize())
      .subscribe({
        next: (page) => {
          this.financialEntries.set(page.content);
          this.totalElements.set(page.totalElements);
        },
        error: () => {
          this.financialEntries.set([]);
          this.totalElements.set(0);
        },
      });
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.getAllFinancialEntries();
  }
}
