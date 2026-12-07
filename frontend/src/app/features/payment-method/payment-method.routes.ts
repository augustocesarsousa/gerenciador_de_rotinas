import { Routes } from '@angular/router';
import { PaymentMethodListComponent } from './pages/payment-method-list/payment-method-list.component';
import { PaymentMethodCreateComponent } from './pages/payment-method-create/payment-method-create.component';
import { PaymentMethodEditComponent } from './pages/payment-method-edit/payment-method-edit.component';

export const paymentMethodRoutes: Routes = [
  {
    path: '',
    component: PaymentMethodListComponent,
  },
  {
    path: 'novo',
    component: PaymentMethodCreateComponent,
  },
  {
    path: 'editar/:id',
    component: PaymentMethodEditComponent,
  },
];
