import type { Language } from './languages';
import { DEFAULT_LANGUAGE } from './languages';
import type { Catalog } from './messages';

const catalogs = new Map<Language, Catalog>();

export async function loadCatalog(lang: Language): Promise<Catalog> {
	if (catalogs.has(lang)) return catalogs.get(lang)!;

	const defaultCatalog: Catalog = (await import(`$messages/${DEFAULT_LANGUAGE}.json`)).default;
	const languageCatalog: Catalog =
		lang === DEFAULT_LANGUAGE ? defaultCatalog : (await import(`$messages/${lang}.json`)).default;
	const mergedCatalog = { ...defaultCatalog, ...languageCatalog };
	catalogs.set(lang, mergedCatalog);
	return mergedCatalog;
}
