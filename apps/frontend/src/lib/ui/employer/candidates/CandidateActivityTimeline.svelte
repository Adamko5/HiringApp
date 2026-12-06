<script lang="ts">
	import IconActivity from '@tabler/icons-svelte/icons/activity';
	import IconBookmark from '@tabler/icons-svelte/icons/bookmark';
	import IconClipboardText from '@tabler/icons-svelte/icons/clipboard-text';
	import IconMessage from '@tabler/icons-svelte/icons/message';
	import IconRouteAltLeft from '@tabler/icons-svelte/icons/route-alt-left';
	import IconUserPlus from '@tabler/icons-svelte/icons/user-plus';

	import {
		readActivity,
		type ActivityResponse
	} from '$api/matching';
	import { getFrontendErrorMessage } from '$api/problem';
	import { t } from '$i18n/messages';
	import LoadingState from '$ui/generic/LoadingState.svelte';
	import Surface from '$ui/Surface.svelte';

	type Props = {
		jobId: string;
		candidateUserId: string;
	};

	let { jobId, candidateUserId }: Props = $props();

	let activities = $state<ActivityResponse[]>([]);
	let loading = $state(true);
	let loadError = $state<string | null>(null);

	$effect(() => {
		void load();
	});

	export function refresh() {
		void load();
	}

	async function load() {
		loading = true;
		loadError = null;
		try {
			activities = await readActivity(jobId, candidateUserId, 20);
		} catch (caught) {
			loadError = getFrontendErrorMessage(caught, t('timeline.loadError'));
		} finally {
			loading = false;
		}
	}

	const activityIcon = (type: string) => {
		if (type.startsWith('NOTE')) return IconClipboardText;
		if (type.startsWith('REVIEW_INVITED') || type.startsWith('REVIEW_INVITATION')) return IconMessage;
		if (type === 'STATUS_CHANGED') return IconRouteAltLeft;
		if (type === 'SHORTLIST_CHANGED') return IconBookmark;
		if (type === 'ASSIGNMENT_CHANGED') return IconUserPlus;
		return IconActivity;
	};

	const activityCopy = (a: ActivityResponse): string => t(`timeline.${a.activityType}`, { ...a.payload }) || a.activityType;

	function formatDate(dateStr: string): string {
		const date = new Date(dateStr);
		return date.toLocaleDateString(undefined, { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
	}
</script>

<div class="grid gap-4">
	<Surface tone="default" className="p-5">
		<h2 class="text-lg font-semibold text-app-text flex items-center gap-2">
			<IconActivity class="size-5" />
			{t('timeline.title')}
		</h2>

		<div class="mt-4">
			{#if loading}
				<LoadingState title={t('common.loading')} />
			{:else if loadError}
				<p class="text-sm text-rose-700">{loadError}</p>
			{:else if activities.length === 0}
				<p class="text-sm text-app-text-muted">{t('timeline.empty')}</p>
			{:else}
			<div class="grid gap-2">
					{#each activities as activity (activity.id)}
						{@const Icon = activityIcon(activity.activityType)}
						<div class="flex items-start gap-3 rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/76 p-3">
							<div class="mt-0.5 shrink-0 text-app-text-muted">
								<Icon class="size-4" />
							</div>
							<div class="min-w-0 flex-1">
								<p class="text-sm text-app-text">{activityCopy(activity)}</p>
								<p class="mt-0.5 text-xs text-app-text-muted">{formatDate(activity.occurredAt)}</p>
							</div>
						</div>
					{/each}
				</div>
			{/if}
		</div>
	</Surface>
</div>