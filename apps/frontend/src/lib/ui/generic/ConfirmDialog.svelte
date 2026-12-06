<script lang="ts">
	import type { Snippet } from 'svelte';
	import { ActionSize, ActionVariant } from './action';
	import Button from './Button.svelte';
	import Dialog, { DialogSize, type DialogSize as DialogSizeValue } from './Dialog.svelte';
	import { UiColor, type UiColor as UiColorValue } from './theme';

	interface Props {
		open: boolean;
		title: string;
		description?: string;
		confirmLabel?: string;
		cancelLabel?: string;
		confirmColor?: UiColorValue;
		size?: DialogSizeValue;
		loading?: boolean;
		onConfirm?: () => void;
		onCancel?: () => void;
		children?: Snippet;
	}

	let {
		open,
		title,
		description = '',
		confirmLabel = 'Confirm',
		cancelLabel = 'Cancel',
		confirmColor = UiColor.Danger,
		size = DialogSize.Medium,
		loading = false,
		onConfirm,
		onCancel,
		children
	}: Props = $props();
</script>

<Dialog
	{open}
	{title}
	{description}
	{size}
	onClose={loading ? undefined : onCancel}
>
	{#if children}
		{@render children()}
	{/if}

	{#snippet footer()}
		<Button
			color={UiColor.Neutral}
			variant={ActionVariant.Outline}
			size={ActionSize.Medium}
			disabled={loading}
			onclick={onCancel}
		>
			{cancelLabel}
		</Button>

		<Button
			color={confirmColor}
			variant={ActionVariant.Solid}
			size={ActionSize.Medium}
			loading={loading}
			onclick={onConfirm}
		>
			{#if loading}Working...{:else}{confirmLabel}{/if}
		</Button>
	{/snippet}
</Dialog>
