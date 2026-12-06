<script lang="ts">
	import type { Snippet } from 'svelte';

	export type IconButtonColor = 'neutral' | 'brand' | 'danger';
	export type IconButtonSize = 'sm' | 'md' | 'lg';

	interface Props {
		children: Snippet;
		label: string;
		color?: IconButtonColor;
		size?: IconButtonSize;
		type?: 'button' | 'submit' | 'reset';
		disabled?: boolean;
		className?: string;
		onclick?: (e: MouseEvent) => void;
	}

	let {
		children,
		label,
		color = 'neutral',
		size = 'md',
		type = 'button',
		disabled = false,
		className = '',
		onclick = undefined
	}: Props = $props();

	const colorClasses: Record<IconButtonColor, string> = {
		neutral:
			'text-app-text-muted hover:bg-app-bg-subtle hover:text-app-text active:bg-app-border-strong',
		brand: 'text-brand-primary/70 hover:bg-sky-100 hover:text-brand-primary active:bg-sky-200',
		danger: 'text-app-text-muted hover:bg-rose-100 hover:text-rose-600 active:bg-rose-200'
	};

	const sizeClasses: Record<IconButtonSize, string> = {
		sm: 'size-8',
		md: 'size-9',
		lg: 'size-10'
	};

	const iconSizeClasses: Record<IconButtonSize, string> = {
		sm: '[&_svg]:size-4',
		md: '[&_svg]:size-5',
		lg: '[&_svg]:size-6'
	};
</script>

<button
	{type}
	{disabled}
	{onclick}
	aria-label={label}
	title={label}
	class="inline-flex items-center justify-center rounded-lg font-semibold transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/30 focus-visible:ring-offset-1 {colorClasses[color]} {sizeClasses[size]} {iconSizeClasses[size]} {disabled ? 'cursor-not-allowed opacity-50' : ''} {className}"
>
	{@render children()}
</button>
