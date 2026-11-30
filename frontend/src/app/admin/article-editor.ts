import { DatePipe } from '@angular/common';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Api, Statut, TagRef } from '../core/api';
import { fromLocalInput, toLocalInput } from '../core/datetime-local';
import { renderMarkdown } from '../core/markdown';

@Component({
  selector: 'app-article-editor',
  imports: [RouterLink, DatePipe],
  template: `
    <a routerLink="/admin">← Retour</a>
    <h1>{{ id() ? "Modifier l'article" : 'Nouvel article' }}</h1>
    <form (submit)="save($event)">
      <label for="t">Titre</label>
      <input id="t" required maxlength="200" [value]="title()" (input)="title.set($any($event.target).value)">

      <label for="sl">Adresse (slug)</label>
      <input id="sl" maxlength="100" pattern="[a-z0-9]+(-[a-z0-9]+)*" placeholder="générée depuis le titre si vide"
             [value]="slug()" (input)="slug.set($any($event.target).value)">
      <p class="hint">Lettres minuscules, chiffres et tirets. Ex : <code>mon-premier-shabbat</code>. Le lien public sera <code>/articles/{{ slug() || '…' }}</code>.</p>

      <label for="d">Description (référencement et partage)</label>
      <textarea id="d" rows="2" maxlength="300" placeholder="1 ou 2 phrases qui donnent envie de lire. Si vide : le premier paragraphe est utilisé."
                [value]="description()" (input)="description.set($any($event.target).value)"></textarea>
      <p class="hint" [class.warn]="description().length > 160">{{ description().length }} caractères. Google en affiche environ 160 ; au-delà, la fin est coupée.</p>

      <label for="s">Statut</label>
      <select id="s" [value]="statut()" (change)="onStatutChange($any($event.target).value)">
        <option value="DRAFT">Brouillon</option>
        <option value="PUBLISHED">Publié</option>
        <option value="ARCHIVED">Archivé</option>
      </select>

      @if (statut() === 'PUBLISHED') {
        <label for="pub">Date de parution</label>
        <input id="pub" type="datetime-local" [value]="publishedAt()" [disabled]="publishedLocked() && !overrideLock()"
               (input)="publishedAt.set($any($event.target).value)">
        @if (publishedLocked() && !overrideLock()) {
          <p class="hint">Déjà parue le {{ publishedAtLoaded() | date: 'd MMM y, HH:mm' : undefined : 'fr' }} : cette date ne peut plus changer.
            <button type="button" class="link" (click)="unlock()">Corriger quand même</button></p>
        } @else if (overrideLock()) {
          <p class="hint warn">Correction activée : la nouvelle date sera enregistrée telle quelle, sans vérification.</p>
        } @else {
          <p class="hint">Cette date devient définitive une fois passée. Gardez la date du jour pour publier tout de suite, ou avancez-la pour programmer la parution.</p>
        }
      }

      <label for="serie">Série (parcours thématique)</label>
      <input id="serie" maxlength="100" placeholder="ex : De A à Z en 4 étapes"
             [value]="serie()" (input)="serie.set($any($event.target).value)">
      <p class="hint">Regroupe plusieurs articles à lire dans un ordre précis. Laissez vide si l'article n'appartient à aucun parcours.</p>

      @if (serie().trim()) {
        <label for="ordreSerie">Position dans la série</label>
        <input id="ordreSerie" type="number" min="1" [value]="ordreSerie() ?? ''"
               (input)="setOrdreSerie($any($event.target).value)">
      }

      <label class="check commentaires"><input type="checkbox" [checked]="commentsOpen()" (change)="commentsOpen.set($any($event.target).checked)">
        Autoriser les commentaires sur cet article</label>

      <div role="group" aria-labelledby="tags-l">
        <span class="lbl" id="tags-l">Tags</span>
        @for (t of tags(); track t.id) {
          <label class="check"><input type="checkbox" [checked]="tagIds().includes(t.id)" (change)="toggle(t.id)"> {{ t.name }}</label>
        }
      </div>

      <div class="split">
        <div>
          <label for="c">Contenu (Markdown : ## titre, **gras**, *italique*, - liste, > citation)</label>
          <textarea id="c" rows="18" required [value]="content()" (input)="content.set($any($event.target).value)"></textarea>
        </div>
        <div>
          <span class="lbl" id="prev-l">Aperçu</span>
          <div class="card preview" role="region" aria-labelledby="prev-l" [innerHTML]="preview()"></div>
        </div>
      </div>

      @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
      <p><button class="btn" type="submit" [disabled]="busy()">Enregistrer</button></p>
    </form>
  `,
  styles: `
    .check { display: inline-flex; align-items: center; gap: .3rem; margin-inline-end: 1rem; font-weight: 400; }
    .check input { width: auto; }
    .commentaires { margin-top: 18px; text-transform: none; letter-spacing: 0; font: 500 .95rem 'Work Sans', sans-serif; color: var(--ink); }
    .split { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; }
    @media (max-width: 800px) { .split { grid-template-columns: 1fr; } }
    .preview { min-height: 12rem; }
    .hint { margin: 6px 0 0; font-size: .85rem; color: var(--ink-muted); }
    .hint.warn { color: var(--danger); }
    .link { border: 0; background: none; padding: 0; margin-inline-start: 6px; color: var(--blue-strong); text-decoration: underline; cursor: pointer; font-size: inherit; font-family: inherit; }
  `,
})
export class ArticleEditor {
  readonly id = input<string>();
  private readonly api = inject(Api);
  private readonly router = inject(Router);

