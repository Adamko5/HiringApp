import { redirect } from '@sveltejs/kit';

import { resolveAuthorizedRoute } from '$config/routes';

import type { PageServerLoad } from './$types';

export const load: PageServerLoad = ({ locals, url }) => {
	if (locals.session.isAuthenticated && locals.session.user) {
		throw redirect(
			303,
			resolveAuthorizedRoute(locals.session.user.roles, url.searchParams.get('next'))
		);
	}

	return {};
};
