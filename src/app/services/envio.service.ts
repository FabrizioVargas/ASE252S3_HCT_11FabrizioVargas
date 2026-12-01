import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Envio, FiltrosEnvio, ImportacionResultado } from '../models/envio.model';

@Injectable({
  providedIn: 'root'
})
export class EnvioService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  listar(filtros: FiltrosEnvio = {}): Observable<Envio[]> {
    const params = this.construirParams(filtros);
    return this.http.get<Envio[]>(this.apiUrl, { params });
  }

  obtenerPorId(id: number): Observable<Envio> {
    return this.http.get<Envio>(`${this.apiUrl}/${id}`);
  }

  obtenerPorCodigo(codigo: string): Observable<Envio> {
    return this.http.get<Envio>(`${this.apiUrl}/seguimiento/${encodeURIComponent(codigo)}`);
  }

  registrar(envio: Envio): Observable<Envio> {
    return this.http.post<Envio>(this.apiUrl, envio);
  }

  actualizar(id: number, envio: Envio): Observable<Envio> {
    return this.http.put<Envio>(`${this.apiUrl}/${id}`, envio);
  }

  eliminarLogico(id: number): Observable<Envio> {
    return this.http.patch<Envio>(`${this.apiUrl}/${id}/eliminar`, {});
  }

  restaurarLogico(id: number): Observable<Envio> {
    return this.http.patch<Envio>(`${this.apiUrl}/${id}/restaurar`, {});
  }

  importarArchivo(file: File): Observable<ImportacionResultado> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ImportacionResultado>(`${this.apiUrl}/importar`, formData);
  }

  exportarExcel(filtros: FiltrosEnvio = {}): Observable<Blob> {
    const params = this.construirParams(filtros);
    return this.http.get(`${this.apiUrl}/exportar/excel`, {
      params,
      responseType: 'blob'
    });
  }

  exportarPdf(filtros: FiltrosEnvio = {}): Observable<Blob> {
    const params = this.construirParams(filtros);
    return this.http.get(`${this.apiUrl}/exportar/pdf`, {
      params,
      responseType: 'blob'
    });
  }

  private construirParams(filtros: FiltrosEnvio): HttpParams {
    let params = new HttpParams();
    if (filtros.q?.trim()) {
      params = params.set('q', filtros.q.trim());
    }
    if (filtros.departamento?.trim()) {
      params = params.set('departamento', filtros.departamento.trim());
    }
    if (filtros.provincia?.trim()) {
      params = params.set('provincia', filtros.provincia.trim());
    }
    if (filtros.distrito?.trim()) {
      params = params.set('distrito', filtros.distrito.trim());
    }
    if (filtros.incluirInactivos !== undefined) {
      params = params.set('incluirInactivos', String(filtros.incluirInactivos));
    }
    return params;
  }
}
