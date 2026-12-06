<script lang="ts">
	import { page } from '$app/state';

	import { routes } from '$config/routes';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Surface from '$ui/Surface.svelte';

	const title = $derived(
		page.status === 404 ? 'Page not found' : 'Something went wrong'
	);
	const message = $derived(
		page.error?.message ??
			'The app could not load this page. Try refreshing, or head back home.'
	);
</script>

<svelte:head>
	<title>{page.status} | HiringApp</title>
</svelte:head>

<div class="app-content-narrow">
	<Surface tone="hero" className="p-8 sm:p-10">
		<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary-soft uppercase">
			{page.status}
		</p>
		<h1 class="mt-4 text-4xl font-semibold tracking-tight text-app-text">{title}</h1>
		<p class="mt-4 text-base leading-7 text-app-text-muted sm:text-lg">{message}</p>

		<div class="mt-6">
			<ButtonLink
				href={routes.home}
				color={UiColor.Brand}
				variant={ActionVariant.Solid}
			>
				Home
			</ButtonLink>
		</div>
	</Surface>
</div>
