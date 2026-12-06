import type { ProblemDetail } from '$api/generated/auth';

export type FrontendErrorKind =
	| 'validation'
	| 'auth'
	| 'forbidden'
	| 'not_found'
	| 'conflict'
	| 'network'
	| 'service_unavailable'
	| 'unexpected';

export interface FrontendError {
	kind: FrontendErrorKind;
	status?: number;
	title: string;
	message: string;
	requestId?: string;
	cause?: unknown;
}

export class ApiError extends Error {
	readonly status: number;
	readonly problem?: ProblemDetail;
	readonly requestId?: string;

	constructor({
		status,
		message,
		problem,
		requestId
	}: {
		status: number;
		message: string;
		problem?: ProblemDetail;
		requestId?: string;
	}) {
		super(message);
		this.name = 'ApiError';
		this.status = status;
		this.problem = problem;
		this.requestId = requestId;
	}
}

export const isProblemDetail = (value: unknown): value is ProblemDetail =>
	typeof value === 'object' && value !== null && ('title' in value || 'detail' in value);

const defaultFallbackMessage = 'Something went wrong. Please try again.';

const isRecord = (value: unknown): value is Record<string, unknown> =>
	typeof value === 'object' && value !== null;

const stringValue = (value: unknown): string | undefined =>
	typeof value === 'string' && value.trim() ? value.trim() : undefined;

const kindFromStatus = (status?: number): FrontendErrorKind => {
	if (status === 400 || status === 422) return 'validation';
	if (status === 401) return 'auth';
	if (status === 403) return 'forbidden';
	if (status === 404) return 'not_found';
	if (status === 409) return 'conflict';
	if (status && status >= 500) return 'service_unavailable';
	return 'unexpected';
};

const fallbackTitleByKind: Record<FrontendErrorKind, string> = {
	validation: 'Check the form',
	auth: 'Sign in required',
	forbidden: 'No access',
	not_found: 'Not found',
	conflict: 'Action unavailable',
	network: 'Connection problem',
	service_unavailable: 'Service unavailable',
	unexpected: 'Something went wrong'
};

const fallbackMessageByKind: Record<FrontendErrorKind, string> = {
	validation: 'Some information needs to be corrected.',
	auth: 'Please sign in again.',
	forbidden: 'You do not have access to do that.',
	not_found: 'That item could not be found.',
	conflict: 'That action cannot be completed right now.',
	network: 'The app could not reach the server. Please check your connection and try again.',
	service_unavailable: 'The service is unavailable right now. Please try again.',
	unexpected: 'Something went wrong. Please try again.'
};

export const getProblemDetailMessage = (
	value: unknown,
	fallback = defaultFallbackMessage
) => {
	if (!isProblemDetail(value)) {
		return fallback;
	}

	return value.detail || value.title || fallback;
};

export const normalizeFrontendError = (
	value: unknown,
	fallback = defaultFallbackMessage
): FrontendError => {
	if (value instanceof ApiError) {
		const kind = kindFromStatus(value.status);
		const problemTitle = value.problem?.title;
		const problemMessage = value.problem?.detail || value.problem?.title;

		return {
			kind,
			status: value.status,
			title: problemTitle || fallbackTitleByKind[kind],
			message:
				problemMessage ||
				(fallback !== defaultFallbackMessage ? fallback : fallbackMessageByKind[kind]),
			requestId: value.requestId,
			cause: value
		};
	}

	if (isProblemDetail(value)) {
		return {
			kind: 'unexpected',
			title: value.title || fallbackTitleByKind.unexpected,
			message: value.detail || value.title || fallback,
			cause: value
		};
	}

	if (value instanceof Error) {
		const isLikelyNetworkError = value.name === 'TypeError';
		const kind = isLikelyNetworkError ? 'network' : 'unexpected';

		return {
			kind,
			title: fallbackTitleByKind[kind],
			message:
				value.message ||
				(fallback !== defaultFallbackMessage ? fallback : fallbackMessageByKind[kind]),
			cause: value
		};
	}

	if (isRecord(value)) {
		const status = typeof value.status === 'number' ? value.status : undefined;
		const kind = kindFromStatus(status);
		const title = stringValue(value.title) || fallbackTitleByKind[kind];
		const message =
			stringValue(value.detail) ||
			stringValue(value.message) ||
			(fallback !== defaultFallbackMessage ? fallback : fallbackMessageByKind[kind]);
		const requestId = stringValue(value.requestId) || stringValue(value.traceId);

		return {
			kind,
			status,
			title,
			message,
			requestId,
			cause: value
		};
	}

	const stringMessage = stringValue(value);

	return {
		kind: 'unexpected',
		title: fallbackTitleByKind.unexpected,
		message: stringMessage || fallback,
		cause: value
	};
};

export const getFrontendErrorMessage = (
	value: unknown,
	fallback = defaultFallbackMessage
) => normalizeFrontendError(value, fallback).message;
