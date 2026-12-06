import { redirect } from '@sveltejs/kit';

import { resolvePostLoginRoute, routes } from '$config/routes';

import type { PageServerLoad } from './$types';

export const load: PageServerLoad = ({ locals }) => {
	if (locals.session.isAuthenticated) {
		throw redirect(303, resolvePostLoginRoute(locals.session.user.roles));
	}
};
