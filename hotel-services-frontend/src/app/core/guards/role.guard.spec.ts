import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot } from '@angular/router';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { AuthService } from '../services/auth.service';
import { roleGuard } from './role.guard';

describe('roleGuard', () => {
  const session = { isLoggedIn: vi.fn(), getRole: vi.fn() };
  const routeur = { navigate: vi.fn() };

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: session },
        { provide: Router, useValue: routeur },
      ],
    });
  });

  function verifierAcces(roles: string | string[]) {
    return TestBed.runInInjectionContext(() =>
      roleGuard(roles)({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));
  }

  it('redirige un visiteur vers la connexion', () => {
    session.isLoggedIn.mockReturnValue(false);

    expect(verifierAcces('ADMIN')).toBe(false);
    expect(routeur.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('redirige un client qui ouvre une page réservée au personnel', () => {
    session.isLoggedIn.mockReturnValue(true);
    session.getRole.mockReturnValue('CLIENT');

    expect(verifierAcces('PERSONNEL')).toBe(false);
    expect(routeur.navigate).toHaveBeenCalledWith(['/client']);
  });

  it.each(['EMPLOYE', 'STAFF', 'ADMIN'])('autorise le rôle %s dans l’espace employé', (role) => {
    session.isLoggedIn.mockReturnValue(true);
    session.getRole.mockReturnValue(role);

    expect(verifierAcces(['EMPLOYE', 'STAFF'])).toBe(true);
    expect(routeur.navigate).not.toHaveBeenCalled();
  });
});
