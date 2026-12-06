<script lang="ts">
	import type { Snippet } from 'svelte';

	type ElementName = keyof HTMLElementTagNameMap;
	type SurfaceTone = 'default' | 'subtle' | 'hero';
	type Props = {
		as?: ElementName;
		tone?: SurfaceTone;
		className?: string;
		children: Snippet;
	};

	const toneStyles: Record<SurfaceTone, string> = {
		default: [
			'--surface-background: var(--app-color-surface)',
			'--surface-border: var(--app-color-border-soft)',
			'--surface-shadow: var(--app-shadow-soft)'
		].join('; '),
		subtle: [
			'--surface-background: linear-gradient(180deg, rgba(255,255,255,0.95) 0%, rgba(248,251,255,1) 100%)',
			'--surface-border: var(--app-color-border-strong)',
			'--surface-shadow: var(--app-shadow-soft)'
		].join('; '),
		hero: [
			'--surface-background: linear-gradient(135deg, rgba(255,255,255,0.96) 0%, rgba(237,245,255,0.98) 48%, rgba(221,239,255,1) 100%)',
			'--surface-border: rgba(31, 77, 134, 0.18)',
			'--surface-shadow: var(--app-shadow-panel)'
		].join('; ')
	};

	const buildSurfaceStyle = (tone: SurfaceTone) =>
		`${toneStyles[tone]}; background: var(--surface-background); border-color: var(--surface-border); box-shadow: var(--surface-shadow);`;

	let {
		as = 'section',
		tone = 'default',
		className = '',
		children
	}: Props = $props();

	const surfaceStyle = $derived.by(() => buildSurfaceStyle(tone as SurfaceTone));
</script>

<svelte:element
	this={as}
	class={`rounded-[var(--app-radius-lg)] border backdrop-blur-sm ${className}`.trim()}
	style={surfaceStyle}
>
	{@render children()}
</svelte:element>
