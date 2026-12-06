<script lang="ts">
	import { resolve } from '$app/paths';

	import { appConfig } from '$config/app';
	import { routes } from '$config/routes';

	let {
		compact = false,
		inverted = false
	} = $props<{
		compact?: boolean;
		inverted?: boolean;
	}>();
</script>

<a
	href={resolve(routes.home)}
	aria-label={`${appConfig.name} home`}
	class="group inline-flex items-center gap-3 sm:gap-4"
>
	<span
		class="relative flex h-11 w-11 shrink-0 items-center justify-center overflow-hidden rounded-[1.5rem] border border-white/15 bg-brand-primary text-base font-semibold tracking-[0.08em] text-white shadow-soft"
	>
		<span
			aria-hidden="true"
			class="absolute inset-0 bg-[radial-gradient(circle_at_top,_rgba(56,189,248,0.38),transparent_55%),linear-gradient(140deg,_rgba(31,77,134,1)_0%,_rgba(15,39,71,1)_100%)] transition duration-300 group-hover:scale-105"
		></span>
		<span
			aria-hidden="true"
			class="absolute inset-[1px] rounded-[calc(1.25rem-1px)] border border-white/12"
		></span>
		<span class="relative">H</span>
		<span
			aria-hidden="true"
			class="absolute right-2.5 bottom-2.5 h-2 w-2 rounded-full bg-brand-accent ring-2 ring-brand-primary-soft"
		></span>
	</span>

	<span class="flex min-w-0 flex-col">
		<span class={`text-base font-semibold tracking-tight sm:text-lg ${inverted ? 'text-app-text-inverse' : 'text-app-text'}`}>
			{appConfig.name}
		</span>

		{#if !compact}
			<span
				class={`mt-1 hidden text-[0.7rem] font-medium tracking-[0.18em] uppercase sm:block ${
					inverted ? 'text-white/72' : 'text-brand-primary-soft'
				}`}
			>
				Candidate-first hiring
			</span>
		{/if}
	</span>
</a>
