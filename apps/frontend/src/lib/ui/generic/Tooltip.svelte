<script lang="ts">
	import IconInfoCircle from '@tabler/icons-svelte/icons/info-circle';
	import type { Snippet } from 'svelte';

	import { UiColor, type UiColor as UiColorValue } from './theme';

	type Placement = 'top' | 'bottom' | 'left' | 'right';

	type Props = {
		children?: Snippet;
		content: string;
		label?: string;
		color?: UiColorValue;
		placement?: Placement;
		className?: string;
	};

	let {
		children,
		content,
		label = 'More information',
		color = UiColor.Brand,
		placement = 'top',
		className = ''
	}: Props = $props();

	const bubbleColorClass = $derived(
		({
			[UiColor.Brand]: 'bg-brand-primary text-white',
			[UiColor.Neutral]: 'bg-app-text text-white',
			[UiColor.Success]: 'bg-emerald-700 text-white',
			[UiColor.Danger]: 'bg-rose-700 text-white'
		})[color]
	);

	const placementClass = $derived(
		({
			top: 'bottom-full left-1/2 mb-2 -translate-x-1/2',
			bottom: 'left-1/2 top-full mt-2 -translate-x-1/2',
			left: 'right-full top-1/2 mr-2 -translate-y-1/2',
			right: 'left-full top-1/2 ml-2 -translate-y-1/2'
		})[placement]
	);
</script>

<span class={`group/tooltip relative inline-flex ${className}`}>
	<button
		type="button"
		class="inline-flex size-7 items-center justify-center rounded-full text-app-text-muted transition hover:bg-sky-50 hover:text-brand-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/35"
		aria-label={label}
	>
		{#if children}
			{@render children()}
		{:else}
			<IconInfoCircle class="size-4" />
		{/if}
	</button>
	<span
		class={`pointer-events-none absolute z-50 hidden w-max max-w-64 rounded-[var(--app-radius-md)] px-3 py-2 text-xs font-medium leading-5 shadow-xl group-hover/tooltip:block group-focus-within/tooltip:block ${bubbleColorClass} ${placementClass}`}
		role="tooltip"
	>
		{content}
	</span>
</span>
