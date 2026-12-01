const { test } = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const { resolve } = require('node:path');
const { runInNewContext } = require('node:vm');
const source = readFileSync(resolve(__dirname, '../../main/resources/static/verification-adresse.js'), 'utf8');

function page(adresse = '', codePostal = '', ville = '') {
    function element(value = '') {
        const attributs = new Map();
        return { value, textContent: '', evenements: {},
            addEventListener(type, fn) { this.evenements[type] = fn; },
            setAttribute(nom, valeur) { attributs.set(nom, valeur); },
            removeAttribute(nom) { attributs.delete(nom); },
            getAttribute(nom) { return attributs.get(nom) ?? null; },
            get href() { return this.getAttribute('href'); },
            set href(valeur) { this.setAttribute('href', valeur); }
        };
    }
    const elements = { adresse: element(adresse), codePostal: element(codePostal), ville: element(ville),
        'verifier-adresse': element(), 'adresse-aide': element() };
    runInNewContext(source, { URL, document: { getElementById: id => elements[id] } });
    return elements;
}

test('pas de lien cartographique quand la saisie est incomplète', () => {
    const p = page();
    assert.equal(p['verifier-adresse'].href, null);
    assert.equal(p['verifier-adresse'].getAttribute('aria-disabled'), 'true');
});

test('reprend la saisie actuelle et encode les accents et caractères spéciaux', () => {
    const p = page(' 1 rue de l’Église & du Port ', '06000', 'Nice');
    const url = new URL(p['verifier-adresse'].href);
    assert.equal(url.origin, 'https://www.google.com');
    assert.equal(url.searchParams.get('api'), '1');
    assert.equal(url.searchParams.get('query'), '1 rue de l’Église & du Port 06000 Nice');
    assert.equal(p['verifier-adresse'].getAttribute('aria-disabled'), null);
    p.ville.value = 'Cannes';
    p.ville.evenements.input();
    assert.equal(new URL(p['verifier-adresse'].href).searchParams.get('query'), '1 rue de l’Église & du Port 06000 Cannes');
});

test('retirer un champ désactive le lien et empêche le clic', () => {
    const p = page('1 rue Test', '06000', 'Nice');
    p.adresse.value = '   ';
    let annule = false;
    p['verifier-adresse'].evenements.click({ preventDefault() { annule = true; } });
    assert.equal(p['verifier-adresse'].href, null);
    assert.equal(annule, true);
});

test('refuse une URL dépassant la limite de Google Maps', () => {
    const p = page('é'.repeat(700), '06000', 'Nice');
    assert.equal(p['verifier-adresse'].href, null);
    assert.match(p['adresse-aide'].textContent, /trop longue/);
});
