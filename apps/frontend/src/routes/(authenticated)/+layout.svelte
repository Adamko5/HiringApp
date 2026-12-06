<script lang="ts">
	import { onMount } from 'svelte';
	import AppShell from '$ui/AppShell.svelte';
	import { notificationsStore } from '$ui/notifications/notification-store';

	let { children } = $props();

	onMount(() => {
		notificationsStore.init();
		return () => {
			notificationsStore.destroy();
		};
	});
</script>

<AppShell>
	{@render children()}
</AppShell>
