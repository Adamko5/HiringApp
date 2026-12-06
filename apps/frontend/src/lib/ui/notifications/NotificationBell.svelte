<script lang="ts">
	import { onMount, onDestroy } from 'svelte';
	import { notificationsStore } from './notification-store';
	import { t } from '$i18n/messages';

	let unreadCount = $state(0);
	let cleanup: (() => void) | null = null;

	onMount(() => {
		const unsub = notificationsStore.listen((state) => {
			unreadCount = state.unreadCount;
		});
		cleanup = unsub;
	});

	onDestroy(() => {
		cleanup?.();
	});
</script>

<a
	href="/notifications"
	class="group relative inline-flex size-9 items-center justify-center rounded-lg text-app-text-muted transition hover:bg-sky-100 hover:text-brand-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/30"
	aria-label={t('notifications.title')}
	title={t('notifications.title')}
>
	<svg
		xmlns="http://www.w3.org/2000/svg"
		viewBox="0 0 24 24"
		fill="none"
		stroke="currentColor"
		stroke-width="2"
		stroke-linecap="round"
		stroke-linejoin="round"
		class="h-5 w-5"
	>
		<path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9" />
		<path d="M10.3 21a1.94 1.94 0 0 0 3.4 0" />
	</svg>
	{#if unreadCount > 0}
		<span
			class="absolute -right-1 -top-1 flex min-h-4 min-w-4 items-center justify-center rounded-full bg-red-500 px-1 text-[10px] font-bold leading-none text-white"
		>
			{unreadCount > 99 ? '99+' : unreadCount}
		</span>
	{/if}
</a>
