<script lang="ts">
	import IconX from '@tabler/icons-svelte/icons/x';

	import IconButton from '$ui/generic/IconButton.svelte';

	interface Props {
		label: string;
		onRemove?: () => void;
	}

	let { label, onRemove }: Props = $props();
</script>

<span
	class="inline-flex items-center gap-1 rounded-[var(--app-radius-pill)] border border-sky-200 bg-sky-50 px-2.5 py-1 text-base font-medium text-sky-700 transition-colors"
>
	<span class="ml-0.5">{label}</span>

	{#if onRemove}
		<IconButton
			label="Remove {label}"
			size="sm"
			color="brand"
			onclick={onRemove}
		>
			<IconX aria-hidden="true" stroke={2.2} />
		</IconButton>
	{/if}
</span>
