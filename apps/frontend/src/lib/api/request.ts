import { ApiError, isProblemDetail } from '$api/problem';

const readResponseBody = async (response: Response): Promise<unknown> => {
	const text = await response.text();

	if (!text.trim()) {
		return null;
	}

	try {
		return JSON.parse(text) as unknown;
	} catch {
		return text;
	}
};

const getRequestId = (headers: Headers) =>
	headers.get('x-request-id') ?? headers.get('x-correlation-id') ?? undefined;

const getErrorMessage = (body: unknown, fallback: string) => {
	if (isProblemDetail(body)) {
		return body.detail || body.title || fallback;
	}

	return typeof body === 'string' && body.trim() ? body.trim() : fallback;
};

export async function requestJson<T>(path: string, init?: RequestInit): Promise<T> {
	const headers = new Headers(init?.headers);
	headers.set('Accept', 'application/json');

	if (init?.body !== undefined && !headers.has('Content-Type') && typeof init.body === 'string') {
		headers.set('Content-Type', 'application/json');
	}

	const response = await fetch(path, {
		...init,
		headers
	});
	const body = await readResponseBody(response);

	if (!response.ok) {
		throw new ApiError({
			status: response.status,
			message: getErrorMessage(body, response.statusText || 'Request failed.'),
			problem: isProblemDetail(body) ? body : undefined,
			requestId: getRequestId(response.headers)
		});
	}

	return body as T;
}
