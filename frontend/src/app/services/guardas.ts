import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Rol } from '../models/sesion';
import { SesionService } from './sesion.service';

/** Exige sesion iniciada; si no la hay, lleva al login. */
export const autenticado: CanActivateFn = () => {
  const sesion = inject(SesionService);
  return sesion.actual() ? true : inject(Router).createUrlTree(['/login']);
};

/** Exige sesion con alguno de los roles indicados; si el rol no corresponde, lleva a su pantalla inicial. */
export function conRol(...roles: Rol[]): CanActivateFn {
  return () => {
    const sesion = inject(SesionService);
    const router = inject(Router);
    if (!sesion.actual()) {
      return router.createUrlTree(['/login']);
    }
    return sesion.tiene(...roles) ? true : router.createUrlTree([sesion.inicioPorRol()]);
  };
}
