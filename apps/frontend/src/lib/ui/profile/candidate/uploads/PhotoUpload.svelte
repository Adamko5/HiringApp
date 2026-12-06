<script lang="ts">
	import IconAlertCircle from '@tabler/icons-svelte/icons/alert-circle';
	import IconCheck from '@tabler/icons-svelte/icons/check';
	import IconPhoto from '@tabler/icons-svelte/icons/photo';
	import IconTrash from '@tabler/icons-svelte/icons/trash';
	import IconUpload from '@tabler/icons-svelte/icons/upload';

	import Button from '$ui/generic/Button.svelte';
	import IconButton from '$ui/generic/IconButton.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';
	import {
		downloadCandidateFile,
		readCandidateFileMetadata,
		uploadCandidateFile,
		type UploadedFile
	} from './upload';

	interface Props {
		fileId: string | null;
		disabled?: boolean;
		onChange: (fileId: string | null) => void;
	}

	let { fileId, disabled = false, onChange }: Props = $props();

	let inputElement = $state<HTMLInputElement | null>(null);
	let isDragging = $state(false);
	let isUploading = $state(false);
	let isLoadingPreview = $state(false);
	let error = $state<string | null>(null);
	let metadata = $state<UploadedFile | null>(null);
	let previewUrl = $state<string | null>(null);
	let previewSourceId = $state<string | null>(null);

	const hasFile = $derived(Boolean(fileId));
	const accept = 'image/jpeg,image/png,image/webp';

	const revokePreviewUrl = () => {
		if (previewUrl) {
			URL.revokeObjectURL(previewUrl);
			previewUrl = null;
		}
	};

	const setPreviewFromBlob = (blob: Blob, sourceId: string) => {
		revokePreviewUrl();
		previewUrl = URL.createObjectURL(blob);
		previewSourceId = sourceId;
	};

	const loadExistingPhoto = async (currentFileId: string) => {
		isLoadingPreview = true;
		error = null;

		try {
			const [fileMetadata, blob] = await Promise.all([
				readCandidateFileMetadata(currentFileId),
				downloadCandidateFile(currentFileId)
			]);

			if (fileId !== currentFileId) {
				return;
			}

			metadata = fileMetadata;
			setPreviewFromBlob(blob, currentFileId);
		} catch {
			if (fileId === currentFileId) {
				error = 'Unable to load the saved profile photo.';
			}
		} finally {
			if (fileId === currentFileId) {
				isLoadingPreview = false;
			}
		}
	};

	$effect(() => {
		if (!fileId) {
			metadata = null;
			previewSourceId = null;
			revokePreviewUrl();
			return;
		}

		if (previewSourceId === fileId && metadata?.id === fileId) {
			return;
		}

		void loadExistingPhoto(fileId);
	});

	const chooseFile = () => {
		if (!disabled && !isUploading) {
			inputElement?.click();
		}
	};

	const uploadFile = async (file: File) => {
		isUploading = true;
		error = null;

		try {
			const uploadedFile = await uploadCandidateFile(file, 'photo');
			metadata = uploadedFile;
			setPreviewFromBlob(file, uploadedFile.id);
			onChange(uploadedFile.id);
			toast.success('Photo uploaded', {
				message: 'Save the profile to keep this photo attached.',
				dedupeKey: 'candidate-photo:uploaded'
			});
		} catch (uploadError) {
			error = uploadError instanceof Error ? uploadError.message : 'Unable to upload this photo.';
			toast.fromError(uploadError, 'Unable to upload this photo.', {
				dedupeKey: 'candidate-photo:upload-error'
			});
		} finally {
			isUploading = false;
			if (inputElement) {
				inputElement.value = '';
			}
		}
	};

	const handleInputChange = () => {
		const file = inputElement?.files?.[0];
		if (file) {
			void uploadFile(file);
		}
	};

	const handleDrop = (event: DragEvent) => {
		event.preventDefault();
		isDragging = false;

		if (disabled || isUploading) {
			return;
		}

		const file = event.dataTransfer?.files?.[0];
		if (file) {
			void uploadFile(file);
		}
	};

	const removePhoto = () => {
		error = null;
		metadata = null;
		previewSourceId = null;
		revokePreviewUrl();
		onChange(null);
		toast.info('Photo removed', {
			message: 'Save the profile to keep this change.',
			dedupeKey: 'candidate-photo:removed'
		});
	};
