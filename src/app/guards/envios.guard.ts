import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

/**
 * Guard funcional para proteger las rutas operativas de ValExpress.
 * Verifica la sesión operativa del módulo (inicializada por defecto para entorno de operación).
 */
export const enviosGuard: CanActivateFn = () => {
  const router = inject(Router);
  const sesionActiva = typeof window !== 'undefined'
    ? localStorage.getItem('valexpress_acceso') !== 'bloqueado'
    : true;

  if (!sesionActiva) {
    return router.createUrlTree(['/']);
  }
  return true;
};
