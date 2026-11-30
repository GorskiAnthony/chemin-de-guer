import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Api, Etape, EtapeInput, StatutEtape } from '../core/api';

@Component({
  selector: 'app-parcours-admin',
  imports: [RouterLink],
  template: `
    <a routerLink="/admin">← Retour</a>
    <h1>Parcours de conversion</h1>
    <p class="hint">La frise affichée sur l'accueil. Une seule étape devrait être « En cours » à la fois : c'est elle qui apparaît dans la bulle « Je suis ici ».</p>

    @for (e of etapes(); track e.id) {
      <div class="card row-etape reveal">
        <label [attr.for]="'t' + e.id">Titre</label>
        <input [id]="'t' + e.id" maxlength="150" [value]="e.titre" (input)="setTitre(e.id, $any($event.target).value)">

        <label [attr.for]="'d' + e.id">Description (affichée dans la bulle quand l'étape est en cours)</label>
        <textarea [id]="'d' + e.id" rows="2" maxlength="2000" [value]="e.description ?? ''" (input)="setDescription(e.id, $any($event.target).value)"></textarea>

        <div class="split">
          <div>
            <label [attr.for]="'s' + e.id">Statut</label>
            <select [id]="'s' + e.id" [value]="e.statut" (change)="setStatut(e.id, $any($event.target).value)">
              <option value="TERMINEE">Terminée</option>
              <option value="EN_COURS">En cours</option>
              <option value="A_VENIR">À venir</option>
            </select>
          </div>
          <div>
            <label [attr.for]="'p' + e.id">Ordre</label>
            <input [id]="'p' + e.id" type="number" [value]="e.position" (input)="setPosition(e.id, $any($event.target).value)">
          </div>
        </div>

        <div class="actions">
          <button class="btn small" (click)="save(e.id)" [disabled]="busy()">Enregistrer</button>
          <button class="btn small danger" (click)="remove(e)" [disabled]="busy()">Supprimer</button>
        </div>
      </div>
    } @empty { <p class="muted">Aucune étape pour le moment.</p> }

    <div class="card row-etape new">
      <h2>Ajouter une étape</h2>
      <label for="nt">Titre</label>
      <input id="nt" maxlength="150" [value]="newTitre()" (input)="newTitre.set($any($event.target).value)">

      <label for="nd">Description</label>
      <textarea id="nd" rows="2" maxlength="2000" [value]="newDescription()" (input)="newDescription.set($any($event.target).value)"></textarea>

      <label for="ns">Statut</label>
      <select id="ns" [value]="newStatut()" (change)="newStatut.set($any($event.target).value)">
        <option value="TERMINEE">Terminée</option>
        <option value="EN_COURS">En cours</option>
        <option value="A_VENIR">À venir</option>
      </select>

      <div class="actions">
        <button class="btn small gold" (click)="add()" [disabled]="busy() || !newTitre().trim()">Ajouter l'étape</button>
      </div>
    </div>

    @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
  `,
  styles: `
    .hint { margin: 6px 0 20px; font-size: .85rem; color: var(--ink-muted); }
    .row-etape { margin-bottom: 16px; }
    .row-etape.new { border-left: 3px solid var(--gold); }
    .row-etape h2 { margin: 0 0 4px; font-size: 1.1rem; }
    .split { display: grid; grid-template-columns: 1fr 120px; gap: 1rem; }
    .actions { margin-top: 14px; display: flex; gap: .5rem; }
  `,
})
export class ParcoursAdmin {
  private readonly api = inject(Api);
  protected readonly etapes = signal<Etape[]>([]);
  protected readonly busy = signal(false);
  protected readonly error = signal('');

  protected readonly newTitre = signal('');
  protected readonly newDescription = signal('');
  protected readonly newStatut = signal<StatutEtape>('A_VENIR');

  constructor() {
    this.load();
  }

  private load() {
    this.api.adminEtapes().subscribe({
      next: (e) => this.etapes.set(e),
      error: () => this.error.set('Le chargement a échoué.'),
    });
  }

  private patch(id: number, changes: Partial<Etape>) {
    this.etapes.update((list) => list.map((e) => (e.id === id ? { ...e, ...changes } : e)));
  }

  protected setTitre(id: number, v: string) { this.patch(id, { titre: v }); }
  protected setDescription(id: number, v: string) { this.patch(id, { description: v }); }
  protected setStatut(id: number, v: string) { this.patch(id, { statut: v as StatutEtape }); }
  protected setPosition(id: number, v: string) { this.patch(id, { position: v ? Number(v) : 0 }); }

  protected save(id: number) {
    const e = this.etapes().find((x) => x.id === id);
    if (!e) return;
    this.busy.set(true);
    this.error.set('');
    const input: EtapeInput = { titre: e.titre.trim(), description: e.description ?? '', statut: e.statut, position: e.position };
    this.api.updateEtape(id, input).subscribe({
      next: () => this.busy.set(false),
      error: () => { this.busy.set(false); this.error.set("L'enregistrement a échoué."); },
    });
  }

  protected remove(e: Etape) {
    if (!confirm(`Supprimer l'étape « ${e.titre} » ?`)) return;
    this.busy.set(true);
    this.api.deleteEtape(e.id).subscribe({
      next: () => { this.busy.set(false); this.etapes.update((list) => list.filter((x) => x.id !== e.id)); },
      error: () => { this.busy.set(false); this.error.set('La suppression a échoué.'); },
    });
  }

  protected add() {
    const titre = this.newTitre().trim();
    if (!titre) return;
    this.busy.set(true);
    this.error.set('');
    const input: EtapeInput = { titre, description: this.newDescription().trim(), statut: this.newStatut(), position: null };
    this.api.createEtape(input).subscribe({
      next: (e) => {
        this.busy.set(false);
        this.etapes.update((list) => [...list, e]);
        this.newTitre.set('');
        this.newDescription.set('');
        this.newStatut.set('A_VENIR');
      },
      error: () => { this.busy.set(false); this.error.set("L'ajout a échoué."); },
    });
  }
}
