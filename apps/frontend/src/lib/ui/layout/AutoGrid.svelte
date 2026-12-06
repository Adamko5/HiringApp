<script lang="ts">
	import type { Snippet } from 'svelte';

	type ElementName = keyof HTMLElementTagNameMap;
	type GridGap = 'sm' | 'md' | 'lg';
	type Props = {
		as?: ElementName;
		minColumnWidth?: string;
		gap?: GridGap;
		className?: string;
		children: Snippet;
	};

	const gapBySize: Record<GridGap, string> = {
		sm: '0.75rem',
		md: 'var(--app-space-stack)',
		lg: 'var(--app-space-section)'
	};

	const buildGridStyle = (gap: GridGap, minColumnWidth: string) =>
		`gap: ${gapBySize[gap]}; grid-template-columns: repeat(auto-fit, minmax(min(100%, ${minColumnWidth}), 1fr));`;

	let {
		as = 'div',
		minColumnWidth = '18rem',
		gap = 'md',
		className = '',
		children
	}: Props = $props();

	const gridStyle = $derived.by(() => buildGridStyle(gap as GridGap, minColumnWidth));
</script>

<svelte:element
	this={as}
	class={`grid ${className}`.trim()}
	style={gridStyle}
>
	{@render children()}
</svelte:element>
