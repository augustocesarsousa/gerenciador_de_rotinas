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
import { EntryReasonService } from '../../services/entry-reason.service';
import { EntryReasonResponse, EntryReasonUpdateRequest, Status } from '../../models/entry-reason.model';

@Component({
  selector: 'app-entry-reason-edit',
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
  templateUrl: './entry-reason-edit.component.html',
})
export class EntryReasonEditComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly entryReasonService = inject(EntryReasonService);
  private readonly toastr = inject(ToastrService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly userIdEdit = 1;

  readonly formReady = signal<boolean>(false);
  readonly isLoading = signal<boolean>(true);

  entryReasonEditForm: FormGroup = this.fb.group({
    id: [{ value: '', disabled: true }],
    status: ['ACTIVE' as Status, [Validators.required]],
    description: ['', [Validators.required, Validators.maxLength(100)]],
    createdAt: [{ value: '', disabled: true }],
    updatedAt: [{ value: '', disabled: true }],
  });

  entryReasonId!: number;

  ngOnInit(): void {
    const idParam = this.activatedRoute.snapshot.paramMap.get('id');
    if (idParam) {
      this.entryReasonId = Number(idParam);
      this.getEntryReasonById(this.entryReasonId);
    } else {
      this.toastr.error('Identificador de motivo de lançamento não fornecido.');
      this.returnToSearch();
    }
  }

  getEntryReasonById(id: number): void {
    this.isLoading.set(true);
    this.entryReasonService.findById(id).subscribe({
      next: (response) => {
        this.entryReasonEditForm.patchValue({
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
        const detail = err?.error?.detail || 'Motivo de lançamento não encontrado.';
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

  editEntryReason(): void {
    if (this.entryReasonEditForm.invalid) {
      this.entryReasonEditForm.markAllAsTouched();
      return;
    }

    const payload: EntryReasonUpdateRequest = {
      description: this.entryReasonEditForm.value.description.trim(),
      status: this.entryReasonEditForm.value.status,
      userIdEdit: this.userIdEdit,
    };

    this.entryReasonService.update(this.entryReasonId, payload).subscribe({
      next: () => {
        this.toastr.success('Motivo de lançamento atualizado com sucesso!');
        this.returnToSearch();
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao atualizar motivo de lançamento.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/cadastros/motivos-lancamento']);
  }
}
