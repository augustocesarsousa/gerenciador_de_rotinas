import { Routes } from '@angular/router';
import { EntryReasonListComponent } from './pages/entry-reason-list/entry-reason-list.component';
import { EntryReasonCreateComponent } from './pages/entry-reason-create/entry-reason-create.component';
import { EntryReasonEditComponent } from './pages/entry-reason-edit/entry-reason-edit.component';

export const entryReasonRoutes: Routes = [
  {
    path: '',
    component: EntryReasonListComponent,
  },
  {
    path: 'novo',
    component: EntryReasonCreateComponent,
  },
  {
    path: 'editar/:id',
    component: EntryReasonEditComponent,
  },
];
