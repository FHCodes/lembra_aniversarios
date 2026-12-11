import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface Usuario {
  id: number;
  nome: string;
  diaAniversario: number;
  mesAniversario: number;
}

export interface UsuarioRequest {
  nome: string;
  diaAniversario: number;
  mesAniversario: number;
}

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly http = inject(HttpClient);
  // Em dev, o proxy.conf.json encaminha /usuarios para http://localhost:8080
  private readonly baseUrl = '/usuarios';

  listarTodos(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.baseUrl);
  }

  cadastrar(request: UsuarioRequest): Observable<Usuario> {
    return this.http.post<Usuario>(this.baseUrl, request);
  }

  atualizar(id: number, request: UsuarioRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.baseUrl}/${id}`, request);
  }

  deletar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  listarAniversariantes(dia?: number | null, mes?: number | null): Observable<Usuario[]> {
    let params = new HttpParams();
    if (dia) params = params.set('dia', dia);
    if (mes) params = params.set('mes', mes);
    return this.http.get<Usuario[]>(`${this.baseUrl}/aniversariantes`, { params });
  }

  notificarAniversariantes(): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/aniversariantes/notificar`, null);
  }
}
