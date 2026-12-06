<script lang="ts">
	import { base } from '$app/paths';
	import type { Snippet } from 'svelte';
	import type { HTMLAnchorAttributes } from 'svelte/elements';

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

	type AnchorClick = HTMLAnchorAttributes['onclick'];

	type Props = Omit<HTMLAnchorAttributes, 'children' | 'class' | 'href'> & {
		children: Snippet;
		href: string;
		color?: UiColorValue;
		variant?: ActionVariantValue;
		size?: ActionSizeValue;
		width?: ActionWidthValue;
		disabled?: boolean;
		className?: string;
	};

	let {
		children,
		href,
		color = UiColor.Neutral,
		variant = ActionVariant.Outline,
		size = ActionSize.Medium,
		width = ActionWidth.Auto,
		disabled = false,
		className = '',
		onclick,
		...anchorProps
	}: Props = $props();

	const resolvedClassName = $derived(
		buildActionClassName({
			color,
			variant,
			size,
			width,
			disabled,
			className
		})
	);

	const resolvedHref = $derived(
		disabled ? undefined : href.startsWith('/') ? `${base}${href}` : href
	);
	const resolvedTabIndex = $derived(disabled ? -1 : anchorProps.tabindex);

	const handleClick: AnchorClick = (event) => {
		if (disabled) {
			event.preventDefault();
			return;
		}

		onclick?.(event);
	};
</script>

<a
	{...anchorProps}
	href={resolvedHref}
	tabindex={resolvedTabIndex}
	aria-disabled={disabled || undefined}
	class={resolvedClassName}
	onclick={handleClick}
>
	{@render children()}
</a>
