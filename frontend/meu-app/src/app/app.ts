import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Usuario, UsuarioService } from './usuario';

type Mensagem = { tipo: 'ok' | 'erro'; texto: string };

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App implements OnInit {
  private readonly service = inject(UsuarioService);
  private readonly fb = inject(FormBuilder);

  protected readonly meses = [
    'Janeiro', 'Fevereiro', 'Março', 'Abril', 'Maio', 'Junho',
    'Julho', 'Agosto', 'Setembro', 'Outubro', 'Novembro', 'Dezembro',
  ];

  protected readonly usuarios = signal<Usuario[]>([]);
  protected readonly carregando = signal(false);
  protected readonly editandoId = signal<number | null>(null);
  protected readonly mensagem = signal<Mensagem | null>(null);
  protected readonly filtroAtivo = signal(false);

  protected readonly form = this.fb.group({
    nome: ['', [Validators.required]],
    diaAniversario: this.fb.control<number | null>(null, [Validators.required, Validators.min(1), Validators.max(31)]),
    mesAniversario: this.fb.control<number | null>(null, [Validators.required, Validators.min(1), Validators.max(12)]),
  });

  protected readonly filtro = this.fb.group({
    dia: this.fb.control<number | null>(null, [Validators.min(1), Validators.max(31)]),
    mes: this.fb.control<number | null>(null, [Validators.min(1), Validators.max(12)]),
  });

  ngOnInit(): void {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.filtroAtivo.set(false);
    this.service.listarTodos().subscribe({
      next: (lista) => {
        this.usuarios.set(lista);
        this.carregando.set(false);
      },
      error: (e) => this.falha(e, 'Não foi possível carregar os usuários.'),
    });
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const dados = this.form.getRawValue() as { nome: string; diaAniversario: number; mesAniversario: number };
    const id = this.editandoId();
    const chamada = id === null ? this.service.cadastrar(dados) : this.service.atualizar(id, dados);

    chamada.subscribe({
      next: () => {
        this.ok(id === null ? 'Usuário cadastrado!' : 'Usuário atualizado!');
        this.cancelarEdicao();
        this.carregar();
      },
      error: (e) => this.falha(e, 'Não foi possível salvar o usuário.'),
    });
  }

  protected editar(u: Usuario): void {
    this.editandoId.set(u.id);
    this.form.setValue({ nome: u.nome, diaAniversario: u.diaAniversario, mesAniversario: u.mesAniversario });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  protected cancelarEdicao(): void {
    this.editandoId.set(null);
    this.form.reset();
  }

  protected excluir(u: Usuario): void {
    if (!confirm(`Excluir ${u.nome}?`)) return;
    this.service.deletar(u.id).subscribe({
      next: () => {
        this.ok('Usuário excluído.');
        this.carregar();
      },
      error: (e) => this.falha(e, 'Não foi possível excluir o usuário.'),
    });
  }

  protected filtrar(): void {
    if (this.filtro.invalid) return;
    const { dia, mes } = this.filtro.getRawValue();
    this.carregando.set(true);
    this.service.listarAniversariantes(dia, mes).subscribe({
      next: (lista) => {
        this.usuarios.set(lista);
        this.filtroAtivo.set(true);
        this.carregando.set(false);
      },
      error: (e) => this.falha(e, 'Não foi possível buscar os aniversariantes.'),
    });
  }

  protected aniversariantesDeHoje(): void {
    this.filtro.reset();
    this.filtrar();
  }

  protected limparFiltro(): void {
    this.filtro.reset();
    this.carregar();
  }

  protected notificar(): void {
    this.service.notificarAniversariantes().subscribe({
      next: () => this.ok('Notificação dos aniversariantes de hoje enviada.'),
      error: (e) => this.falha(e, 'Não foi possível enviar as notificações.'),
    });
  }

  protected nomeMes(m: number): string {
    return this.meses[m - 1] ?? String(m);
  }

  protected data(u: Usuario): string {
    return `${String(u.diaAniversario).padStart(2, '0')}/${String(u.mesAniversario).padStart(2, '0')}`;
  }

  private ok(texto: string): void {
    this.mensagem.set({ tipo: 'ok', texto });
    setTimeout(() => this.mensagem.set(null), 4000);
  }

  private falha(e: unknown, padrao: string): void {
    this.carregando.set(false);
    let texto = padrao;
    if (e instanceof HttpErrorResponse) {
      if (e.status === 0) texto = 'Backend inacessível. Verifique se o Spring Boot está rodando na porta 8080.';
      else if (e.error?.message) texto = e.error.message;
      else if (e.status === 400) texto = 'Dados inválidos. Confira os campos.';
    }
    this.mensagem.set({ tipo: 'erro', texto });
  }
}
