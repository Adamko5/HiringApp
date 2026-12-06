<script lang="ts">
	import IconChevronDown from '@tabler/icons-svelte/icons/chevron-down';
	import { tick } from 'svelte';
	import type { Snippet } from 'svelte';

	import { UiColor, type UiColor as UiColorValue } from './theme';

	type Props = {
		title: string;
		description?: string;
		children: Snippet;
		color?: UiColorValue;
		initiallyExpanded?: boolean;
		className?: string;
		headerClassName?: string;
		contentClassName?: string;
	};

	const dropdownToneClassNames: Record<
		UiColorValue,
		{ frame: string; header: string; content: string; icon: string }
	> = {
		brand: {
			frame: 'bg-app-border-strong/78 shadow-soft',
			header:
				'bg-[linear-gradient(180deg,rgba(255,255,255,0.97),rgba(249,252,255,0.95))] hover:bg-[linear-gradient(180deg,rgba(239,248,255,0.95),rgba(255,255,255,0.97))]',
			content:
				'border-t border-app-border-soft/90 bg-[linear-gradient(180deg,rgba(238,247,255,0.78),rgba(255,255,255,0.96))]',
			icon: 'bg-sky-100 text-brand-primary'
		},
		neutral: {
			frame: 'bg-app-border-strong/78 shadow-soft',
			header: 'bg-white/96 hover:bg-app-canvas-strong/82',
			content: 'border-t border-app-border-soft/90 bg-app-surface-muted/82',
			icon: 'bg-app-canvas-strong text-brand-primary'
		},
		success: {
			frame: 'bg-emerald-200 shadow-soft',
			header: 'bg-white/96 hover:bg-emerald-50/88',
			content: 'border-t border-emerald-200 bg-emerald-50/55',
			icon: 'bg-emerald-100 text-emerald-700'
		},
		danger: {
			frame: 'bg-rose-300 shadow-soft',
			header: 'bg-white/96 hover:bg-rose-50/88',
			content: 'border-t border-rose-200 bg-rose-50/55',
			icon: 'bg-rose-100 text-rose-700'
		}
	};

	let {
		title,
		description = '',
		children,
		color = UiColor.Brand,
		initiallyExpanded = false,
		className = '',
		headerClassName = '',
		contentClassName = ''
	}: Props = $props();

	let expanded = $state(false);
	let rootElement = $state<HTMLDivElement | null>(null);

	let hasInitialized = false;

	$effect(() => {
		if (hasInitialized) {
			return;
		}

		expanded = initiallyExpanded;
		hasInitialized = true;
	});

	const toneClassNames = $derived(dropdownToneClassNames[color]);
	const contentGridStyle = $derived(`grid-template-rows: ${expanded ? '1fr' : '0fr'};`);
	const headerShapeClassName = $derived(
		expanded
			? 'rounded-t-[calc(var(--app-radius-lg)-1px)]'
			: 'rounded-[calc(var(--app-radius-lg)-1px)]'
	);

	const toggleExpanded = async () => {
		const topBefore = rootElement?.getBoundingClientRect().top ?? 0;

		expanded = !expanded;
		await tick();

		const topAfter = rootElement?.getBoundingClientRect().top ?? 0;
		const scrollAdjustment = topAfter - topBefore;

		if (Math.abs(scrollAdjustment) > 1 && typeof window !== 'undefined') {
			window.scrollBy({ top: scrollAdjustment, behavior: 'auto' });
		}
	};
</script>

<div
	bind:this={rootElement}
	class={`overflow-hidden rounded-[var(--app-radius-lg)] p-px ${toneClassNames.frame} ${className}`.trim()}
	style="overflow-anchor: none;"
>
	<button
		type="button"
		aria-expanded={expanded}
		class={`flex w-full cursor-pointer items-start justify-between gap-6 px-5 py-4 text-left transition duration-200 ${toneClassNames.header} ${headerShapeClassName} ${headerClassName}`.trim()}
		onclick={toggleExpanded}
	>
		<span class="min-w-0">
			<span class="block text-lg font-semibold tracking-tight text-app-text">{title}</span>

			{#if description}
				<span class="mt-2 block text-base leading-6 text-app-text-muted">{description}</span>
			{/if}
		</span>

		<span
			class={`mt-0.5 inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-full transition duration-300 ${toneClassNames.icon} ${
				expanded ? 'rotate-180' : ''
			}`}
			aria-hidden="true"
		>
			<IconChevronDown size={24} stroke={2.25} />
		</span>
	</button>

	<div
		class="grid transition-[grid-template-rows] duration-300 ease-out"
		style={contentGridStyle}
	>
		<div
			class={`min-h-0 overflow-hidden transition-opacity duration-200 ${
				expanded ? 'opacity-100' : 'opacity-0'
			}`.trim()}
			style="overflow-anchor: none;"
		>
			<div
				class={`rounded-b-[calc(var(--app-radius-lg)-1px)] ${toneClassNames.content} ${contentClassName}`.trim()}
			>
				<div class="px-5 py-4">
					{@render children()}
				</div>
			</div>
		</div>
	</div>
</div>
