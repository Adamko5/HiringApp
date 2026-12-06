<script lang="ts">
	import type { Snippet } from 'svelte';
	import type { HTMLButtonAttributes } from 'svelte/elements';

	import {
		ActionSize,
		ActionVariant,
		ActionWidth,
		buildActionClassName,
		type ActionSize as ActionSizeValue,
		type ActionVariant as ActionVariantValue,
		type ActionWidth as ActionWidthValue
	} from './action';
	import { UiColor, type UiColor as UiColorValue } from './theme';

	type Props = Omit<HTMLButtonAttributes, 'children' | 'class'> & {
		children: Snippet;
		color?: UiColorValue;
		variant?: ActionVariantValue;
		size?: ActionSizeValue;
		width?: ActionWidthValue;
		loading?: boolean;
		className?: string;
	};

	let {
		children,
		color = UiColor.Neutral,
		variant = ActionVariant.Outline,
		size = ActionSize.Medium,
		width = ActionWidth.Auto,
		loading = false,
		type = 'button',
		disabled = false,
		className = '',
		...buttonProps
	}: Props = $props();

	const resolvedDisabled = $derived(Boolean(disabled || loading));
	const resolvedClassName = $derived(
		buildActionClassName({
			color,
			variant,
			size,
			width,
			disabled: resolvedDisabled,
			className
		})
	);
</script>

<button
	{...buttonProps}
	{type}
	disabled={resolvedDisabled}
	aria-busy={loading || undefined}
	class={resolvedClassName}
>
	{@render children()}
</button>
