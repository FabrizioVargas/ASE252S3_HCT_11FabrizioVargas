import { Routes } from '@angular/router';
import { EnviosPageComponent } from './pages/envios-page/envios-page.component';

export const routes: Routes = [
  {
    path: '',
    component: EnviosPageComponent
  },
  {
    path: 'envios',
    redirectTo: ''
  },
  {
    path: '**',
    redirectTo: ''
  }
];
