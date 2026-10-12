import { Routes } from '@angular/router';
import { EntryTypeListComponent } from './pages/entry-type-list/entry-type-list.component';
import { EntryTypeCreateComponent } from './pages/entry-type-create/entry-type-create.component';
import { EntryTypeEditComponent } from './pages/entry-type-edit/entry-type-edit.component';

export const entryTypeRoutes: Routes = [
  {
    path: '',
    component: EntryTypeListComponent,
  },
  {
    path: 'novo',
    component: EntryTypeCreateComponent,
  },
  {
    path: 'editar/:id',
    component: EntryTypeEditComponent,
  },
];
