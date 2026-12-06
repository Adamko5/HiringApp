import { login, logout, me, register, type LoginRequest, type RegisterRequest } from '$api/generated/auth';
import {
	loginMutation as generatedLoginMutation,
	logoutMutation as generatedLogoutMutation,
	registerMutation as generatedRegisterMutation,
	meOptions as generatedCurrentUserOptions,
	meQueryKey as generatedCurrentUserQueryKey
} from '$api/generated/auth/@tanstack/svelte-query.gen';
import type { CurrentUser } from '$lib/auth/session';

export type SignInRequest = LoginRequest;
export type SignUpRequest = RegisterRequest;

export const signIn = async (request: SignInRequest): Promise<CurrentUser> => {
	const { data } = await login({
		body: request,
		throwOnError: true
	});

	return data;
};

export const signUp = async (request: SignUpRequest): Promise<CurrentUser> => {
	const { data } = await register({
		body: request,
		throwOnError: true
	});

	return data;
};

export const readCurrentUser = async (): Promise<CurrentUser | null> => {
	const result = await me<false>({
		throwOnError: false
	});

	return result.data ?? null;
};

export const signOut = async (): Promise<void> => {
	const result = await logout<false>({
		throwOnError: false
	});

	if (result.response.status === 204 || result.response.status === 401) {
		return;
	}

	throw result.error ?? new Error('Unable to log out right now.');
};

export const signInMutation = generatedLoginMutation;
export const signUpMutation = generatedRegisterMutation;
export const signOutMutation = generatedLogoutMutation;
export const currentUserOptions = generatedCurrentUserOptions;
export const currentUserQueryKey = generatedCurrentUserQueryKey;
