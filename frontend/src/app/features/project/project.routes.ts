import { Routes } from '@angular/router';
import { ProjectListComponent } from './pages/project-list/project-list.component';
import { ProjectCreateComponent } from './pages/project-create/project-create.component';
import { ProjectEditComponent } from './pages/project-edit/project-edit.component';

export const projectRoutes: Routes = [
  {
    path: '',
    component: ProjectListComponent,
  },
  {
    path: 'novo',
    component: ProjectCreateComponent,
  },
  {
    path: 'editar/:id',
    component: ProjectEditComponent,
  },
];