</script>

<div class="grid gap-3">
	<input
		bind:this={inputElement}
		accept={accept}
		class="sr-only"
		type="file"
		onchange={handleInputChange}
	/>

	<div
		role="group"
		aria-label="Profile photo upload dropzone"
		ondragenter={(event) => {
			event.preventDefault();
			if (!disabled) isDragging = true;
		}}
		ondragover={(event) => event.preventDefault()}
		ondragleave={() => (isDragging = false)}
		ondrop={handleDrop}
		class="grid gap-4 rounded-[var(--app-radius-md)] border border-dashed px-4 py-4 transition {isDragging
			? 'border-brand-accent bg-brand-accent/6'
			: 'border-app-border-strong bg-white/80'}"
	>
		<div class="flex flex-col gap-4 sm:flex-row sm:items-center">
			<button
				type="button"
				disabled={disabled || isUploading}
				onclick={chooseFile}
				class="group relative flex aspect-square w-28 shrink-0 items-center justify-center overflow-hidden rounded-full border border-app-border-strong bg-app-bg-subtle text-app-text-muted transition hover:border-brand-accent hover:text-brand-primary disabled:cursor-not-allowed disabled:opacity-60"
				aria-label="Choose profile photo"
			>
				{#if previewUrl}
					<img src={previewUrl} alt="" class="size-full object-cover" />
				{:else}
					<IconPhoto aria-hidden="true" class="size-10" stroke={1.8} />
				{/if}
				<span
					class="absolute inset-0 hidden items-center justify-center bg-app-text/50 text-white group-hover:flex"
				>
					<IconUpload aria-hidden="true" class="size-7" stroke={1.9} />
				</span>
			</button>

			<div class="min-w-0 flex-1">
				<div class="flex flex-wrap items-center gap-2">
					<p class="text-lg font-semibold text-app-text">
						{#if metadata}
							{metadata.filename}
						{:else if isLoadingPreview}
							Loading photo...
						{:else}
							Profile photo
						{/if}
					</p>
					{#if hasFile}
						<span
							class="inline-flex items-center gap-1 rounded-[var(--app-radius-pill)] bg-emerald-50 px-2 py-0.5 text-sm font-medium text-emerald-700"
						>
							<IconCheck aria-hidden="true" class="size-4" stroke={2} />
							Attached
						</span>
					{/if}
				</div>
				<p class="mt-1 text-base leading-5 text-app-text-muted">
					Upload a .jpg, .png, or .webp image up to 10 MB. Replacing it keeps the old file detached until cleanup.
				</p>

				<div class="mt-3 flex flex-wrap items-center gap-2">
					<Button
						color={UiColor.Brand}
						variant={ActionVariant.Outline}
						size={ActionSize.Small}
						type="button"
						disabled={disabled}
						loading={isUploading}
						onclick={chooseFile}
					>
						{#if isUploading}Uploading...{:else if hasFile}Replace photo{:else}Upload photo{/if}
					</Button>

					{#if hasFile}
						<IconButton
							label="Remove profile photo"
							color="danger"
							size="md"
							disabled={disabled || isUploading}
							onclick={removePhoto}
						>
							<IconTrash aria-hidden="true" stroke={1.9} />
						</IconButton>
					{/if}
				</div>
			</div>
		</div>
	</div>

	{#if error}
		<p class="inline-flex items-start gap-2 text-base text-rose-700">
			<IconAlertCircle aria-hidden="true" class="mt-0.5 size-5 shrink-0" stroke={1.9} />
			<span>{error}</span>
		</p>
	{/if}
</div>
