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
import { EntryTypeService } from '../../services/entry-type.service';
import { EntryTypeResponse, EntryTypeUpdateRequest, Status } from '../../models/entry-type.model';

@Component({
  selector: 'app-entry-type-edit',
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
  templateUrl: './entry-type-edit.component.html',
})
export class EntryTypeEditComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly entryTypeService = inject(EntryTypeService);
  private readonly toastr = inject(ToastrService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly userIdEdit = 1;

  readonly formReady = signal<boolean>(false);
  readonly isLoading = signal<boolean>(true);

  entryTypeEditForm: FormGroup = this.fb.group({
    id: [{ value: '', disabled: true }],
    status: ['ACTIVE' as Status, [Validators.required]],
    description: ['', [Validators.required, Validators.maxLength(100)]],
    createdAt: [{ value: '', disabled: true }],
    updatedAt: [{ value: '', disabled: true }],
  });

  entryTypeId!: number;

  ngOnInit(): void {
    const idParam = this.activatedRoute.snapshot.paramMap.get('id');
    if (idParam) {
      this.entryTypeId = Number(idParam);
      this.getEntryTypeById(this.entryTypeId);
    } else {
      this.toastr.error('Identificador de tipo de lançamento não fornecido.');
      this.returnToSearch();
    }
  }

  getEntryTypeById(id: number): void {
    this.isLoading.set(true);
    this.entryTypeService.findById(id).subscribe({
      next: (response) => {
        this.entryTypeEditForm.patchValue({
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
        const detail = err?.error?.detail || 'Tipo de lançamento não encontrado.';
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

  editEntryType(): void {
    if (this.entryTypeEditForm.invalid) {
      this.entryTypeEditForm.markAllAsTouched();
      return;
    }

    const payload: EntryTypeUpdateRequest = {
      description: this.entryTypeEditForm.value.description.trim(),
      status: this.entryTypeEditForm.value.status,
      userIdEdit: this.userIdEdit,
    };

    this.entryTypeService.update(this.entryTypeId, payload).subscribe({
      next: () => {
        this.toastr.success('Tipo de lançamento atualizado com sucesso!');
        this.returnToSearch();
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao atualizar tipo de lançamento.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/cadastros/tipos-lancamento']);
  }
}
