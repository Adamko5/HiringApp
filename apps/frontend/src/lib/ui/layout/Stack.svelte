<script lang="ts">
	import type { Snippet } from 'svelte';

	type ElementName = keyof HTMLElementTagNameMap;
	type StackSpace = 'xs' | 'sm' | 'md' | 'lg' | 'xl';
	type Props = {
		as?: ElementName;
		space?: StackSpace;
		className?: string;
		children: Snippet;
	};

	const gapBySpace: Record<StackSpace, string> = {
		xs: '0.5rem',
		sm: '0.75rem',
		md: 'var(--app-space-stack)',
		lg: 'var(--app-space-section)',
		xl: 'calc(var(--app-space-section) + 0.75rem)'
	};

	const buildStackStyle = (space: StackSpace) => `gap: ${gapBySpace[space]};`;

	let {
		as = 'div',
		space = 'md',
		className = '',
		children
	}: Props = $props();

	const stackStyle = $derived.by(() => buildStackStyle(space as StackSpace));
</script>

<svelte:element
	this={as}
	class={`grid ${className}`.trim()}
	style={stackStyle}
>
	{@render children()}
</svelte:element>
