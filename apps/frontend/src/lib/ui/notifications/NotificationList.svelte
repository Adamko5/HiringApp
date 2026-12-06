<script lang="ts">
	import { onMount } from 'svelte';
	import { listNotifications, markAsRead, markAllAsRead, deleteNotification, type NotificationDbo } from '$api/notifications';
	import Button from '$ui/generic/Button.svelte';
	import IconButton from '$ui/generic/IconButton.svelte';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';

	let notifications = $state<NotificationDbo[]>([]);
	let totalPages = $state(0);
	let currentPage = $state(0);
	let loading = $state(true);
	let error = $state<string | null>(null);

	const loadPage = async (page: number) => {
		loading = true;
		error = null;
		try {
			const result = await listNotifications({ page, size: 20 });
			notifications = result.content;
			totalPages = result.totalPages;
			currentPage = result.number;
		} catch {
			error = 'Failed to load notifications.';
		} finally {
			loading = false;
		}
	};

	onMount(() => loadPage(0));

	const handleMarkAsRead = async (id: string) => {
		try {
			await markAsRead(id);
			notifications = notifications.map((n) =>
				n.id === id ? { ...n, readAt: new Date().toISOString() } : n
			);
		} catch {
		}
	};

	const handleMarkAllAsRead = async () => {
		try {
			await markAllAsRead();
			notifications = notifications.map((n) => ({
				...n,
				readAt: n.readAt ?? new Date().toISOString()
			}));
		} catch {
		}
	};

	const handleDelete = async (id: string) => {
		try {
			await deleteNotification(id);
			notifications = notifications.filter((n) => n.id !== id);
		} catch {
		}
	};
</script>

<div class="space-y-4">
	<div class="flex items-center justify-between">
		<h2 class="text-lg font-semibold">Notifications</h2>
		{#if notifications.some((n) => !n.readAt)}
			<Button
				onclick={handleMarkAllAsRead}
				color={UiColor.Brand}
				variant={ActionVariant.Ghost}
			>
				Mark all as read
			</Button>
		{/if}
	</div>

	{#if loading}
		<p class="text-app-text-soft">Loading...</p>
	{:else if error}
		<p class="text-red-500">{error}</p>
	{:else if notifications.length === 0}
		<p class="text-app-text-soft">No notifications yet.</p>
	{:else}
		<ul class="divide-y divide-app-border-soft">
			{#each notifications as notification (notification.id)}
				<li
					class="flex items-start gap-3 rounded-lg p-3 {notification.readAt
						? ''
						: 'bg-blue-50'}"
				>
					<div class="min-w-0 flex-1">
						<p class="text-sm font-medium {notification.readAt ? '' : 'text-blue-900'}">
							{notification.title}
						</p>
						{#if notification.body}
							<p class="mt-1 text-sm text-app-text-soft">{notification.body}</p>
						{/if}
						<p class="mt-1 text-xs text-app-text-soft">
							{new Date(notification.createdAt).toLocaleDateString()}
						</p>
					</div>
					<div class="flex shrink-0 gap-1">
						{#if !notification.readAt}
							<IconButton onclick={() => handleMarkAsRead(notification.id)} label="Mark as read">
								<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="h-4 w-4">
									<path d="M20 6L9 17l-5-5" />
								</svg>
							</IconButton>
						{/if}
						<IconButton onclick={() => handleDelete(notification.id)} label="Delete" color="danger">
							<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="h-4 w-4">
								<path d="M3 6h18" />
								<path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" />
								<path d="M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
							</svg>
						</IconButton>
					</div>
				</li>
			{/each}
		</ul>

		{#if totalPages > 1}
			<div class="flex justify-center gap-2 pt-4">
				{#each Array(totalPages) as _, i}
					<Button
						onclick={() => loadPage(i)}
						color={currentPage === i ? UiColor.Brand : UiColor.Neutral}
						variant={ActionVariant.Outline}
					>
						{i + 1}
					</Button>
				{/each}
			</div>
		{/if}
	{/if}
</div>
