<script lang="ts">
	import IconMessage from '@tabler/icons-svelte/icons/message';
	import IconX from '@tabler/icons-svelte/icons/x';

	import {
		listInvitations,
		createInvitation,
		cancelInvitation,
		type InvitationResponse
	} from '$api/matching';
	import { getFrontendErrorMessage } from '$api/problem';
	import { t } from '$i18n/messages';
	import Button from '$ui/generic/Button.svelte';
	import LoadingState from '$ui/generic/LoadingState.svelte';
	import RichTextarea from '$ui/generic/RichTextarea.svelte';
	import RichTextareaDisplay from '$ui/generic/RichTextareaDisplay.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Surface from '$ui/Surface.svelte';

	type Props = {
		jobId: string;
		candidateUserId: string;
	};

	let { jobId, candidateUserId }: Props = $props();

	let invitations = $state<InvitationResponse[]>([]);
	let loading = $state(true);
	let loadError = $state<string | null>(null);

	let composerMessage = $state('');
	let sending = $state(false);
	let sendError = $state('');

	$effect(() => {
		void loadInvitations();
	});

	async function loadInvitations() {
		loading = true;
		loadError = null;
		try {
			invitations = await listInvitations(jobId, candidateUserId);
		} catch (caught) {
			loadError = getFrontendErrorMessage(caught, t('invitation.loadError'));
		} finally {
			loading = false;
		}
	}

	async function handleSend() {
		sending = true;
		sendError = '';
		try {
			await createInvitation(jobId, candidateUserId, composerMessage || undefined);
			composerMessage = '';
			await loadInvitations();
		} catch (caught) {
			sendError = getFrontendErrorMessage(caught, t('invitation.sendError'));
		} finally {
			sending = false;
		}
	}

	async function handleCancel(invitationId: string) {
		try {
			await cancelInvitation(invitationId);
			await loadInvitations();
		} catch (_) {}
	}

	const statusLabel = (status: string) => t(`invitation.${status}`) || status;

	function formatDate(dateStr: string): string {
		const date = new Date(dateStr);
		return date.toLocaleDateString(undefined, {
			year: 'numeric',
			month: 'short',
			day: 'numeric',
			hour: '2-digit',
			minute: '2-digit'
		});
	}

	const hasPending = $derived(invitations.some((i) => i.status === 'PENDING'));
</script>

<div class="grid gap-4" id="invitations">
	<Surface tone="default" className="p-5">
		<h2 class="text-lg font-semibold text-app-text flex items-center gap-2">
			<IconMessage class="size-5" />
			{t('invitation.title')}
		</h2>

		{#if !hasPending}
			<div class="mt-4 grid gap-3">
				<RichTextarea
					value={composerMessage}
					onChange={(v) => (composerMessage = v)}
					placeholder={t('invitation.composerPlaceholder')}
					maxLength={1200}
					disabled={sending}
					showPreview={false}
					showCharacterCount={composerMessage.length > 0}
					minHeightClass="min-h-20"
				/>
				{#if sendError}
					<p class="text-sm font-medium text-rose-700">{sendError}</p>
				{/if}
				<div class="flex justify-end">
					<Button
						color={UiColor.Brand}
						variant={ActionVariant.Solid}
						size={ActionSize.Medium}
						loading={sending}
						onclick={handleSend}
					>
						{sending ? t('invitation.sending') : t('invitation.sendInvite')}
					</Button>
				</div>
			</div>
		{:else}
			<p class="mt-4 text-sm text-app-text-muted">{t('invitation.hasPending')}</p>
		{/if}
	</Surface>

	{#if loading}
		<LoadingState title={t('common.loading')} />
	{:else if loadError}
		<Surface tone="subtle" className="p-4 text-center">
			<p class="text-sm text-rose-700">{loadError}</p>
		</Surface>
	{:else if invitations.length === 0}
		<Surface tone="subtle" className="p-6 text-center">
			<p class="text-sm text-app-text-muted">{t('invitation.noInvitations')}</p>
		</Surface>
	{:else}
		<div class="grid gap-3">
			{#each invitations as invitation (invitation.id)}
				<Surface tone="default" className="p-4">
					<div class="flex items-start justify-between gap-3">
						<div class="min-w-0 flex-1">
							{#if invitation.message}
								<div class="text-sm leading-6 text-app-text">
									<RichTextareaDisplay value={invitation.message} />
								</div>
							{/if}
							<div class="mt-1 flex flex-wrap items-center gap-2">
								<span class="rounded-full px-2 py-0.5 text-xs font-medium {invitation.status === 'PENDING' ? 'bg-amber-50 text-amber-700' : invitation.status === 'ACCEPTED' ? 'bg-emerald-50 text-emerald-700' : invitation.status === 'DECLINED' ? 'bg-rose-50 text-rose-700' : 'bg-slate-100 text-app-text-muted'}">
									{statusLabel(invitation.status)}
								</span>
								<span class="text-xs text-app-text-muted">{formatDate(invitation.createdAt)}</span>
							</div>
						</div>
						{#if invitation.status === 'PENDING'}
							<button
								type="button"
								class="cursor-pointer rounded-[var(--app-radius-sm)] p-1.5 text-app-text-muted transition hover:bg-rose-50 hover:text-rose-700"
								title={t('invitation.cancel')}
								onclick={() => handleCancel(invitation.id)}
							>
								<IconX class="size-4" />
							</button>
						{/if}
					</div>
				</Surface>
			{/each}
		</div>
	{/if}
</div>