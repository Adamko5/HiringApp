<script lang="ts">
	import '../app.css';
	import { afterNavigate } from '$app/navigation';
	import { page } from '$app/state';
	import favicon from '$lib/assets/favicon.svg';
	import { QueryClientProvider } from '@tanstack/svelte-query';
	import { onMount } from 'svelte';

	import { createQueryClient } from '$api/query-client';
	import { setLanguage } from '$i18n/messages';
	import Footer from '$ui/footer/Footer.svelte';
	import Header from '$ui/header/Header.svelte';
	import ToastViewport from '$ui/generic/toast/ToastViewport.svelte';

	let { children } = $props();

	const queryClient = createQueryClient();
	const session = $derived(page.data.session);
	const lang = $derived(page.data.lang);
	const catalog = $derived(page.data.catalog);

	setLanguage(page.data.lang, page.data.catalog);

	$effect(() => {
		setLanguage(lang, catalog);
	});

	onMount(() => {
		if ('scrollRestoration' in history) {
			history.scrollRestoration = 'manual';
		}

		window.scrollTo(0, 0);
	});

	afterNavigate(({ from, to }) => {
		if (from?.url.pathname && from.url.pathname !== to?.url.pathname) {
			window.scrollTo(0, 0);
		}
	});
</script>

<svelte:head><link rel="icon" href={favicon} /></svelte:head>

<QueryClientProvider client={queryClient}>
	<div class="app-layout-shell">
		<Header
			pathname={page.url.pathname}
			isAuthenticated={session.isAuthenticated}
			currentUser={session.user}
		/>

		<div class="app-layout-main">
			<div class="app-layout-content app-layout-stage">
				<svelte:boundary>
					{#key page.url.pathname}
						{@render children()}
					{/key}

					{#snippet failed(error, reset)}
						<div
							class="app-content-narrow rounded-[var(--app-radius-lg)] border border-rose-200 bg-rose-50/80 p-8 text-rose-900 shadow-soft"
						>
							<p class="text-sm font-semibold tracking-[0.18em] uppercase">
								Render error
							</p>
							<h1 class="mt-4 text-3xl font-semibold tracking-tight">
								This page could not render.
							</h1>
							<p class="mt-3 text-base leading-7 text-rose-700">
								{error instanceof Error
									? error.message
									: 'A component failed while drawing this page.'}
							</p>
							<button
								type="button"
								class="mt-5 inline-flex rounded-[var(--app-radius-pill)] bg-rose-900 px-4 py-2 text-base font-semibold text-white"
								onclick={reset}
							>
								Try again
							</button>
						</div>
					{/snippet}
				</svelte:boundary>
			</div>
		</div>

		<Footer pathname={page.url.pathname} />
		<ToastViewport />
	</div>
</QueryClientProvider>
