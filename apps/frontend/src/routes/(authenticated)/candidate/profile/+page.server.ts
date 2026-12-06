import { error } from '@sveltejs/kit';

import { readCurrentCandidateProfileFromRequest } from '$api/candidate.server';

import type { PageServerLoad } from './$types';

export const load: PageServerLoad = async (event) => {
	const result = await readCurrentCandidateProfileFromRequest(event);

	switch (result.kind) {
		case 'found':
			return {
				candidateProfile: result.profile
			};

		case 'missing':
			throw error(404, 'Candidate profile was not found.');

		case 'unauthorized':
			throw error(503, result.reason);

		case 'unavailable':
			throw error(503, result.reason);
	}
};
