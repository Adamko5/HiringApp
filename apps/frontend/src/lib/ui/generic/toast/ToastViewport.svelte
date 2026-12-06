<script lang="ts">
	import ToastItem from './ToastItem.svelte';
	import { toastStore } from './toast';
</script>

{#if $toastStore.length}
	<div
		class="pointer-events-none fixed inset-x-4 top-24 z-[80] flex flex-col gap-3 sm:left-auto sm:right-6 sm:w-[min(24rem,calc(100vw-3rem))]"
		aria-label="Notifications"
	>
		{#each $toastStore as item (item.id)}
			<ToastItem {item} />
		{/each}
	</div>
{/if}
