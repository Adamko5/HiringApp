import { error } from '@sveltejs/kit';

import { readCurrentEmployerProfileFromRequest } from '$api/employer.server';

import type { PageServerLoad } from './$types';

export const load: PageServerLoad = async (event) => {
	const result = await readCurrentEmployerProfileFromRequest(event);

	switch (result.kind) {
		case 'found':
			return {
				employerProfile: result.profile
			};

		case 'missing':
			throw error(404, 'Employer profile was not found.');

		case 'unauthorized':
			throw error(503, result.reason);

		case 'unavailable':
			throw error(503, result.reason);
	}
};
