import { Component, OnInit, inject, signal } from '@angular/core';
import { ProjetoForm } from './projeto-form';
import { Projeto, ProjetoPayload, STATUS_PROJETO_LABEL, TIPO_LABEL } from './projeto.model';
import { ProjetoService } from './projeto.service';

@Component({
  selector: 'app-projetos-page',
  imports: [ProjetoForm],
  templateUrl: './projetos-page.html',
  styleUrl: './projetos-page.scss',
})
export class ProjetosPage implements OnInit {
  private readonly service = inject(ProjetoService);

  readonly tipoLabel = TIPO_LABEL;
  readonly statusLabel = STATUS_PROJETO_LABEL;

  readonly projetos = this.service.projetos;
  readonly carregando = this.service.carregando;
  readonly erro = this.service.erro;

  readonly mostrarForm = signal(false);
  readonly projetoEmEdicao = signal<Projeto | null>(null);

  ngOnInit(): void {
    this.recarregar();
  }

  recarregar(): void {
    void this.service.carregar();
  }

  abrirNovo(): void {
    this.projetoEmEdicao.set(null);
    this.mostrarForm.set(true);
  }

  abrirEdicao(projeto: Projeto): void {
    this.projetoEmEdicao.set(projeto);
    this.mostrarForm.set(true);
  }

  fecharForm(): void {
    this.mostrarForm.set(false);
    this.projetoEmEdicao.set(null);
  }

  async salvar(payload: ProjetoPayload): Promise<void> {
    const editando = this.projetoEmEdicao();
    if (editando) {
      await this.service.atualizar(editando.id, payload);
    } else {
      await this.service.criar(payload);
    }
    this.fecharForm();
    this.recarregar();
  }

  async excluir(projeto: Projeto): Promise<void> {
    const confirmou = confirm(`Excluir "${projeto.nome}"?`);
    if (!confirmou) {
      return;
    }
    await this.service.excluir(projeto.id);
    this.recarregar();
  }
}
