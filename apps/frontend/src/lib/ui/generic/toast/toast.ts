import { normalizeFrontendError } from '$api/problem';
import { writable } from 'svelte/store';

export type ToastType = 'success' | 'error' | 'warning' | 'info';

export interface ToastAction {
	label: string;
	run: () => void;
}

export interface ToastItem {
	id: string;
	type: ToastType;
	title: string;
	message?: string;
	durationMs: number;
	createdAt: number;
	dismissible: boolean;
	persistent: boolean;
	action?: ToastAction;
	dedupeKey?: string;
}

export interface ToastOptions {
	message?: string;
	durationMs?: number;
	dismissible?: boolean;
	persistent?: boolean;
	action?: ToastAction;
	dedupeKey?: string;
}

const defaultDurationMs: Record<ToastType, number> = {
	success: 4000,
	info: 5000,
	warning: 7000,
	error: 8000
};

const maxVisibleToasts = 4;
const dedupeWindowMs = 2500;
let nextToastId = 0;

const createToastId = () => {
	nextToastId += 1;
	return `toast-${Date.now()}-${nextToastId}`;
};

const toasts = writable<ToastItem[]>([]);
const recentDedupeKeys = new Map<string, number>();

const addToast = (type: ToastType, title: string, options: ToastOptions = {}) => {
	const now = Date.now();
	const dedupeKey = options.dedupeKey;

	if (dedupeKey) {
		const lastSeenAt = recentDedupeKeys.get(dedupeKey);
		if (lastSeenAt && now - lastSeenAt < dedupeWindowMs) {
			return null;
		}
		recentDedupeKeys.set(dedupeKey, now);
	}

	const toast: ToastItem = {
		id: createToastId(),
		type,
		title,
		message: options.message,
		durationMs: options.durationMs ?? defaultDurationMs[type],
		createdAt: now,
		dismissible: options.dismissible ?? true,
		persistent: options.persistent ?? false,
		action: options.action,
		dedupeKey
	};

	toasts.update((current) => [toast, ...current].slice(0, maxVisibleToasts));

	return toast.id;
};

export const toastStore = {
	subscribe: toasts.subscribe
};

export const toast = {
	success: (title: string, options?: ToastOptions) => addToast('success', title, options),
	error: (title: string, options?: ToastOptions) => addToast('error', title, options),
	warning: (title: string, options?: ToastOptions) => addToast('warning', title, options),
	info: (title: string, options?: ToastOptions) => addToast('info', title, options),
	fromError: (error: unknown, fallback: string, options: ToastOptions = {}) => {
		const normalized = normalizeFrontendError(error, fallback);
		console.error(normalized.message, normalized.cause ?? error);

		return addToast('error', normalized.title, {
			...options,
			message:
				normalized.requestId && normalized.message
					? `${normalized.message} Request ID: ${normalized.requestId}`
					: normalized.message,
			dedupeKey:
				options.dedupeKey ??
				`${normalized.kind}:${normalized.status ?? 'none'}:${normalized.message}`
		});
	},
	dismiss: (id: string) => toasts.update((current) => current.filter((item) => item.id !== id)),
	clear: () => toasts.set([])
};
