import type { ClientInit, HandleClientError } from '@sveltejs/kit';

import { toast } from '$ui/generic/toast/toast';

export const init: ClientInit = () => {
	window.addEventListener('unhandledrejection', (event) => {
		toast.fromError(event.reason, 'An unexpected background error occurred.', {
			dedupeKey: 'global:unhandled-rejection'
		});
	});

	window.addEventListener('error', (event) => {
		toast.fromError(event.error ?? event.message, 'An unexpected app error occurred.', {
			dedupeKey: 'global:window-error'
		});
	});
};

export const handleError: HandleClientError = ({ error, message }) => {
	toast.fromError(error, message || 'An unexpected app error occurred.', {
		dedupeKey: 'global:client-error'
	});

	return {
		message
	};
};
