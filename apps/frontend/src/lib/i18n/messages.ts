import type { Language } from './languages';

export type MessageParams = Record<string, string | number | undefined>;

export interface Catalog {
	[key: string]: string;
}

let currentLang: Language = 'en';
let currentCatalog: Catalog = {};

export function setLanguage(lang: Language, catalog: Catalog): void {
	currentLang = lang;
	currentCatalog = catalog;
}

export function getLanguage(): Language {
	return currentLang;
}

export function t(key: string, params?: MessageParams): string {
	const pluralKey =
		typeof params?.count === 'number' && params.count !== 1 ? `${key}_plural` : key;
	let message = currentCatalog[pluralKey] ?? currentCatalog[key];

	if (message === undefined) {
		message = key;
	}

	if (!params) return message;

	return message.replace(/\{(\w+)\}/g, (_, k: string) => {
		const val = params[k];
		return val !== undefined ? String(val) : `{${k}}`;
	});
}
