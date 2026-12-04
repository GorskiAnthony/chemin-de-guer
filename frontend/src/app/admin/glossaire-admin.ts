import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Api, Terme, TermeInput } from '../core/api';

@Component({
  selector: 'app-glossaire-admin',
  imports: [RouterLink],
  template: `
    <a routerLink="/admin">← Retour</a>
    <h1>Glossaire</h1>
    <p class="hint">Les termes hébreux et techniques expliqués pour les lecteurs non initiés, affichés sur /glossaire et liés automatiquement depuis les articles.</p>

    @for (t of items(); track t.id) {
      <div class="card row-terme reveal">
        <div class="split">
          <div>
            <label [attr.for]="'t' + t.id">Terme</label>
            <input [id]="'t' + t.id" maxlength="80" [value]="t.terme" (input)="setTerme(t.id, $any($event.target).value)">
          </div>
          <div>
            <label [attr.for]="'h' + t.id">Terme en hébreu</label>
            <input [id]="'h' + t.id" dir="rtl" lang="he" maxlength="80" [value]="t.termeHebreu ?? ''" (input)="setTermeHebreu(t.id, $any($event.target).value)">
          </div>
        </div>

        <label [attr.for]="'d' + t.id">Définition (Markdown)</label>
        <textarea [id]="'d' + t.id" rows="3" maxlength="20000" [value]="t.definition" (input)="setDefinition(t.id, $any($event.target).value)"></textarea>

        <div class="actions">
          <button class="btn small" (click)="save(t.id)" [disabled]="busy()">Enregistrer</button>
          <button class="btn small danger" (click)="remove(t)" [disabled]="busy()">Supprimer</button>
        </div>
      </div>
    } @empty { <p class="muted">Aucun terme pour le moment.</p> }

    <div class="card row-terme new">
      <h2>Ajouter un terme</h2>
      <div class="split">
        <div>
          <label for="nt">Terme</label>
          <input id="nt" maxlength="80" [value]="newTerme()" (input)="newTerme.set($any($event.target).value)">
        </div>
        <div>
          <label for="nh">Terme en hébreu</label>
          <input id="nh" dir="rtl" lang="he" maxlength="80" [value]="newTermeHebreu()" (input)="newTermeHebreu.set($any($event.target).value)">
        </div>
      </div>
      <label for="nd">Définition (Markdown)</label>
      <textarea id="nd" rows="3" maxlength="20000" [value]="newDefinition()" (input)="newDefinition.set($any($event.target).value)"></textarea>

      <div class="actions">
        <button class="btn small gold" (click)="add()" [disabled]="busy() || !newTerme().trim() || !newDefinition().trim()">Ajouter le terme</button>
      </div>
    </div>

    @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
  `,
  styles: `
    .hint { margin: 6px 0 20px; font-size: .85rem; color: var(--ink-muted); }
    .row-terme { margin-bottom: 16px; }
    .row-terme.new { border-left: 3px solid var(--gold); }
    .row-terme h2 { margin: 0 0 4px; font-size: 1.1rem; }
    .split { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; }
    @media (max-width: 700px) { .split { grid-template-columns: 1fr; } }
    .actions { margin-top: 14px; display: flex; gap: .5rem; }
  `,
})
export class GlossaireAdmin {
  private readonly api = inject(Api);
  protected readonly items = signal<Terme[]>([]);
  protected readonly busy = signal(false);
  protected readonly error = signal('');

  protected readonly newTerme = signal('');
  protected readonly newTermeHebreu = signal('');
  protected readonly newDefinition = signal('');

  constructor() {
    this.load();
  }

  private load() {
    this.api.adminGlossaire().subscribe({
      next: (t) => this.items.set(t),
      error: () => this.error.set('Le chargement a échoué.'),
    });
  }

  private patch(id: number, changes: Partial<Terme>) {
    this.items.update((list) => list.map((t) => (t.id === id ? { ...t, ...changes } : t)));
  }

  protected setTerme(id: number, v: string) { this.patch(id, { terme: v }); }
  protected setTermeHebreu(id: number, v: string) { this.patch(id, { termeHebreu: v }); }
  protected setDefinition(id: number, v: string) { this.patch(id, { definition: v }); }

  protected save(id: number) {
    const t = this.items().find((x) => x.id === id);
    if (!t) return;
    this.busy.set(true);
    this.error.set('');
    const input: TermeInput = { terme: t.terme.trim(), termeHebreu: t.termeHebreu ?? '', definition: t.definition };
    this.api.updateTerme(id, input).subscribe({
      next: () => this.busy.set(false),
      error: (err) => { this.busy.set(false); this.error.set(err.status === 409 ? 'Ce terme existe déjà.' : "L'enregistrement a échoué."); },
    });
  }

  protected remove(t: Terme) {
    if (!confirm(`Supprimer le terme « ${t.terme} » ?`)) return;
    this.busy.set(true);
    this.api.deleteTerme(t.id).subscribe({
      next: () => { this.busy.set(false); this.items.update((list) => list.filter((x) => x.id !== t.id)); },
      error: () => { this.busy.set(false); this.error.set('La suppression a échoué.'); },
    });
  }

  protected add() {
    const terme = this.newTerme().trim();
    const definition = this.newDefinition().trim();
    if (!terme || !definition) return;
    this.busy.set(true);
    this.error.set('');
    const input: TermeInput = { terme, termeHebreu: this.newTermeHebreu().trim(), definition };
    this.api.createTerme(input).subscribe({
      next: (t) => {
        this.busy.set(false);
        this.items.update((list) => [...list, t]);
        this.newTerme.set('');
        this.newTermeHebreu.set('');
        this.newDefinition.set('');
      },
      error: (err) => { this.busy.set(false); this.error.set(err.status === 409 ? 'Ce terme existe déjà.' : "L'ajout a échoué."); },
    });
  }
}
