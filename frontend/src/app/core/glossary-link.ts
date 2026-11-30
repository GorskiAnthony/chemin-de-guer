export interface GlossaryRef { terme: string; slug: string; }

/**
 * Relie la première occurrence de chaque terme du glossaire à sa définition (/glossaire#slug).
 * Opère sur le DOM déjà rendu (pas sur le Markdown) pour ne jamais toucher aux balises existantes :
 * ignore le texte déjà dans un lien, un `<code>` ou un `<pre>`, et ne relie chaque terme qu'une fois.
 */
export function linkGlossaryTerms(html: string, terms: GlossaryRef[]): string {
  const known = terms.filter((t) => t.terme.trim());
  if (!known.length) return html;
  const container = document.createElement('div');
  container.innerHTML = html;
  const sorted = [...known].sort((a, b) => b.terme.length - a.terme.length);
  const linked = new Set<string>();

  const walker = document.createTreeWalker(container, NodeFilter.SHOW_TEXT);
  const textNodes: Text[] = [];
  let node: Node | null;
  while ((node = walker.nextNode())) {
    const parent = (node as Text).parentElement;
    if (parent && (parent.closest('a') || parent.closest('code') || parent.closest('pre'))) continue;
    textNodes.push(node as Text);
  }

  for (const textNode of textNodes) {
    const text = textNode.textContent ?? '';
    for (const t of sorted) {
      if (linked.has(t.slug)) continue;
      const escaped = t.terme.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      const match = new RegExp(`\\b(${escaped})\\b`, 'i').exec(text);
      if (!match) continue;
      const before = text.slice(0, match.index);
      const after = text.slice(match.index + match[0].length);
      const a = document.createElement('a');
      a.className = 'glossary-term';
      a.href = `/glossaire#${t.slug}`;
      a.title = 'Voir dans le glossaire';
      a.textContent = match[0];
      const parent = textNode.parentNode!;
      parent.insertBefore(document.createTextNode(before), textNode);
      parent.insertBefore(a, textNode);
      parent.insertBefore(document.createTextNode(after), textNode);
      parent.removeChild(textNode);
      linked.add(t.slug);
      break;
    }
  }
  return container.innerHTML;
}
