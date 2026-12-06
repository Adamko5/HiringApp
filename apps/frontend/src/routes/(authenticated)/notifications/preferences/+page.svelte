<script lang="ts">
	import { onMount } from 'svelte';
	import { getPreferences, upsertPreference, type NotificationPreferenceDbo } from '$api/notifications';
	import Surface from '$ui/Surface.svelte';

	let preferences = $state<NotificationPreferenceDbo[]>([]);
	let loading = $state(true);
	let saving = $state(false);

	const notificationTypes = [
		'COMPANY_INVITE_ACCEPTED',
		'CANDIDATE_SAVED_YOU',
		'NEW_MATCH',
		'MESSAGE_RECEIVED',
		'APPLICATION_STATUS_CHANGE',
		'CANDIDATE_SHOWED_INTEREST'
	] as const;

	const channels = ['IN_APP', 'EMAIL'] as const;

	const preferenceKey = (type: string, channel: string) => `${type}:${channel}`;

	let preferenceMap = $state<Map<string, boolean>>(new Map());

	const rebuildPreferenceMap = () => {
		const map = new Map<string, boolean>();
		for (const p of preferences) {
			map.set(preferenceKey(p.notificationType, p.channel), p.enabled);
		}
		for (const type of notificationTypes) {
			for (const channel of channels) {
				const key = preferenceKey(type, channel);
				if (!map.has(key)) {
					map.set(key, true);
				}
			}
		}
		preferenceMap = map;
	};

	const isEnabled = (type: string, channel: string) =>
		preferenceMap.get(preferenceKey(type, channel)) ?? true;

	const preferenceFor = (type: string, channel: string) =>
		preferences.find((p) => p.notificationType === type && p.channel === channel);

	const isMandatory = (type: string, channel: string) => preferenceFor(type, channel)?.mandatory ?? false;

	const toggle = async (type: string, channel: string) => {
		if (isMandatory(type, channel)) return;

		const current = isEnabled(type, channel);
		saving = true;
		try {
			const updated = await upsertPreference({
				notificationType: type,
				channel,
				enabled: !current
			});
			preferences = preferences.map((p) =>
				p.notificationType === type && p.channel === channel ? updated : p
			);
			if (!preferences.find((p) => p.notificationType === type && p.channel === channel)) {
				preferences = [...preferences, updated];
			}
			rebuildPreferenceMap();
		} catch {
		} finally {
			saving = false;
		}
	};

	const typeLabel = (type: string) => {
		const labels: Record<string, string> = {
			COMPANY_INVITE_ACCEPTED: 'Company invite accepted',
			CANDIDATE_SAVED_YOU: 'Candidate saved you',
			NEW_MATCH: 'New match',
			MESSAGE_RECEIVED: 'Message received',
			APPLICATION_STATUS_CHANGE: 'Application status change',
			CANDIDATE_SHOWED_INTEREST: 'Candidate showed interest'
		};
		return labels[type] ?? type;
	};

	onMount(async () => {
		try {
			preferences = await getPreferences();
		} catch {
			preferences = [];
		} finally {
			rebuildPreferenceMap();
			loading = false;
		}
	});
</script>

<div class="app-layout-content py-8">
	<div class="mx-auto max-w-2xl">
		<Surface>
			<div class="space-y-6">
				<div>
					<h2 class="text-lg font-semibold">Notification Preferences</h2>
					<p class="mt-1 text-sm text-app-text-soft">
						Choose which notifications you want to receive and how.
					</p>
				</div>

				{#if loading}
					<p class="text-app-text-soft">Loading preferences...</p>
				{:else}
					<div class="overflow-x-auto">
						<table class="w-full text-left text-sm">
							<thead>
								<tr class="border-b border-app-border-soft">
									<th class="pb-2 font-medium">Notification type</th>
									{#each channels as channel}
										<th class="pb-2 pl-4 font-medium capitalize">{channel.toLowerCase().replace('_', ' ')}</th>
									{/each}
								</tr>
							</thead>
							<tbody>
								{#each notificationTypes as type}
									<tr class="border-b border-app-border-soft last:border-0">
										<td class="py-3 pr-4">{typeLabel(type)}</td>
										{#each channels as channel}
											<td class="py-3 pl-4">
												<button
													class="flex size-6 items-center justify-center rounded border {isEnabled(type, channel)
														? 'border-brand-primary bg-brand-primary text-white'
														: 'border-app-border-soft bg-white'} transition-colors disabled:opacity-50"
													onclick={() => toggle(type, channel)}
													disabled={saving || isMandatory(type, channel)}
													aria-label="{isEnabled(type, channel) ? 'Disable' : 'Enable'} {typeLabel(type)} via {channel}"
													title={isMandatory(type, channel) ? 'Required notification' : undefined}
												>
													{#if isEnabled(type, channel)}
														<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" class="h-3 w-3">
															<path d="M20 6L9 17l-5-5" />
														</svg>
													{/if}
												</button>
											</td>
										{/each}
									</tr>
								{/each}
							</tbody>
						</table>
					</div>
				{/if}

				<div class="pt-2">
					<a href="/notifications" class="text-sm text-brand-primary underline underline-offset-2 hover:text-brand-primary-soft">
						Back to notifications
					</a>
				</div>
			</div>
		</Surface>
	</div>
</div>
