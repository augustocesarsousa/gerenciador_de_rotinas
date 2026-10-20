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
import { ProjectService } from '../../services/project.service';
import { ProjectResponse, ProjectUpdateRequest, Status } from '../../models/project.model';

@Component({
  selector: 'app-project-edit',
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
  templateUrl: './project-edit.component.html',
})
export class ProjectEditComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly activatedRoute = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly projectService = inject(ProjectService);
  private readonly toastr = inject(ToastrService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly userIdEdit = 1;

  readonly formReady = signal<boolean>(false);
  readonly isLoading = signal<boolean>(true);

  projectEditForm: FormGroup = this.fb.group({
    id: [{ value: '', disabled: true }],
    status: ['ACTIVE' as Status, [Validators.required]],
    description: ['', [Validators.required, Validators.maxLength(100)]],
    createdAt: [{ value: '', disabled: true }],
    updatedAt: [{ value: '', disabled: true }],
  });

  projectId!: number;

  ngOnInit(): void {
    const idParam = this.activatedRoute.snapshot.paramMap.get('id');
    if (idParam) {
      this.projectId = Number(idParam);
      this.getProjectById(this.projectId);
    } else {
      this.toastr.error('Identificador de projeto não fornecido.');
      this.returnToSearch();
    }
  }

  getProjectById(id: number): void {
    this.isLoading.set(true);
    this.projectService.findById(id).subscribe({
      next: (response) => {
        this.projectEditForm.patchValue({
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
        const detail = err?.error?.detail || 'Projeto não encontrado.';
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

  editProject(): void {
    if (this.projectEditForm.invalid) {
      this.projectEditForm.markAllAsTouched();
      return;
    }

    const payload: ProjectUpdateRequest = {
      description: this.projectEditForm.value.description.trim(),
      status: this.projectEditForm.value.status,
      userIdEdit: this.userIdEdit,
    };

    this.projectService.update(this.projectId, payload).subscribe({
      next: () => {
        this.toastr.success('Projeto atualizado com sucesso!');
        this.returnToSearch();
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao atualizar projeto.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/cadastros/projetos']);
  }
}
