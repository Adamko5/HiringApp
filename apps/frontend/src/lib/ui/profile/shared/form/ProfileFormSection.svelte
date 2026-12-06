<script lang="ts">
	import type { Snippet } from 'svelte';

	import Surface from '$ui/Surface.svelte';
	import Stack from '$ui/layout/Stack.svelte';

	interface Props {
		title: string;
		description: string;
		children: Snippet;
	}

	let { title, description, children }: Props = $props();
</script>

<Surface tone="subtle" className="p-5 sm:p-6">
	<Stack space="md">
	<div>
		<h3 class="text-2xl font-semibold tracking-tight text-app-text">{title}</h3>
		<p class="mt-2 max-w-3xl text-lg leading-6 text-app-text-muted">{description}</p>
	</div>

		{@render children()}
	</Stack>
</Surface>
