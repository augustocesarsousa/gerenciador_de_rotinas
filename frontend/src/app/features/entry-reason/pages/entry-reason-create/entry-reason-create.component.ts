import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { EntryReasonService } from '../../services/entry-reason.service';
import { EntryReasonCreateRequest } from '../../models/entry-reason.model';

@Component({
  selector: 'app-entry-reason-create',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './entry-reason-create.component.html',
})
export class EntryReasonCreateComponent {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly entryReasonService = inject(EntryReasonService);
  private readonly toastr = inject(ToastrService);
  private readonly userIdEdit = 1;

  entryReasonCreateForm: FormGroup = this.fb.group({
    description: ['', [Validators.required, Validators.maxLength(100)]],
  });

  createEntryReason(): void {
    if (this.entryReasonCreateForm.invalid) {
      this.entryReasonCreateForm.markAllAsTouched();
      return;
    }

    const payload: EntryReasonCreateRequest = {
      description: this.entryReasonCreateForm.value.description.trim(),
      userIdEdit: this.userIdEdit,
    };

    this.entryReasonService.create(payload).subscribe({
      next: () => {
        this.toastr.success('Motivo de lançamento cadastrado com sucesso!');
        this.returnToSearch();
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao cadastrar motivo de lançamento.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/cadastros/motivos-lancamento']);
  }
}
