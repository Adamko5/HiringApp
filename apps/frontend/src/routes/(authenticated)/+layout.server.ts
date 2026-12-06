import { error, redirect } from '@sveltejs/kit';

import { resolveAuthorizedRoute, routes, canAccessPath } from '$config/routes';

import type { LayoutServerLoad } from './$types';

export const load: LayoutServerLoad = ({ locals, url }) => {
	if (locals.session.status === 'unavailable') {
		throw error(503, locals.session.reason);
	}

	if (!locals.session.isAuthenticated) {
		const next = encodeURIComponent(url.pathname + url.search);
		throw redirect(303, `${routes.signIn}?next=${next}`);
	}

	if (!canAccessPath(url.pathname, locals.session.user.roles)) {
		throw redirect(303, resolveAuthorizedRoute(locals.session.user.roles));
	}

	return {};
};
