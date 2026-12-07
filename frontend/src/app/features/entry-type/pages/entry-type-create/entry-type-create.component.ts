import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { EntryTypeService } from '../../services/entry-type.service';
import { EntryTypeCreateRequest } from '../../models/entry-type.model';

@Component({
  selector: 'app-entry-type-create',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './entry-type-create.component.html',
})
export class EntryTypeCreateComponent {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly entryTypeService = inject(EntryTypeService);
  private readonly toastr = inject(ToastrService);
  private readonly userIdEdit = 1;

  entryTypeCreateForm: FormGroup = this.fb.group({
    description: ['', [Validators.required, Validators.maxLength(100)]],
  });

  createEntryType(): void {
    if (this.entryTypeCreateForm.invalid) {
      this.entryTypeCreateForm.markAllAsTouched();
      return;
    }

    const payload: EntryTypeCreateRequest = {
      description: this.entryTypeCreateForm.value.description.trim(),
      userIdEdit: this.userIdEdit,
    };

    this.entryTypeService.create(payload).subscribe({
      next: () => {
        this.toastr.success('Tipo de lançamento cadastrado com sucesso!');
        this.returnToSearch();
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao cadastrar tipo de lançamento.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/cadastros/tipos-lancamento']);
  }
}
