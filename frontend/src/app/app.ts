import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { Seo } from './core/seo';
import { Api, ShabbatStatus } from './core/api';
import { ShabbatClosed } from './pages/shabbat-closed';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ShabbatClosed],
  template: `
    <a class="skip" href="/" (click)="skipToContent($event)">Aller au contenu</a>
    <div class="stripe"></div>
    <div class="wrap">
      <header class="navbar">
        <a routerLink="/" class="brand" (click)="closeMenu()">Chemin de Guer <span class="he">גר</span></a>
        <button type="button" class="burger" [class.open]="menuOpen()" aria-controls="primary-nav"
          [attr.aria-expanded]="menuOpen()" [attr.aria-label]="menuOpen() ? 'Fermer le menu' : 'Ouvrir le menu'"
          (click)="toggleMenu()">
          <span></span><span></span><span></span>
        </button>
        <nav id="primary-nav" aria-label="Navigation principale" [class.open]="menuOpen()" (keydown.escape)="closeMenu()">
          <a routerLink="/" (click)="closeMenu()" routerLinkActive="current" ariaCurrentWhenActive="page" [routerLinkActiveOptions]="{ exact: true }">Accueil</a>
          <a routerLink="/articles" (click)="closeMenu()" routerLinkActive="current" ariaCurrentWhenActive="page">Articles</a>
          <a routerLink="/paracha" (click)="closeMenu()" routerLinkActive="current" ariaCurrentWhenActive="page">Paracha</a>
          <a routerLink="/fetes" (click)="closeMenu()" routerLinkActive="current" ariaCurrentWhenActive="page">Fêtes</a>
          <a routerLink="/glossaire" (click)="closeMenu()" routerLinkActive="current" ariaCurrentWhenActive="page">Glossaire</a>
        </nav>
      </header>

      <p class="sr-only" role="status" aria-live="polite">{{ announce() }}</p>
      <main id="main" tabindex="-1">
        @if (closed() && !isAdmin()) {
          <app-shabbat-closed [status]="shabbat()!" />
        } @else {
          <router-outlet />
        }
      </main>

      <footer>
        <div class="about">
          <p>Chemin de Guer est un journal tenu et écrit par
            <a href="https://www.agorski.dev" target="_blank" rel="noopener noreferrer">Anthony Gorski<span class="sr-only"> (nouvel onglet)</span></a>, son auteur.</p>
          <p class="privacy">Mesure d'audience anonyme, sans cookie ni adresse IP conservée. Désactivable avec « Do Not Track ».</p>
          <p class="links">
            <a href="https://www.agorski.dev" target="_blank" rel="noopener noreferrer">agorski.dev<span class="sr-only"> (nouvel onglet)</span></a>
            <span aria-hidden="true">·</span>
            <a href="https://luah-france.netlify.app/" target="_blank" rel="noopener noreferrer">Luah, calendrier hébraïque<span class="sr-only"> (nouvel onglet)</span></a>
            <span aria-hidden="true">·</span>
            <a href="/rss.xml">Flux RSS</a>
          </p>
        </div>
        @if (shabbat()?.parasha; as p) { <span class="mono">Paracha : {{ p }} {{ shabbat()?.parashaHebrew }}</span> }
      </footer>
    </div>
  `,
  styles: `
    :host { display: block; }
    .stripe { height: 5px; background: linear-gradient(90deg, var(--blue-strong), var(--blue) 55%, var(--gold)); }
    .navbar { position: relative; display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 14px;
      margin-top: 22px; padding: 14px 22px; background: var(--surface); border: 1px solid var(--border);
      border-radius: 10px; box-shadow: var(--shadow); }
    .brand { font: 600 1.2rem var(--serif); color: var(--blue-strong); text-decoration: none; }
    .he { color: var(--gold-ink); margin-inline-start: .35rem; }
    nav { display: flex; gap: 22px; font-size: .92rem; }
    nav a { color: var(--ink-muted); text-decoration: none; padding-block: 2px; border-bottom: 2px solid transparent;
      transition: color 160ms ease, border-color 160ms ease; }
    nav a.current { color: var(--blue); font-weight: 600; border-bottom-color: var(--gold); }
    @media (hover: hover) and (pointer: fine) { nav a:hover { color: var(--blue); } }
    .burger { display: none; position: relative; width: 34px; height: 34px; padding: 0; background: none;
      border: none; cursor: pointer; }
    .burger span { position: absolute; left: 5px; right: 5px; height: 2px; border-radius: 2px; background: var(--ink);
      transition: transform 200ms ease, opacity 150ms ease; }
    .burger span:nth-child(1) { top: 10px; }
    .burger span:nth-child(2) { top: 16px; }
    .burger span:nth-child(3) { top: 22px; }
    .burger.open span:nth-child(1) { top: 16px; transform: rotate(45deg); }
    .burger.open span:nth-child(2) { opacity: 0; }
    .burger.open span:nth-child(3) { top: 16px; transform: rotate(-45deg); }
    @media (max-width: 760px) {
      .burger { display: block; }
      nav { position: absolute; top: calc(100% + 8px); left: 22px; right: 22px; flex-direction: column; gap: 2px;
        background: var(--surface); border: 1px solid var(--border); border-radius: 10px; box-shadow: var(--shadow);
        padding: 10px; transform-origin: top center; transform: translateY(-6px); opacity: 0; visibility: hidden;
        pointer-events: none; transition: transform 180ms ease, opacity 180ms ease, visibility 180ms; }
      nav.open { transform: none; opacity: 1; visibility: visible; pointer-events: auto; }
      nav a { padding: 10px 12px; border-radius: 6px; border-bottom: none; }
      nav a.current { background: var(--surface-raised); }
    }
    main { min-height: 62vh; padding-block: 8px 40px; }
    /* « main » n'est qu'une cible du lien d'évitement : pas de cadre de focus autour de tout le contenu */
    main:focus, main:focus-visible { outline: none; }
    footer { display: flex; justify-content: space-between; align-items: flex-end; flex-wrap: wrap; gap: 14px; padding-block: 24px 48px;
      border-top: 1px solid var(--border); color: var(--ink-muted); font-size: .9rem; }
    footer p { margin: 0 0 4px; }
    footer a { color: var(--blue); font-weight: 500; }
    .privacy { font-size: .82rem; }
    .links { display: flex; gap: 10px; flex-wrap: wrap; }
  `,
})
export class App {
  private readonly api = inject(Api);
  private readonly router = inject(Router);
  private readonly seo = inject(Seo);
  protected readonly shabbat = signal<ShabbatStatus | null>(null);
  protected readonly closed = signal(false);
  protected readonly isAdmin = signal(false);
  protected readonly menuOpen = signal(false);
  /** Annonce vocale du changement de page (une application monopage ne recharge rien : sans cela, un lecteur d'écran ne perçoit pas la navigation). */
  protected readonly announce = signal('');
  private firstNavigation = true;
  private firstHit = true;

