<script lang="ts">
	import { resolve } from '$app/paths';

	import { appConfig } from '$config/app';
	import { routes } from '$config/routes';
	import { aboutOverviewHighlights } from '$lib/content/about';
	import AutoGrid from '$ui/layout/AutoGrid.svelte';
	import Stack from '$ui/layout/Stack.svelte';
	import Surface from '$ui/Surface.svelte';
</script>

<svelte:head>
	<title>About | {appConfig.name}</title>
</svelte:head>

<Stack as="main" space="lg">
	<Surface tone="hero" className="p-8 sm:p-10">
		<p
			class="inline-flex rounded-[var(--app-radius-pill)] border border-white/70 bg-white/70 py-1 text-sm font-semibold tracking-[0.18em] text-brand-primary uppercase"
		>
			About HiringApp
		</p>
		<p class="mt-5 text-4xl font-semibold tracking-tight text-app-text">
			A hiring product built around people being discoverable, not just job posts being listed.
		</p>
		<p class="mt-4 max-w-3xl text-lg leading-7 text-app-text-muted">
			HiringApp is a candidate-first hiring platform. The product direction is to help job
			seekers publish stronger professional profiles and help employers search those profiles
			more clearly from day one.
		</p>
	</Surface>

	<AutoGrid as="section" minColumnWidth="16rem" gap="lg">
		{#each aboutOverviewHighlights as highlight (highlight.title)}
			<Surface className="p-6">
				<p class="text-xl font-medium text-app-text">{highlight.title}</p>
				<p class="mt-3 text-base leading-6 text-app-text-muted">{highlight.description}</p>
			</Surface>
		{/each}
	</AutoGrid>

	<div class="grid gap-6 lg:grid-cols-2">
		<Surface className="p-6 sm:p-8">
			<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary-soft uppercase">
				For candidates
			</p>
			<p class="mt-3 text-3xl font-semibold tracking-tight text-app-text">
				Why the candidate story matters first
			</p>
			<p class="mt-3 text-base leading-6 text-app-text-muted">
				The candidate side is where profile quality, privacy, and discoverability all start.
				This page explains what a better professional presence looks like in the product.
			</p>
			<a
				class="mt-5 inline-flex rounded-[var(--app-radius-md)] bg-brand-primary px-4 py-2.5 text-base font-medium text-app-text-inverse transition hover:bg-brand-primary-soft"
				href={resolve(routes.aboutCandidates)}
			>
				Explore candidate details
			</a>
		</Surface>

		<Surface className="p-6 sm:p-8">
			<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary-soft uppercase">
				For employers
			</p>
			<p class="mt-3 text-3xl font-semibold tracking-tight text-app-text">
				Why structured discovery helps hiring teams
			</p>
			<p class="mt-3 text-base leading-6 text-app-text-muted">
				The employer side focuses on clearer search, faster comparison, and better fit
				signals so teams can spend less time sorting noise and more time reviewing people.
			</p>
			<a
				class="mt-5 inline-flex rounded-[var(--app-radius-md)] bg-brand-primary px-4 py-2.5 text-base font-medium text-app-text-inverse transition hover:bg-brand-primary-soft"
				href={resolve(routes.aboutEmployers)}
			>
				Explore employer details
			</a>
		</Surface>
	</div>
</Stack>
