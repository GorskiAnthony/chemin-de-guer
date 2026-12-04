import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Api, Terme } from '../core/api';
import { renderMarkdown } from '../core/markdown';
import { Seo } from '../core/seo';

@Component({
  selector: 'app-glossaire',
  template: `
    <section class="hero">
      <p class="caption">Pour les lecteurs non initiés</p>
      <h1>Glossaire</h1>
      <p class="sub">Les termes hébreux et techniques du judaïsme que j'utilise dans mes articles, expliqués simplement.</p>
    </section>

    <dl class="list">
      @for (t of items(); track t.id) {
        <div class="entry reveal" [id]="t.slug" [class.highlighted]="t.slug === highlighted()">
          <dt>
            <span class="terme">{{ t.terme }}</span>
            @if (t.termeHebreu) { <span class="he" lang="he" dir="rtl">{{ t.termeHebreu }}</span> }
          </dt>
          <dd [innerHTML]="html(t.definition)"></dd>
        </div>
      }
    </dl>
    @if (!loading() && !items().length) { <p class="muted empty">Aucun terme pour le moment.</p> }
  `,
  styles: `
    .hero { text-align: center; padding: 44px 0 28px; }
    h1 { font-size: clamp(2.2rem, 6vw, 3.4rem); margin: 8px 0 0; }
    .sub { max-width: 52ch; margin: 14px auto 0; color: var(--ink-muted); font-size: 1.05rem; }
    .list { margin: 0; }
    .entry { padding: 18px 0; border-bottom: 1px solid var(--border); scroll-margin-top: 90px; }
    .entry.highlighted { background: var(--blue-soft); border-radius: 8px; padding-inline: 14px; margin-inline: -14px; }
    dt { display: flex; align-items: baseline; gap: 10px; flex-wrap: wrap; margin: 0 0 6px; }
    .terme { font: 600 1.2rem var(--serif); color: var(--blue-strong); }
    .he { color: var(--gold-ink); font-family: var(--serif); }
    dd { margin: 0; color: var(--ink); }
    .empty { text-align: center; padding: 40px 0; }
  `,
})
export class Glossaire {
  private readonly api = inject(Api);
  protected readonly items = signal<Terme[]>([]);
  protected readonly loading = signal(true);
  protected readonly highlighted = signal<string | null>(null);

  constructor() {
    inject(ActivatedRoute).fragment.subscribe((f) => this.highlighted.set(f));
    inject(Seo).set({
      title: 'Glossaire · Chemin de Guer',
      description: 'Lexique des termes hébreux et techniques du judaïsme utilisés dans le journal.',
      path: '/glossaire',
    });
    this.api.publicGlossaire().subscribe({
      next: (t) => { this.items.set(t); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  protected html(definition: string) {
    return renderMarkdown(definition);
  }
}
