<script lang="ts">
	import IconRouteAltLeft from '@tabler/icons-svelte/icons/route-alt-left';

	import {
		getReview,
		changeReviewStatus,
		startReview,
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
	let changing = $state(false);
	let changeError = $state<string | null>(null);
	let starting = $state(false);

	$effect(() => {
		void loadReview();
	});

	export function refresh() {
		void loadReview();
	}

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
			loadError = getFrontendErrorMessage(caught, t('status.loadError'));
		} finally {
			loading = false;
		}
	}

	async function handleStartReview() {
		starting = true;
		changeError = null;
		try {
			review = await startReview(jobId, candidateUserId);
		} catch (caught) {
			changeError = getFrontendErrorMessage(caught, t('status.changeError'));
		} finally {
			starting = false;
		}
	}

	async function handleStatusChange(newStatus: string) {
		if (!review) return;
		changing = true;
		changeError = null;
		try {
			review = await changeReviewStatus(jobId, candidateUserId, newStatus, review.version);
		} catch (caught) {
			changeError = getFrontendErrorMessage(caught, t('status.changeError'));
		} finally {
			changing = false;
		}
	}

	const statusColor = (status: string): UiColor => {
		switch (status) {
			case 'REVIEWING': return UiColor.Brand;
			case 'INTERVIEWING': return UiColor.Brand;
			case 'OFFER_PLANNED': return UiColor.Success;
			case 'HIRED_INTERNAL': return UiColor.Success;
			case 'REJECTED_INTERNAL': return UiColor.Danger;
			default: return UiColor.Neutral;
		}
	};

	const statusLabel = (status: string) => t(`status.${status}`) || status;
</script>

<div class="grid gap-4" id="pipeline">
	<Surface tone="default" className="p-5">
		<h2 class="text-lg font-semibold text-app-text flex items-center gap-2">
			<IconRouteAltLeft class="size-5" />
			{t('status.title')}
		</h2>

		<div class="mt-4">
			{#if loading}
				<LoadingState title={t('common.loading')} />
			{:else if loadError}
				<div class="text-center">
					<p class="text-sm text-rose-700">{loadError}</p>
					<Button
						color={UiColor.Neutral}
						variant={ActionVariant.Ghost}
						size={ActionSize.Small}
						onclick={() => loadReview()}
						className="mt-2"
					>
						{t('common.retry')}
					</Button>
				</div>
			{:else if review}
				<div class="grid gap-3">
					<div class="flex flex-wrap items-center gap-2">
						<span
							class="rounded-full px-3 py-1.5 text-sm font-medium {statusColor(review.status) === UiColor.Brand ? 'bg-brand-primary/10 text-brand-primary' : statusColor(review.status) === UiColor.Success ? 'bg-emerald-50 text-emerald-700' : statusColor(review.status) === UiColor.Danger ? 'bg-rose-50 text-rose-700' : 'bg-slate-100 text-app-text-muted'}"
						>
							{statusLabel(review.status)}
						</span>
					</div>

					{#if review.canChangeStatus && review.allowedNextStatuses.length > 0}
						<div class="grid gap-2">
							<p class="text-sm font-medium text-app-text-muted">{t('status.changeStatus')}</p>
							<div class="flex flex-wrap gap-2">
								{#each review.allowedNextStatuses as nextStatus}
									<button
										type="button"
										class="cursor-pointer rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/76 px-3 py-1.5 text-sm font-medium text-app-text-muted transition hover:bg-app-surface hover:bg-brand-primary/10 hover:text-brand-primary disabled:opacity-65"
										disabled={changing}
										onclick={() => handleStatusChange(nextStatus)}
									>
										{statusLabel(nextStatus)}
									</button>
								{/each}
							</div>
							{#if changeError}
								<p class="text-sm font-medium text-rose-700">{changeError}</p>
							{/if}
						</div>
					{:else if !review.canChangeStatus}
						<p class="text-sm text-app-text-muted">{t('status.noReview')}</p>
					{/if}
				</div>
			{:else}
				<div class="grid gap-3">
					<p class="text-sm text-app-text-muted">{t('status.noReview')}</p>
					<div>
						<Button
							color={UiColor.Brand}
							variant={ActionVariant.Solid}
							size={ActionSize.Small}
							loading={starting}
							onclick={handleStartReview}
						>
							{t('status.startReview')}
						</Button>
					</div>
					{#if changeError}
						<p class="text-sm font-medium text-rose-700">{changeError}</p>
					{/if}
				</div>
			{/if}
		</div>
	</Surface>
</div>
