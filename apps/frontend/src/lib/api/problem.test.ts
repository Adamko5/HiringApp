import { describe, expect, it } from 'vitest';

import { ApiError, normalizeFrontendError } from './problem';

describe('normalizeFrontendError', () => {
	it('normalizes problem-detail API errors', () => {
		const error = new ApiError({
			status: 409,
			message: 'Invalid transition',
			problem: {
				status: 409,
				title: 'Job cannot be published',
				detail: 'Add at least one required skill first.'
			}
		});

		expect(normalizeFrontendError(error)).toMatchObject({
			kind: 'conflict',
			status: 409,
			title: 'Job cannot be published',
			message: 'Add at least one required skill first.'
		});
	});

	it('uses status-based copy for access failures', () => {
		const error = new ApiError({
			status: 403,
			message: 'Forbidden'
		});

		expect(normalizeFrontendError(error).message).toBe('You do not have access to do that.');
		expect(normalizeFrontendError(error, 'Unable to save right now.').message).toBe(
			'Unable to save right now.'
		);
	});

	it('normalizes network-like TypeErrors', () => {
		const error = normalizeFrontendError(new TypeError('Failed to fetch'));

		expect(error).toMatchObject({
			kind: 'network',
			title: 'Connection problem',
			message: 'Failed to fetch'
		});
	});

	it('normalizes unknown strings', () => {
		expect(normalizeFrontendError('Nope')).toMatchObject({
			kind: 'unexpected',
			message: 'Nope'
		});
	});
});
