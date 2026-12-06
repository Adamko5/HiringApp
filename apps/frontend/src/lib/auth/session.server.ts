import type { RequestEvent } from '@sveltejs/kit';

import { readCurrentUserFromRequest } from '$api/auth.server';

import {
	anonymousSession,
	createAuthenticatedSession,
	createUnavailableSession,
	type AppSession
} from './session';

export const resolveSession = async (event: RequestEvent): Promise<AppSession> => {
	const result = await readCurrentUserFromRequest(event);

	if (result.kind === 'authenticated') {
		return createAuthenticatedSession(result.user);
	}

	if (result.kind === 'unavailable') {
		return createUnavailableSession(result.reason);
	}

	return anonymousSession;
};
