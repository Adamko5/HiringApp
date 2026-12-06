<script lang="ts">
	import IconBookmark from '@tabler/icons-svelte/icons/bookmark';
	import IconBookmarkFilled from '@tabler/icons-svelte/icons/bookmark-filled';
	import IconClipboardText from '@tabler/icons-svelte/icons/clipboard-text';
	import IconEye from '@tabler/icons-svelte/icons/eye';
	import IconMessage from '@tabler/icons-svelte/icons/message';
	import IconRouteAltLeft from '@tabler/icons-svelte/icons/route-alt-left';

	import {
		saveJobCandidate,
		unsaveJobCandidate,
		type CandidateCardResponse
	} from '$api/matching';
	import { t } from '$i18n/messages';
	import Button from '$ui/generic/Button.svelte';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';

	type Props = {
		candidate: CandidateCardResponse;
		jobId: string;
		detailHref?: string;
		compact?: boolean;
		onSavedChange?: (saved: boolean) => void;
	};

	let { candidate, jobId, detailHref, compact = false, onSavedChange }: Props = $props();

	let saving = $state(false);

	const size = $derived(compact ? ActionSize.Small : ActionSize.Medium);

	async function toggleSaved() {
		const nextSaved = !candidate.saved;
		saving = true;
		onSavedChange?.(nextSaved);

		try {
			if (nextSaved) {
				await saveJobCandidate(jobId, candidate.candidateUserId);
				toast.success(t('candidateActions.savedToast'), {
					dedupeKey: `save:${jobId}:${candidate.candidateUserId}`
				});
			} else {
				await unsaveJobCandidate(jobId, candidate.candidateUserId);
				toast.info(t('candidateActions.unsavedToast'), {
					dedupeKey: `unsave:${jobId}:${candidate.candidateUserId}`
				});
			}
		} catch (error) {
			onSavedChange?.(!nextSaved);
			toast.fromError(error, t('candidateActions.saveError'), {
				dedupeKey: `save-error:${jobId}:${candidate.candidateUserId}`
			});
		} finally {
			saving = false;
		}
	}
</script>

<div class="flex flex-wrap items-center gap-2">
	{#if detailHref}
		<ButtonLink href={detailHref} size={size} color={UiColor.Brand} variant={ActionVariant.Outline}>
			<IconEye class="size-4" />
			{t('common.view')}
		</ButtonLink>
	{/if}

	<Button
		size={size}
		color={candidate.saved ? UiColor.Success : UiColor.Neutral}
		variant={ActionVariant.Outline}
		loading={saving}
		onclick={toggleSaved}
	>
		{#if candidate.saved}
			<IconBookmarkFilled class="size-4" />
			{t('common.saved')}
		{:else}
			<IconBookmark class="size-4" />
			{t('common.save')}
		{/if}
	</Button>

	{#if detailHref}
		<a href="{detailHref}#notes" class="inline-flex cursor-pointer items-center justify-center gap-2 whitespace-nowrap rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/76 px-3 py-2 text-base font-medium text-app-text-muted transition hover:bg-app-surface hover:bg-sky-100">
			<IconClipboardText class="size-4" />
			{t('candidateActions.todoNote')}
		</a>
	{:else}
		<Button size={size} color={UiColor.Neutral} variant={ActionVariant.Outline} disabled>
			<IconClipboardText class="size-4" />
			{t('candidateActions.todoNote')}
		</Button>
	{/if}
	{#if detailHref}
		<a href="{detailHref}#pipeline" class="inline-flex cursor-pointer items-center justify-center gap-2 whitespace-nowrap rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/76 px-3 py-2 text-base font-medium text-app-text-muted transition hover:bg-app-surface hover:bg-sky-100">
			<IconRouteAltLeft class="size-4" />
			{t('candidateActions.todoPipeline')}
		</a>
	{:else}
		<Button size={size} color={UiColor.Neutral} variant={ActionVariant.Outline} disabled>
			<IconRouteAltLeft class="size-4" />
			{t('candidateActions.todoPipeline')}
		</Button>
	{/if}
	{#if detailHref}
		<a href="{detailHref}#invitations" class="inline-flex cursor-pointer items-center justify-center gap-2 whitespace-nowrap rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/76 px-3 py-2 text-base font-medium text-app-text-muted transition hover:bg-app-surface hover:bg-sky-100">
			<IconMessage class="size-4" />
			{t('candidateActions.todoMessage')}
		</a>
	{:else}
		<Button size={size} color={UiColor.Neutral} variant={ActionVariant.Outline} disabled>
			<IconMessage class="size-4" />
			{t('candidateActions.todoMessage')}
		</Button>
	{/if}
</div>
