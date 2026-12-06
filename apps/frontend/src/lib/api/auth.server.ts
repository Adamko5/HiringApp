import { env as privateEnv } from '$env/dynamic/private';
import { env as publicEnv } from '$env/dynamic/public';
import { dev } from '$app/environment';
import type { RequestEvent } from '@sveltejs/kit';

import { me } from '$api/generated/auth';
import type { CurrentUser } from '$lib/auth/session';

const absoluteUrlPattern = /^https?:\/\//i;

const normalizeAbsoluteOrigin = (value: string | undefined) => {
	const trimmed = value?.trim();

	if (!trimmed || !absoluteUrlPattern.test(trimmed)) {
		return '';
	}

	return trimmed.replace(/\/+$/, '');
};

const resolveServerApiOrigin = () =>
	normalizeAbsoluteOrigin(privateEnv.API_SERVER_BASE_URL) ||
	normalizeAbsoluteOrigin(publicEnv.PUBLIC_API_BASE_URL) ||
	(dev ? 'http://localhost:8080' : '');

const createForwardedHeaders = (event: RequestEvent) => {
	const headers = new Headers();
	const cookie = event.request.headers.get('cookie');
	const requestId = event.request.headers.get('x-request-id');

	if (cookie) {
		headers.set('cookie', cookie);
	}

	if (requestId) {
		headers.set('x-request-id', requestId);
	}

	return headers;
};

type SessionLookupResult =
	| {
			kind: 'anonymous';
	  }
	| {
			kind: 'authenticated';
			user: CurrentUser;
	  }
	| {
			kind: 'unavailable';
			reason: string;
	  };

const authServiceUnavailableReason = 'Authentication service is currently unavailable.';

export const readCurrentUserFromRequest = async (
	event: RequestEvent
): Promise<SessionLookupResult> => {
	try {
		const baseUrl = resolveServerApiOrigin();
		const result = await me<false>({
			baseUrl: baseUrl || undefined,
			credentials: 'include',
			fetch: event.fetch,
			headers: createForwardedHeaders(event),
			throwOnError: false
		});

		if (result.response.status === 401) {
			return {
				kind: 'anonymous'
			};
		}

		if (result.data) {
			return {
				kind: 'authenticated',
				user: result.data
			};
		}

		return {
			kind: 'unavailable',
			reason: authServiceUnavailableReason
		};
	} catch {
		return {
			kind: 'unavailable',
			reason: authServiceUnavailableReason
		};
	}
};
