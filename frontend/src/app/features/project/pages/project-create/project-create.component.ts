import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { ProjectService } from '../../services/project.service';
import { ProjectCreateRequest } from '../../models/project.model';

@Component({
  selector: 'app-project-create',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
  ],
  templateUrl: './project-create.component.html',
})
export class ProjectCreateComponent {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly projectService = inject(ProjectService);
  private readonly toastr = inject(ToastrService);
  private readonly userIdEdit = 1;

  projectCreateForm: FormGroup = this.fb.group({
    description: ['', [Validators.required, Validators.maxLength(100)]],
  });

  createProject(): void {
    if (this.projectCreateForm.invalid) {
      this.projectCreateForm.markAllAsTouched();
      return;
    }

    const payload: ProjectCreateRequest = {
      description: this.projectCreateForm.value.description.trim(),
      userIdEdit: this.userIdEdit,
    };

    this.projectService.create(payload).subscribe({
      next: () => {
        this.toastr.success('Projeto cadastrado com sucesso!');
        this.returnToSearch();
      },
      error: (err) => {
        const detail = err?.error?.detail || 'Erro ao cadastrar projeto.';
        this.toastr.error(detail);
      },
    });
  }

  returnToSearch(): void {
    this.router.navigate(['/financeiro/cadastros/projetos']);
  }
}
