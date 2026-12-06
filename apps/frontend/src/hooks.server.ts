import type { Handle } from '@sveltejs/kit';

import { resolveSession } from '$lib/auth/session.server';
import { detectLanguage } from '$i18n/languages';
import { loadCatalog } from '$i18n/catalog.server';

const LANG_COOKIE = 'lang';

export const handle: Handle = async ({ event, resolve }) => {
	event.locals.session = await resolveSession(event);

	const lang = detectLanguage(
		event.request.headers.get('Accept-Language'),
		event.cookies.get(LANG_COOKIE)
	);
	event.locals.lang = lang;

	const catalog = await loadCatalog(lang);
	event.locals.catalog = catalog;

	return resolve(event);
};
