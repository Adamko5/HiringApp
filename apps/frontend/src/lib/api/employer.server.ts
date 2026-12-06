import { env as privateEnv } from '$env/dynamic/private';
import { env as publicEnv } from '$env/dynamic/public';
import { dev } from '$app/environment';
import type { RequestEvent } from '@sveltejs/kit';

import { me } from '$api/generated/employer';
import type { CurrentEmployerProfile } from '$api/employer';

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

export type EmployerProfileLookupResult =
	| {
			kind: 'missing';
	  }
	| {
			kind: 'unauthorized';
			reason: string;
	  }
	| {
			kind: 'found';
			profile: CurrentEmployerProfile;
	  }
	| {
			kind: 'unavailable';
			reason: string;
	};

const employerServiceUnavailableReason = 'Employer profile service is currently unavailable.';
const employerProfileUnauthorizedReason =
	'Employer profile could not be loaded for the current authenticated session.';

export const readCurrentEmployerProfileFromRequest = async (
	event: RequestEvent
): Promise<EmployerProfileLookupResult> => {
	try {
		const baseUrl = resolveServerApiOrigin();
		const result = await me<false>({
			baseUrl: baseUrl || undefined,
			credentials: 'include',
			fetch: event.fetch,
			headers: createForwardedHeaders(event),
			throwOnError: false
		});

		if (result.response.status === 404) {
			return {
				kind: 'missing'
			};
		}

		if ([401, 403].includes(result.response.status)) {
			return {
				kind: 'unauthorized',
				reason: employerProfileUnauthorizedReason
			};
		}

		if (result.data) {
			return {
				kind: 'found',
				profile: result.data
			};
		}

		return {
			kind: 'unavailable',
			reason: employerServiceUnavailableReason
		};
	} catch {
		return {
			kind: 'unavailable',
			reason: employerServiceUnavailableReason
		};
	}
};
