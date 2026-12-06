<script lang="ts">
	import IconUserPlus from '@tabler/icons-svelte/icons/user-plus';
	import IconX from '@tabler/icons-svelte/icons/x';

	import {
		getReview,
		assignReview,
		type ReviewResponse
	} from '$api/matching';
	import { ApiError } from '$api/problem';
	import { getFrontendErrorMessage } from '$api/problem';
	import { t } from '$i18n/messages';
	import Button from '$ui/generic/Button.svelte';
	import LoadingState from '$ui/generic/LoadingState.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Surface from '$ui/Surface.svelte';

	type Props = {
		jobId: string;
		candidateUserId: string;
	};

	let { jobId, candidateUserId }: Props = $props();

	let review = $state<ReviewResponse | null>(null);
	let loading = $state(true);
	let loadError = $state<string | null>(null);
	let saving = $state(false);
	let saveError = $state('');

	$effect(() => {
		void loadReview();
	});

	async function loadReview() {
		loading = true;
		loadError = null;
		try {
			review = await getReview(jobId, candidateUserId);
		} catch (caught) {
			if (caught instanceof ApiError && caught.status === 404) {
				review = null;
				return;
			}
			loadError = getFrontendErrorMessage(caught, t('assignment.loadError'));
		} finally {
			loading = false;
		}
	}

	async function handleClearAssignment() {
		if (!review) return;
		saving = true;
		saveError = '';
		try {
			review = await assignReview(jobId, candidateUserId, null, review.version);
		} catch (caught) {
			saveError = getFrontendErrorMessage(caught, t('assignment.saveError'));
		} finally {
			saving = false;
		}
	}
</script>

<div class="grid gap-4">
	<Surface tone="default" className="p-5">
		<h2 class="text-lg font-semibold text-app-text flex items-center gap-2">
			<IconUserPlus class="size-5" />
			{t('assignment.title')}
		</h2>

		<div class="mt-4">
			{#if loading}
				<LoadingState title={t('common.loading')} />
			{:else if loadError}
				<p class="text-sm text-rose-700">{loadError}</p>
			{:else if review}
				<div class="grid gap-2">
					{#if review.assignedEmployerUserId}
						<div class="flex items-center justify-between gap-3 rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/76 p-3">
							<div class="min-w-0">
								<p class="text-sm font-medium text-app-text">{t('assignment.assignedTo')}</p>
								<p class="text-sm text-app-text-muted">{review.assignedEmployerUserId}</p>
							</div>
							<button
								type="button"
								class="cursor-pointer rounded-[var(--app-radius-sm)] p-1.5 text-app-text-muted transition hover:bg-rose-50 hover:text-rose-700"
								disabled={saving}
								title={t('assignment.clear')}
								onclick={handleClearAssignment}
							>
								<IconX class="size-4" />
							</button>
						</div>
					{:else}
						<p class="text-sm text-app-text-muted">{t('assignment.notAssigned')}</p>
					{/if}
					{#if saveError}
						<p class="text-sm font-medium text-rose-700">{saveError}</p>
					{/if}
				</div>
			{:else}
				<p class="text-sm text-app-text-muted">{t('assignment.notAssigned')}</p>
			{/if}
		</div>
	</Surface>
</div>
