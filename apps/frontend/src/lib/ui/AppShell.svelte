<script lang="ts">
	import type { Snippet } from 'svelte';

	let { children } = $props<{
		children: Snippet;
	}>();
</script>

<div>
	<main class="order-1 min-w-0 space-y-6 lg:order-2">
		{@render children()}
	</main>
</div>
