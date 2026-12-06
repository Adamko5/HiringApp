import { toast, type ToastOptions } from './toast';

export interface ToastActionOptions<T> {
	successTitle?: string;
	successMessage?: string | ((result: T) => string | undefined);
	errorFallback: string;
	successDedupeKey?: string;
	errorDedupeKey?: string;
	onSuccess?: (result: T) => void | Promise<void>;
}

export async function runWithToast<T>(
	action: () => Promise<T>,
	options: ToastActionOptions<T>
): Promise<T | null> {
	try {
		const result = await action();
		await options.onSuccess?.(result);

		if (options.successTitle) {
			const message =
				typeof options.successMessage === 'function'
					? options.successMessage(result)
					: options.successMessage;
			const toastOptions: ToastOptions = {
				message,
				dedupeKey: options.successDedupeKey
			};

			toast.success(options.successTitle, toastOptions);
		}

		return result;
	} catch (error) {
		toast.fromError(error, options.errorFallback, {
			dedupeKey: options.errorDedupeKey
		});

		return null;
	}
}
