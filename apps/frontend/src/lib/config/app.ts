import { env } from '$env/dynamic/public';

const fallbackName = 'HiringApp';
const fallbackApiBaseUrl = '/api';

export const normalizeBaseUrl = (value: string) => {
	const trimmed = value.trim();

	if (!trimmed) {
		return fallbackApiBaseUrl;
	}

	if (trimmed.startsWith('http://') || trimmed.startsWith('https://')) {
		return trimmed.replace(/\/+$/, '');
	}

	const path = trimmed.replace(/^\/+/, '').replace(/\/+$/, '');
	return path ? `/${path}` : fallbackApiBaseUrl;
};

export const appConfig = {
	name: env.PUBLIC_APP_NAME?.trim() || fallbackName,
	tagline: 'Candidate-first hiring, structured for scale.',
	apiBaseUrl: normalizeBaseUrl(env.PUBLIC_API_BASE_URL || fallbackApiBaseUrl)
} as const;
