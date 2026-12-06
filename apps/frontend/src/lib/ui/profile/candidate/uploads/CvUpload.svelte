<script lang="ts">
	import IconAlertCircle from '@tabler/icons-svelte/icons/alert-circle';
	import IconCheck from '@tabler/icons-svelte/icons/check';
	import IconFileText from '@tabler/icons-svelte/icons/file-text';
	import IconTrash from '@tabler/icons-svelte/icons/trash';
	import IconUpload from '@tabler/icons-svelte/icons/upload';

	import Button from '$ui/generic/Button.svelte';
	import IconButton from '$ui/generic/IconButton.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';
	import {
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
	let isUploading = $state(false);
	let isLoadingMetadata = $state(false);
	let error = $state<string | null>(null);
	let metadata = $state<UploadedFile | null>(null);
	let loadedFileId = $state<string | null>(null);

	const hasFile = $derived(Boolean(fileId));

	const formatFileSize = (bytes: number) => {
		const megabytes = bytes / (1024 * 1024);

		return `${megabytes.toFixed(megabytes >= 10 ? 0 : 1)} MB`;
	};

	const loadMetadata = async (currentFileId: string) => {
		isLoadingMetadata = true;
		error = null;

		try {
			const fileMetadata = await readCandidateFileMetadata(currentFileId);
			if (fileId === currentFileId) {
				metadata = fileMetadata;
				loadedFileId = currentFileId;
			}
		} catch {
			if (fileId === currentFileId) {
				error = 'Unable to load the saved CV metadata.';
			}
		} finally {
			if (fileId === currentFileId) {
				isLoadingMetadata = false;
			}
		}
	};

	$effect(() => {
		if (!fileId) {
			metadata = null;
			loadedFileId = null;
			return;
		}

		if (loadedFileId === fileId) {
			return;
		}

		void loadMetadata(fileId);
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
			const uploadedFile = await uploadCandidateFile(file, 'cv');
			metadata = uploadedFile;
			loadedFileId = uploadedFile.id;
			onChange(uploadedFile.id);
			toast.success('CV uploaded', {
				message: 'Save the profile to keep this CV attached.',
				dedupeKey: 'candidate-cv:uploaded'
			});
		} catch (uploadError) {
			error = uploadError instanceof Error ? uploadError.message : 'Unable to upload this CV.';
			toast.fromError(uploadError, 'Unable to upload this CV.', {
				dedupeKey: 'candidate-cv:upload-error'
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

	const removeCv = () => {
		error = null;
		metadata = null;
		loadedFileId = null;
		onChange(null);
		toast.info('CV removed', {
			message: 'Save the profile to keep this change.',
			dedupeKey: 'candidate-cv:removed'
		});
	};
</script>

<div class="grid gap-3">
	<input
		bind:this={inputElement}
		accept="application/pdf"
		class="sr-only"
		type="file"
		onchange={handleInputChange}
	/>

	<div class="rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/80 px-4 py-4">
		<div class="flex flex-col gap-4 sm:flex-row sm:items-center">
			<div
				class="flex size-14 shrink-0 items-center justify-center rounded-[var(--app-radius-md)] border border-app-border-strong bg-app-bg-subtle text-app-text-muted"
			>
				<IconFileText aria-hidden="true" class="size-8" stroke={1.8} />
			</div>

			<div class="min-w-0 flex-1">
				<div class="flex flex-wrap items-center gap-2">
					<p class="truncate text-lg font-semibold text-app-text">
						{#if metadata}
							{metadata.filename}
						{:else if isLoadingMetadata}
							Loading CV...
						{:else}
							CV document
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
					{#if metadata}
						PDF - {formatFileSize(metadata.size)}
					{:else}
						Upload a .pdf document up to 10 MB. Replacing it keeps the old file detached until cleanup.
					{/if}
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
						<span class="inline-flex items-center gap-2">
							<IconUpload aria-hidden="true" class="size-5" stroke={1.9} />
							{#if isUploading}Uploading...{:else if hasFile}Replace CV{:else}Upload CV{/if}
						</span>
					</Button>

					{#if hasFile}
						<IconButton
							label="Remove CV"
							color="danger"
							size="md"
							disabled={disabled || isUploading}
							onclick={removeCv}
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
