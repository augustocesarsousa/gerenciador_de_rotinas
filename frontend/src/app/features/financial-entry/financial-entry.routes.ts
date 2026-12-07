import { Routes } from '@angular/router';
import { FinancialEntryListComponent } from './pages/financial-entry-list/financial-entry-list.component';
import { FinancialEntryFormComponent } from './pages/financial-entry-form/financial-entry-form.component';

export const financialEntryRoutes: Routes = [
  {
    path: '',
    component: FinancialEntryListComponent,
  },
  {
    path: 'novo',
    component: FinancialEntryFormComponent,
  },
  {
    path: 'editar/:id',
    component: FinancialEntryFormComponent,
  },
];
