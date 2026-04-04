import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { catchError, from, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const dialog = inject(MatDialog);
  const token = auth.getToken();
  const authReq = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(authReq).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401 && dialog.openDialogs.length === 0) {
        return from(import('../features/api-key-dialog/api-key-dialog.component')).pipe(
          switchMap(m => dialog.open(m.ApiKeyDialogComponent, { disableClose: true, width: '360px' }).afterClosed()),
          switchMap(() => {
            const newToken = auth.getToken();
            const retryReq = newToken
              ? req.clone({ setHeaders: { Authorization: `Bearer ${newToken}` } })
              : req;
            return next(retryReq);
          })
        );
      }
      return throwError(() => err);
    })
  );
};
