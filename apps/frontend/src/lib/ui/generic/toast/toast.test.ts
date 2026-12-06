import { get } from 'svelte/store';
import { describe, expect, it } from 'vitest';

import { toast, toastStore } from './toast';

describe('toast store', () => {
	it('adds and dismisses toasts', () => {
		toast.clear();
		const id = toast.success('Saved');

		expect(get(toastStore)).toHaveLength(1);
		expect(get(toastStore)[0]).toMatchObject({
			type: 'success',
			title: 'Saved'
		});

		expect(id).toBeTruthy();
		toast.dismiss(id as string);
		expect(get(toastStore)).toHaveLength(0);
	});

	it('deduplicates repeated toasts', () => {
		toast.clear();
		toast.error('Failed', { dedupeKey: 'same-error' });
		toast.error('Failed again', { dedupeKey: 'same-error' });

		expect(get(toastStore)).toHaveLength(1);
	});

	it('caps visible toasts', () => {
		toast.clear();
		for (let index = 0; index < 8; index += 1) {
			toast.info(`Info ${index}`, { dedupeKey: `info-${index}` });
		}

		expect(get(toastStore)).toHaveLength(4);
	});
});
