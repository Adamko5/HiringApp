<script lang="ts">
	import NotificationList from '$ui/notifications/NotificationList.svelte';
	import Surface from '$ui/Surface.svelte';
</script>

<div class="app-layout-content py-8">
	<div class="mx-auto max-w-2xl">
		<Surface>
			<NotificationList />
		</Surface>

		<div class="mt-6 text-center">
			<a
				href="/notifications/preferences"
				class="text-sm text-brand-primary underline underline-offset-2 hover:text-brand-primary-soft"
			>
				Notification preferences
			</a>
		</div>
	</div>
</div>
