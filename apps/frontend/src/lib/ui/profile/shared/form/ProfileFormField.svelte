<script lang="ts">
	import type { Snippet } from 'svelte';

	interface Props {
		label: string;
		fieldId?: string;
		description?: string;
		error?: string;
		children: Snippet;
	}

	let { label, fieldId, description = '', error = '', children }: Props = $props();
</script>

<div class="grid gap-2">
	<label
		class="text-lg font-semibold tracking-tight text-app-text"
		for={fieldId}
	>
		{label}
	</label>

	{#if description}
		<p class="text-base leading-5 text-app-text-muted">{description}</p>
	{/if}

	{@render children()}

	{#if error}
		<p class="text-sm font-medium text-rose-700">{error}</p>
	{/if}
</div>
