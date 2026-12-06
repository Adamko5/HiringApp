import { describe, expect, it } from 'vitest';

import type { CurrentUserResponse } from '$api/generated/auth';
import {
	anonymousSession,
	createAuthenticatedSession,
	type AppSession
} from '$lib/auth/session';
import { resolvePostLoginRoute, routes } from '$config/routes';
import { load as rootPageLoad } from '../../routes/+page.server';

const createCurrentUser = (overrides: Partial<CurrentUserResponse>): CurrentUserResponse => ({
	userId: '11111111-1111-4111-8111-111111111111',
	email: 'candidate@example.com',
	displayName: 'Demo User',
	roles: ['CANDIDATE'],
	status: 'ACTIVE',
	...overrides
});

describe('resolvePostLoginRoute', () => {
	it('prefers the employer workspace when the role is present', () => {
		expect(resolvePostLoginRoute(['EMPLOYER'])).toBe(routes.employer);
	});

	it('falls back to the candidate workspace when the candidate role is present', () => {
		expect(resolvePostLoginRoute(['CANDIDATE'])).toBe(routes.candidate);
	});

	it('falls back to the about page when no workspace role is present', () => {
		expect(resolvePostLoginRoute(['ADMIN'])).toBe(routes.about);
	});
});

describe('root page load', () => {
	const expectRedirect = (session: AppSession) => {
		try {
			rootPageLoad({
				locals: {
					session
				}
			} as Parameters<typeof rootPageLoad>[0]);
		} catch (error) {
			expect(error).toMatchObject({
				status: 303
			});

			return error as { location: string; status: number };
		}

		throw new Error('Expected root page load to redirect.');
	};

	it('keeps anonymous visitors on the public landing page', () => {
		expect(
			rootPageLoad({
				locals: {
					session: anonymousSession
				}
			} as Parameters<typeof rootPageLoad>[0])
		).toBeUndefined();
	});

	it('redirects candidates to the candidate workspace', () => {
		expect(
			expectRedirect(
				createAuthenticatedSession(
					createCurrentUser({
						email: 'candidate@example.com',
						roles: ['CANDIDATE']
					})
				)
			).location
		).toBe(routes.candidate);
	});

	it('redirects employers to the employer workspace', () => {
		expect(
			expectRedirect(
				createAuthenticatedSession(
					createCurrentUser({
						userId: '22222222-2222-4222-8222-222222222222',
						email: 'employer@example.com',
						displayName: 'Demo Employer',
						roles: ['EMPLOYER']
					})
				)
			).location
		).toBe(routes.employer);
	});
});
