import { env } from '$env/dynamic/public';

const absoluteUrlPattern = /^https?:\/\//i;

// Generated operation paths already include `/api`, so only an absolute origin
// should be injected here. Relative path prefixes would duplicate the segment.
const resolveApiOrigin = (value: string | undefined) => {
	const trimmed = value?.trim();

	if (!trimmed) {
		return '';
	}

	if (!absoluteUrlPattern.test(trimmed)) {
		return '';
	}

	try {
		return new URL(trimmed).origin;
	} catch {
		return '';
	}
};

export const createClientConfig = <TConfig extends object>(config: TConfig) => ({
	...config,
	baseUrl: resolveApiOrigin(env.PUBLIC_API_BASE_URL),
	credentials: 'include' as const
});
