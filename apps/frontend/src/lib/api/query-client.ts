import { browser } from '$app/environment';
import { QueryClient } from '@tanstack/svelte-query';

export const createQueryClient = () =>
	new QueryClient({
		defaultOptions: {
			mutations: {
				retry: false
			},
			queries: {
				refetchOnWindowFocus: browser,
				retry: false,
				staleTime: 30_000
			}
		}
	});
