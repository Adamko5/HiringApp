import type { CurrentUserResponse } from '$api/generated/auth';

export type CurrentUser = CurrentUserResponse;

export type AnonymousSession = {
	isAuthenticated: false;
	status: 'anonymous';
	user: null;
};

export type AuthenticatedSession = {
	isAuthenticated: true;
	status: 'authenticated';
	user: CurrentUser;
};

export type UnavailableSession = {
	isAuthenticated: false;
	reason: string;
	status: 'unavailable';
	user: null;
};

export type AppSession = AnonymousSession | AuthenticatedSession | UnavailableSession;

export const anonymousSession: AppSession = {
	isAuthenticated: false,
	status: 'anonymous',
	user: null
};

export const createAuthenticatedSession = (user: CurrentUser): AppSession => ({
	isAuthenticated: true,
	status: 'authenticated',
	user
});

export const createUnavailableSession = (reason: string): AppSession => ({
	isAuthenticated: false,
	reason,
	status: 'unavailable',
	user: null
});
