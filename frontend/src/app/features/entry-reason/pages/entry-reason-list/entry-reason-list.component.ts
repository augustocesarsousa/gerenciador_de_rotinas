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
import { EntryReasonService } from '../../services/entry-reason.service';
import { EntryReasonResponse } from '../../models/entry-reason.model';

@Component({
  selector: 'app-entry-reason-list',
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
  templateUrl: './entry-reason-list.component.html',
})
export class EntryReasonListComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly entryReasonService = inject(EntryReasonService);

  readonly entryReasons = signal<EntryReasonResponse[]>([]);
  readonly totalElements = signal<number>(0);
  readonly pageSize = signal<number>(10);
  readonly pageIndex = signal<number>(0);

  readonly displayedColumns: string[] = ['id', 'description', 'status', 'actions'];

  searchForm: FormGroup = this.fb.group({
    description: [''],
    status: [''],
  });

  ngOnInit(): void {
    this.getAllEntryReasons();
  }

  getAllEntryReasons(): void {
    const filter = {
      description: this.searchForm.value.description,
      status: this.searchForm.value.status,
    };

    this.entryReasonService
      .findAll(filter, this.pageIndex(), this.pageSize())
      .subscribe({
        next: (page) => {
          this.entryReasons.set(page.content);
          this.totalElements.set(page.totalElements);
        },
        error: () => {
          this.entryReasons.set([]);
          this.totalElements.set(0);
        },
      });
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.getAllEntryReasons();
  }
}
