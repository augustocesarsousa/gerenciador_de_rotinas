import { Routes } from '@angular/router';
import { LayoutComponent } from './layout/layout.component';
import { ContentComponent } from './layout/content/content.component';

export const routes: Routes = [
  {
    path: '',
    component: LayoutComponent,
    children: [
      { path: '', component: ContentComponent },
      {
        path: 'users',
        loadChildren: () => import('./features/user/user.routes').then((u) => u.routes),
      },
      {
        path: 'persons',
        loadChildren: () => import('./features/person/person.routes').then((p) => p.personRoutes),
      },
      {
        path: 'financeiro/cadastros/bancos',
        loadChildren: () => import('./features/bank/bank.routes').then((b) => b.bankRoutes),
      },
      {
        path: 'banks',
        redirectTo: 'financeiro/cadastros/bancos',
        pathMatch: 'full',
      },
      {
        path: 'financeiro/cadastros/contas-bancarias',
        loadChildren: () =>
          import('./features/bank-account/bank-account.routes').then((ba) => ba.bankAccountRoutes),
      },
      {
        path: 'bank-accounts',
        redirectTo: 'financeiro/cadastros/contas-bancarias',
        pathMatch: 'full',
      },
      {
        path: 'financeiro/cadastros/formas-pagamento',
        loadChildren: () =>
          import('./features/payment-method/payment-method.routes').then((m) => m.paymentMethodRoutes),
      },
      {
        path: 'financeiro/cadastros/tipos-lancamento',
        loadChildren: () =>
          import('./features/entry-type/entry-type.routes').then((m) => m.entryTypeRoutes),
      },
      {
        path: 'financeiro/cadastros/motivos-lancamento',
        loadChildren: () =>
          import('./features/entry-reason/entry-reason.routes').then((m) => m.entryReasonRoutes),
      },
      {
        path: 'financeiro/cadastros/projetos',
        loadChildren: () =>
          import('./features/project/project.routes').then((m) => m.projectRoutes),
      },
      {
        path: 'financeiro/lancamentos',
        loadChildren: () =>
          import('./features/financial-entry/financial-entry.routes').then(
            (fe) => fe.financialEntryRoutes
          ),
      },
      {
        path: 'finance/fluxo',
        redirectTo: 'financeiro/lancamentos',
        pathMatch: 'full',
      },
      { path: 'finance/cadastros', component: ContentComponent },
    ],
  },
  {
    path: 'login',
    loadChildren: () => import('./features/login/login.routes').then((l) => l.routes),
  },
];
