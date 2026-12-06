<script lang="ts">
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Surface from '$ui/Surface.svelte';

	interface Props {
		eyebrow: string;
		title: string;
		description: string;
		actionHref: string;
		actionLabel: string;
		note: string;
	}

	let { eyebrow, title, description, actionHref, actionLabel, note }: Props = $props();
</script>

<Surface tone="hero" className="relative overflow-hidden p-8 sm:p-10">
	<div
		aria-hidden="true"
		class="absolute top-[-2rem] right-[-2rem] h-40 w-40 rounded-full bg-sky-200/40 blur-3xl"
	></div>
	<div
		aria-hidden="true"
		class="absolute bottom-[-2rem] left-[-2rem] h-36 w-36 rounded-full bg-brand-primary/10 blur-3xl"
	></div>

	<div class="relative">
		<p
			class="inline-flex rounded-[var(--app-radius-pill)] border border-white/70 bg-white/72 px-4 py-1 text-sm font-semibold tracking-[0.18em] text-brand-primary uppercase"
		>
			{eyebrow}
		</p>
		<p class="mt-5 text-4xl font-semibold tracking-tight text-app-text">{title}</p>
		<p class="mt-4 max-w-3xl text-base leading-7 text-app-text-muted sm:text-lg">
			{description}
		</p>

		<div class="mt-6 flex flex-col gap-3 sm:flex-row sm:items-center">
			<ButtonLink
				href={actionHref}
				color={UiColor.Brand}
				variant={ActionVariant.Solid}
				className="w-full justify-center sm:w-auto"
			>
				{actionLabel}
			</ButtonLink>

			<p class="text-base leading-6 text-app-text-muted">{note}</p>
		</div>
	</div>
</Surface>
