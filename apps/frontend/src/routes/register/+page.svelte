<script lang="ts">
	import { base } from '$app/paths';

	import { appConfig } from '$config/app';
	import { routes } from '$config/routes';

	import Stack from '$ui/layout/Stack.svelte';
	import Surface from '$ui/Surface.svelte';

	const cards = [
		{
			title: "I'm a Candidate",
			description:
				'Create a profile, set your preferences, and let employers find you.',
			href: routes.registerCandidate
		},
		{
			title: "I'm an Employer",
			description:
				'Discover candidates, manage pipelines, and find the right talent.',
			href: routes.registerEmployer
		}
	] as const;
</script>

<svelte:head>
	<title>Register | {appConfig.name}</title>
</svelte:head>

<main class="app-content-narrow">
	<Surface tone="subtle" className="p-6 sm:p-8">
		<Stack space="lg">
			<div>
				<p class="text-4xl font-semibold tracking-tight text-app-text sm:text-5xl">
					Create your account
				</p>
				<p class="mt-3 max-w-2xl text-base leading-6 text-app-text-muted">
					Choose how you want to use {appConfig.name}. You can always update your
					profile details later.
				</p>
			</div>

			<div class="grid gap-4 sm:grid-cols-2">
				{#each cards as card (card.href)}
					<a
						href={`${base}${card.href}`}
						class="group rounded-[var(--app-radius-lg)] border border-app-border-soft bg-white/80 p-6 transition hover:border-brand-accent/40 hover:bg-white hover:shadow-sm"
					>
						<p class="text-xl font-semibold tracking-tight text-app-text group-hover:text-brand-primary">
							{card.title}
						</p>
						<p class="mt-2 text-base leading-6 text-app-text-muted">
							{card.description}
						</p>
					</a>
				{/each}
			</div>

			<p class="text-center text-base text-app-text-muted">
				Already have an account?
				<a
					href={`${base}${routes.signIn}`}
					class="font-medium text-brand-primary transition hover:text-brand-primary-soft"
				>
					Sign in
				</a>
			</p>
		</Stack>
	</Surface>
</main>