  protected readonly title = signal('');
  protected readonly slug = signal('');
  protected readonly description = signal('');
  protected readonly commentsOpen = signal(true);
  protected readonly content = signal('');
  protected readonly statut = signal<Statut>('DRAFT');
  protected readonly publishedAt = signal('');
  protected readonly publishedAtLoaded = signal<string | null>(null);
  protected readonly publishedLocked = computed(() => {
    const p = this.publishedAtLoaded();
    return !!p && new Date(p).getTime() <= Date.now();
  });
  protected readonly overrideLock = signal(false);
  protected readonly serie = signal('');
  protected readonly ordreSerie = signal<number | null>(null);
  protected readonly tagIds = signal<number[]>([]);
  protected readonly tags = signal<TagRef[]>([]);
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly preview = computed(() => renderMarkdown(this.content()));

  constructor() {
    this.api.publicTags().subscribe((t) => this.tags.set(t));
    effect(() => {
      const id = this.id();
      if (!id) return;
      this.api.adminArticle(Number(id)).subscribe((a) => {
        this.title.set(a.title);
        this.slug.set(a.slug ?? '');
        this.description.set(a.description ?? '');
        this.commentsOpen.set(a.commentsOpen);
        this.content.set(a.content ?? '');
        this.statut.set(a.statut);
        this.publishedAt.set(toLocalInput(a.publishedAt));
        this.publishedAtLoaded.set(a.publishedAt);
        this.serie.set(a.serie ?? '');
        this.ordreSerie.set(a.ordreSerie);
        this.tagIds.set(a.tags.map((t) => t.id));
      });
    });
  }

  protected toggle(id: number) {
    this.tagIds.update((ids) => (ids.includes(id) ? ids.filter((i) => i !== id) : [...ids, id]));
  }

  /** En passant en publié, affiche tout de suite une date concrète (maintenant) plutôt qu'un champ vide ambigu. */
  protected onStatutChange(value: Statut) {
    this.statut.set(value);
    if (value === 'PUBLISHED' && !this.publishedAt()) {
      this.publishedAt.set(toLocalInput(new Date().toISOString()));
    }
  }

  /** Échappatoire volontaire pour corriger une date déjà figée (erreur de saisie, ou contenu touché par un bug passé). */
  protected unlock() {
    if (!confirm('Cette date ne devrait normalement plus changer. Confirmer la correction ?')) return;
    this.overrideLock.set(true);
  }

  protected setOrdreSerie(value: string) {
    this.ordreSerie.set(value ? Number(value) : null);
  }

  protected save(e: Event) {
    e.preventDefault();
    this.busy.set(true);
    this.error.set('');
    const input = { title: this.title(), slug: this.slug().trim(), description: this.description().trim(), content: this.content(), statut: this.statut(), publishedAt: fromLocalInput(this.publishedAt()), confirmRedate: this.overrideLock(), serie: this.serie().trim(), ordreSerie: this.serie().trim() ? this.ordreSerie() : null, tagIds: this.tagIds(), commentsOpen: this.commentsOpen() };
    const id = this.id();
    const request = id ? this.api.updateArticle(Number(id), input) : this.api.createArticle(input);
    request.subscribe({
      next: () => this.router.navigateByUrl('/admin'),
      error: () => { this.busy.set(false); this.error.set("L'enregistrement a échoué."); },
    });
  }
}
