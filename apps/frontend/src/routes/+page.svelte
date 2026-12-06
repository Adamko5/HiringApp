<script lang="ts">
	import { resolve } from '$app/paths';

	import { appConfig } from '$config/app';
	import { routes } from '$config/routes';

	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Surface from '$ui/Surface.svelte';
</script>

<svelte:head>
	<title>{appConfig.name}</title>
</svelte:head>

<main class="app-content-narrow">
	<Surface tone="hero" className="relative overflow-hidden p-8 sm:p-12 md:p-16">
		<div class="relative">
			<p
				class="inline-flex rounded-[var(--app-radius-pill)] border border-white/70 bg-white/70 px-4 py-1 text-[0.8rem] font-semibold tracking-[0.2em] text-brand-primary uppercase"
			>
				Candidate-first hiring
			</p>

			<div class="mt-5">
				<p class="text-5xl font-semibold tracking-tight text-app-text sm:text-6xl md:text-7xl">
					{appConfig.name}
				</p>
				<p class="mt-4 max-w-lg text-lg leading-7 text-app-text-muted sm:text-xl">
					Find your next opportunity. Or your next great hire.
				</p>
			</div>

			<div class="mt-8 flex flex-wrap items-center gap-3">
				<ButtonLink
					href={routes.register}
					color={UiColor.Brand}
					variant={ActionVariant.Solid}
					size={ActionSize.Large}
				>
					Get started
				</ButtonLink>

				<ButtonLink
					href={routes.signIn}
					color={UiColor.Neutral}
					variant={ActionVariant.Outline}
					size={ActionSize.Large}
				>
					Sign in
				</ButtonLink>
			</div>
		</div>
	</Surface>

	<div class="mt-8 grid gap-4 sm:grid-cols-2">
		<a
			href={resolve(routes.aboutCandidates)}
			class="group rounded-[var(--app-radius-lg)] border border-app-border-soft bg-white/50 p-6 transition hover:border-brand-accent/30 hover:bg-white hover:shadow-soft"
		>
			<p class="text-lg font-semibold tracking-tight text-app-text group-hover:text-brand-primary">
				For Candidates
			</p>
			<p class="mt-2 text-base leading-6 text-app-text-muted">
				Build a profile, showcase your skills, and get discovered.
			</p>
			<span class="mt-3 inline-flex items-center gap-1 text-base font-medium text-brand-primary">
				Learn more
				<span aria-hidden="true" class="transition group-hover:translate-x-0.5">&rarr;</span>
			</span>
		</a>

		<a
			href={resolve(routes.aboutEmployers)}
			class="group rounded-[var(--app-radius-lg)] border border-app-border-soft bg-white/50 p-6 transition hover:border-brand-accent/30 hover:bg-white hover:shadow-soft"
		>
			<p class="text-lg font-semibold tracking-tight text-app-text group-hover:text-brand-primary">
				For Employers
			</p>
			<p class="mt-2 text-base leading-6 text-app-text-muted">
				Discover talent, manage pipelines, and find the right fit.
			</p>
			<span class="mt-3 inline-flex items-center gap-1 text-base font-medium text-brand-primary">
				Learn more
				<span aria-hidden="true" class="transition group-hover:translate-x-0.5">&rarr;</span>
			</span>
		</a>
	</div>
</main>