  constructor() {
    this.refresh();
    this.router.events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe((e) => {
      this.menuOpen.set(false);
      const admin = e.urlAfterRedirects.startsWith('/admin');
      this.isAdmin.set(admin);
      if (!admin) this.trackView(e.urlAfterRedirects);
      if (this.firstNavigation) {
        this.firstNavigation = false;
      } else {
        // Le focus revient en haut du contenu, et le titre de la page est annoncé
        setTimeout(() => {
          document.getElementById('main')?.focus({ preventScroll: true });
          this.announce.set(document.title);
        }, 150);
      }
      // Doublon de l'en-tête X-Robots-Tag : l'administration ne doit jamais être indexée
      if (admin) this.seo.noindex();
      this.refresh();
    });
  }

  protected skipToContent(event: Event) {
    event.preventDefault();
    document.getElementById('main')?.focus();
  }

  protected toggleMenu() {
    this.menuOpen.update((v) => !v);
  }

  protected closeMenu() {
    this.menuOpen.set(false);
  }

  /** Mesure d'audience anonyme, sans cookie. Le navigateur qui demande de ne pas être suivi (Do Not Track) n'est pas compté. */
  private trackView(url: string) {
    if (navigator.doNotTrack === '1') return;
    // Le site d'origine n'est transmis que pour la première page (l'arrivée sur le site)
    const referrer = this.firstHit ? document.referrer : '';
    this.firstHit = false;
    this.api.hit(url.split(/[?#]/)[0], referrer).subscribe({ error: () => {} });
  }

  private refresh() {
    this.api.shabbat().subscribe({
      next: (s) => { this.shabbat.set(s); this.closed.set(s.closed); },
      error: () => this.closed.set(false),
    });
  }
}
