<script lang="ts">
	import { resolve } from '$app/paths';

	import { appConfig } from '$config/app';
	import { routes } from '$config/routes';
	import { candidateHighlights } from '$lib/content/about';
	import AutoGrid from '$ui/layout/AutoGrid.svelte';
	import Stack from '$ui/layout/Stack.svelte';
	import Surface from '$ui/Surface.svelte';
</script>

<svelte:head>
	<title>About Candidates | {appConfig.name}</title>
</svelte:head>

<Stack as="main" space="lg">
	<Surface tone="hero" className="p-8 sm:p-10">
		<p
			class="inline-flex rounded-[var(--app-radius-pill)] border border-white/70 bg-white/70 py-1 text-sm font-semibold tracking-[0.18em] text-brand-primary uppercase"
		>
			About / Candidates
		</p>
		<p class="mt-5 text-4xl font-semibold tracking-tight text-app-text">
			A candidate experience centered on clarity, control, and better professional visibility.
		</p>
		<p class="mt-4 max-w-3xl text-lg leading-7 text-app-text-muted">
			The candidate side of HiringApp is meant to help people present themselves beyond a job
			board profile. The emphasis is on structured information, privacy-aware presence, and a
			clearer signal for employers to search against.
		</p>
	</Surface>

	<AutoGrid as="section" minColumnWidth="16rem" gap="lg">
		{#each candidateHighlights as highlight (highlight.title)}
			<Surface className="p-6">
				<p class="text-xl font-medium text-app-text">{highlight.title}</p>
				<p class="mt-3 text-base leading-6 text-app-text-muted">{highlight.description}</p>
			</Surface>
		{/each}
	</AutoGrid>

	<Surface className="p-6 sm:p-8">
		<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary-soft uppercase">
			Why it matters
		</p>
		<p class="mt-3 text-3xl font-semibold tracking-tight text-app-text">
			A better candidate presence creates a better employer search experience too.
		</p>
		<p class="mt-3 max-w-3xl text-base leading-6 text-app-text-muted">
			When candidate information is structured well, employers get cleaner signals and
			candidates get a more intentional experience. That shared clarity is part of the product
			strategy, not an afterthought.
		</p>
		<a
			class="mt-5 inline-flex rounded-[var(--app-radius-md)] border border-app-border-soft bg-white px-4 py-2.5 text-base font-medium text-app-text transition hover:bg-app-surface"
			href={resolve(routes.about)}
		>
			Back to About
		</a>
	</Surface>
</Stack>
