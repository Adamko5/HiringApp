<script lang="ts">
	import IconClipboardText from '@tabler/icons-svelte/icons/clipboard-text';
	import IconPencil from '@tabler/icons-svelte/icons/pencil';
	import IconTrash from '@tabler/icons-svelte/icons/trash';
	import IconX from '@tabler/icons-svelte/icons/x';

	import {
		listReviewNotes,
		addReviewNote,
		updateReviewNote,
		deleteReviewNote,
		type NoteResponse
	} from '$api/matching';
	import { getFrontendErrorMessage } from '$api/problem';
	import { t } from '$i18n/messages';
	import Button from '$ui/generic/Button.svelte';
	import IconButton from '$ui/generic/IconButton.svelte';
	import LoadingState from '$ui/generic/LoadingState.svelte';
	import RichTextarea from '$ui/generic/RichTextarea.svelte';
	import RichTextareaDisplay from '$ui/generic/RichTextareaDisplay.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';
	import Surface from '$ui/Surface.svelte';

	type Props = {
		jobId: string;
		candidateUserId: string;
	};

	let { jobId, candidateUserId }: Props = $props();

	let notes = $state<NoteResponse[]>([]);
	let loading = $state(true);
	let loadError = $state<string | null>(null);

	// Composer state
	let composerBody = $state('');
	let adding = $state(false);
	let composerError = $state('');

	// Editing state: note ID -> editing body
	let editingNoteId = $state<string | null>(null);
	let editingBody = $state('');
	let editingSaving = $state(false);
	let editingError = $state('');

	$effect(() => {
		void loadNotes();
	});

	async function loadNotes() {
		loading = true;
		loadError = null;
		try {
			notes = await listReviewNotes(jobId, candidateUserId);
		} catch (caught) {
			loadError = getFrontendErrorMessage(caught, t('notes.loadError'));
		} finally {
			loading = false;
		}
	}

	async function handleAddNote() {
		const trimmed = composerBody.trim();
		if (!trimmed) return;

		adding = true;
		composerError = '';
		try {
			await addReviewNote(jobId, candidateUserId, trimmed);
			composerBody = '';
			await loadNotes();
		} catch (caught) {
			composerError = getFrontendErrorMessage(caught, t('notes.addError'));
		} finally {
			adding = false;
		}
	}

	function startEditing(note: NoteResponse) {
		editingNoteId = note.id;
		editingBody = note.body;
		editingError = '';
	}

	function cancelEditing() {
		editingNoteId = null;
		editingBody = '';
		editingError = '';
	}

	async function handleUpdateNote(noteId: string, expectedVersion: number) {
		const trimmed = editingBody.trim();
		if (!trimmed) return;

		editingSaving = true;
		editingError = '';
		try {
			await updateReviewNote(noteId, trimmed, expectedVersion);
			editingNoteId = null;
			editingBody = '';
			await loadNotes();
		} catch (caught) {
			editingError = getFrontendErrorMessage(caught, t('notes.updateError'));
		} finally {
			editingSaving = false;
		}
	}

	async function handleDeleteNote(noteId: string, expectedVersion: number) {
		try {
			await deleteReviewNote(noteId, expectedVersion);
			toast.success(t('notes.deleted'), {
				dedupeKey: `note-deleted:${noteId}`
			});
			await loadNotes();
		} catch (caught) {
			toast.fromError(caught, t('notes.deleteError'), {
				dedupeKey: `note-delete-error:${noteId}`
			});
		}
	}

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
</script>

<div class="grid gap-4" id="notes">
	<Surface tone="default" className="p-5">
		<h2 class="text-lg font-semibold text-app-text flex items-center gap-2">
			<IconClipboardText class="size-5" />
			{t('notes.title')}
		</h2>

		<!-- Composer -->
		<div class="mt-4 grid gap-3">
			<RichTextarea
				value={composerBody}
				onChange={(v) => (composerBody = v)}
				placeholder={t('notes.composerPlaceholder')}
				maxLength={3000}
				disabled={adding}
				showPreview={false}
				showCharacterCount={composerBody.length > 0}
				minHeightClass="min-h-24"
			/>
			{#if composerError}
				<p class="text-sm font-medium text-rose-700">{composerError}</p>
			{/if}
			<div class="flex justify-end">
				<Button
					color={UiColor.Brand}
					variant={ActionVariant.Solid}
					size={ActionSize.Medium}
					loading={adding}
					disabled={!composerBody.trim()}
					onclick={handleAddNote}
				>
					{adding ? t('notes.adding') : t('notes.addNote')}
				</Button>
			</div>
		</div>
	</Surface>

	<!-- Notes list -->
	{#if loading}
		<LoadingState title={t('common.loading')} />
	{:else if loadError}
		<Surface tone="subtle" className="p-4 text-center">
			<p class="text-sm text-rose-700">{loadError}</p>
			<Button
				color={UiColor.Neutral}
				variant={ActionVariant.Ghost}
				size={ActionSize.Small}
				onclick={() => loadNotes()}
				className="mt-2"
			>
				{t('common.retry')}
			</Button>
		</Surface>
	{:else if notes.length === 0}
		<Surface tone="subtle" className="p-6 text-center">
			<p class="text-sm text-app-text-muted">{t('notes.empty')}</p>
		</Surface>
	{:else}
		<div class="grid gap-3">
			{#each notes as note (note.id)}
				<Surface tone="default" className="p-4">
					{#if editingNoteId === note.id}
						<div class="grid gap-3">
							<RichTextarea
								value={editingBody}
								onChange={(v) => (editingBody = v)}
								placeholder={t('notes.composerPlaceholder')}
								maxLength={3000}
								disabled={editingSaving}
								showPreview={false}
								showCharacterCount={editingBody.length > 0}
								minHeightClass="min-h-20"
							/>
							{#if editingError}
								<p class="text-sm font-medium text-rose-700">{editingError}</p>
							{/if}
							<div class="flex items-center justify-end gap-2">
								<Button
									color={UiColor.Neutral}
									variant={ActionVariant.Ghost}
									size={ActionSize.Small}
									onclick={cancelEditing}
									disabled={editingSaving}
								>
									{t('notes.cancelEdit')}
								</Button>
								<Button
									color={UiColor.Brand}
									variant={ActionVariant.Solid}
									size={ActionSize.Small}
									loading={editingSaving}
									disabled={!editingBody.trim()}
									onclick={() => handleUpdateNote(note.id, note.version)}
								>
									{editingSaving ? t('notes.saving') : t('notes.saveEdit')}
								</Button>
							</div>
						</div>
					{:else}
						<div>
							<div class="flex items-start justify-between gap-3">
								<div class="min-w-0 flex-1">
									<div class="text-sm leading-6 text-app-text">
										<RichTextareaDisplay value={note.body} />
									</div>
									<p class="mt-2 text-xs text-app-text-muted">
										{formatDate(note.updatedAt)}
										{#if note.authorEmployerUserId !== note.updatedByEmployerUserId}
											<span class="ml-1">(edited)</span>
										{/if}
									</p>
								</div>
								<div class="flex shrink-0 items-center gap-1">
									<IconButton
										label={t('notes.edit')}
										size="sm"
										onclick={() => startEditing(note)}
									>
										<IconPencil class="size-4" />
									</IconButton>
									<IconButton
										label={t('notes.delete')}
										size="sm"
										onclick={() => handleDeleteNote(note.id, note.version)}
									>
										<IconTrash class="size-4 text-rose-600" />
									</IconButton>
								</div>
							</div>
						</div>
					{/if}
				</Surface>
			{/each}
		</div>
	{/if}
</div>