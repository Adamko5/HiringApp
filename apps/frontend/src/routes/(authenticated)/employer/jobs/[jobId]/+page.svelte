<script lang="ts">
	import { goto } from '$app/navigation';
	import { page } from '$app/stores';
	import {
		archiveJob,
		closeJob,
		publishJob,
		readJobDetail,
		updateJob,
		type JobDetailResponse
	} from '$api/employer-jobs';
	import { getFrontendErrorMessage } from '$api/problem';
	import { appConfig } from '$config/app';
	import Surface from '$ui/Surface.svelte';
	import JobActionRow from '$ui/employer/jobs/JobActionRow.svelte';
	import JobSkillEditor from '$ui/employer/jobs/JobSkillEditor.svelte';
	import { jobEmploymentTypeOptions } from '$ui/employer/jobs/job-form-options';
	import {
		toJobSkillRequest,
		type JobSkillEntry,
		type JobSkillRequirementLevel
	} from '$ui/employer/jobs/job-skill-editor';
	import ConfirmDialog from '$ui/generic/ConfirmDialog.svelte';
	import RichTextarea from '$ui/generic/RichTextarea.svelte';
	import Select from '$ui/generic/Select.svelte';
	import { toast } from '$ui/generic/toast/toast';

	let job: JobDetailResponse | null = $state(null);
	let loading = $state(true);
	let error = $state<string | null>(null);
	let submitting = $state(false);
	let formError = $state<string | null>(null);
	let pendingLifecycleAction = $state<'publish' | 'close' | 'archive' | null>(null);

	let title = $state('');
	let description = $state('');
	let requirements = $state('');
	let responsibilities = $state('');
	let employmentType = $state('FULL_TIME');
	let location = $state('');
	let countryCode = $state('');
	let remoteAllowed = $state(false);
	let salaryCurrency = $state('');
	let salaryMin = $state<number | null>(null);
	let salaryMax = $state<number | null>(null);
	let salaryPeriod = $state('');
	let expiresAt = $state('');
	let selectedSkills = $state<JobSkillEntry[]>([]);

	const jobFormId = 'employer-job-edit-form';
	const jobId = $derived($page.params.jobId ?? '');

	const jobStatus = $derived.by(() => job?.status ?? null);
	const isDraft = $derived.by(() => jobStatus === 'DRAFT');
	const isPublished = $derived(jobStatus === 'PUBLISHED');
	const isClosed = $derived(jobStatus === 'CLOSED');
	const lifecycleDialog = $derived.by(() => {
		switch (pendingLifecycleAction) {
			case 'publish':
				return {
					title: 'Publish this job?',
					description:
						'Publishing makes this job available for matching and candidate discovery. You can still edit it after publishing.',
					confirmLabel: 'Publish job',
					confirmColor: 'brand' as const
				};
			case 'close':
				return {
					title: 'Close this job?',
					description:
						'Closing removes this job from active hiring while keeping its history. Use this when the role is no longer open.',
					confirmLabel: 'Close job',
					confirmColor: 'danger' as const
				};
			case 'archive':
				return {
					title: 'Archive this job?',
					description:
						'Archiving hides this job from the active workspace. This is best for old drafts or closed roles you no longer need to manage.',
					confirmLabel: 'Archive job',
					confirmColor: 'danger' as const
				};
			default:
				return null;
		}
	});

	$effect(() => {
		if (!jobId) return;
		loadJob();
	});

	function setFormState(data: JobDetailResponse) {
		job = data;
		title = data.title;
		description = data.description;
		requirements = data.requirements ?? '';
		responsibilities = data.responsibilities ?? '';
		employmentType = data.employmentType;
		location = data.location ?? '';
		countryCode = data.countryCode ?? '';
		remoteAllowed = data.remoteAllowed;
		salaryCurrency = data.salaryCurrency ?? '';
		salaryMin = data.salaryMin;
		salaryMax = data.salaryMax;
		salaryPeriod = data.salaryPeriod ?? '';
		expiresAt = data.expiresAt ?? '';
		selectedSkills = data.skills.map((skill) => ({
			skillId: skill.skillId,
			name: skill.skillName,
			requirementLevel: skill.requirementLevel as JobSkillRequirementLevel
		}));
	}

	async function loadJob() {
		loading = true;
		error = null;

		try {
			setFormState(await readJobDetail(jobId));
		} catch (e: unknown) {
			error = getFrontendErrorMessage(e, 'Failed to load job.');
		} finally {
			loading = false;
		}
	}

	async function handleUpdate(event: SubmitEvent) {
		event.preventDefault();
		formError = null;

		if (!job) return;
		if (!title.trim()) {
			formError = 'Title is required.';
			return;
		}
		if (!description.trim()) {
			formError = 'Description is required.';
			return;
		}

		submitting = true;

		try {
			job = await updateJob(jobId, {
				title: title.trim(),
				description: description.trim(),
				requirements: requirements.trim() || null,
				responsibilities: responsibilities.trim() || null,
				employmentType,
				location: location.trim() || null,
				countryCode: countryCode.trim().toUpperCase() || null,
				remoteAllowed,
				salaryCurrency: salaryCurrency.trim() || null,
				salaryMin,
				salaryMax,
				salaryPeriod: salaryPeriod || null,
				expiresAt: expiresAt || null,
				skills: selectedSkills.map(toJobSkillRequest)
			});
			toast.success('Job updated', {
				message: 'Your changes were saved.',
				dedupeKey: `job:${jobId}:updated`
			});
		} catch (e: unknown) {
			toast.fromError(e, 'Failed to update job.', {
				dedupeKey: `job:${jobId}:update-error`
			});
		} finally {
			submitting = false;
		}
	}

	async function handlePublish() {
		if (!job) return;
		submitting = true;
		formError = null;

		try {
			job = await publishJob(jobId);
			toast.success('Job published', {
				message: 'This job is now available for matching.',
				dedupeKey: `job:${jobId}:published`
			});
			pendingLifecycleAction = null;
		} catch (e: unknown) {
			toast.fromError(e, 'Failed to publish job.', {
				dedupeKey: `job:${jobId}:publish-error`
			});
			pendingLifecycleAction = null;
		} finally {
			submitting = false;
		}
	}

	async function handleClose() {
		if (!job) return;
		submitting = true;
		formError = null;

		try {
			job = await closeJob(jobId);
			toast.success('Job closed', {
				message: 'This job was removed from active hiring.',
				dedupeKey: `job:${jobId}:closed`
			});
			pendingLifecycleAction = null;
		} catch (e: unknown) {
			toast.fromError(e, 'Failed to close job.', {
				dedupeKey: `job:${jobId}:close-error`
			});
			pendingLifecycleAction = null;
		} finally {
			submitting = false;
		}
	}

	async function handleArchive() {
		if (!job) return;
		submitting = true;
		formError = null;

		try {
			job = await archiveJob(jobId);
			toast.success('Job archived', {
				message: 'This job was hidden from the active workspace.',
				dedupeKey: `job:${jobId}:archived`
			});
			pendingLifecycleAction = null;
			goto('/employer/jobs');
		} catch (e: unknown) {
			toast.fromError(e, 'Failed to archive job.', {
				dedupeKey: `job:${jobId}:archive-error`
			});
			pendingLifecycleAction = null;
		} finally {
			submitting = false;
		}
	}

	const handleLifecycleConfirm = () => {
		switch (pendingLifecycleAction) {
			case 'publish':
				handlePublish();
				break;
			case 'close':
				handleClose();
				break;
			case 'archive':
				handleArchive();
				break;
		}
	};
</script>

<svelte:head>
	<title>{job ? `${job.title} | Job` : 'Job'} | Employer workspace | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto max-w-3xl">
	{#if loading}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-app-text-muted">Loading job details...</p>
		</Surface>
	{:else if error}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-rose-600">{error}</p>
			<a href="/employer/jobs" class="mt-4 inline-block text-sm text-brand-primary hover:underline">
				&lt;- Back to jobs
			</a>
		</Surface>
	{:else if job}
		<div class="mb-6 flex items-center justify-between">
			<div>
				<a href="/employer/jobs" class="text-sm text-brand-primary hover:underline">&lt;- Back to jobs</a>
				<h1 class="mt-1 text-2xl font-semibold tracking-tight text-app-text">
					{job.title}
				</h1>
				<p class="text-sm text-app-text-muted">{job.company.companyName}</p>
			</div>
			<span
				class="inline-flex shrink-0 items-center rounded-full px-3 py-1 text-sm font-medium {isDraft
					? 'bg-amber-100 text-amber-800'
					: isPublished
						? 'bg-emerald-100 text-emerald-800'
						: isClosed
							? 'bg-slate-100 text-slate-600'
							: 'bg-rose-100 text-rose-700'}"
			>
				{job.status}
			</span>
		</div>

		{#if formError}
			<Surface tone="default" className="mb-4 border-rose-200 bg-rose-50 p-4">
				<p class="text-sm text-rose-700">{formError}</p>
			</Surface>
		{/if}

		<div class="mb-6">
			<JobActionRow
				allowedActions={job.allowedActions}
				loading={submitting}
				formId={jobFormId}
				align="left"
				onPublish={() => (pendingLifecycleAction = 'publish')}
				onClose={() => (pendingLifecycleAction = 'close')}
				onArchive={() => (pendingLifecycleAction = 'archive')}
			/>
		</div>

		<form id={jobFormId} onsubmit={handleUpdate} class="space-y-6">
			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Basics</h2>
				<div class="space-y-4">
					<div>
						<label for="title" class="mb-1 block text-sm font-medium text-app-text">Title</label>
						<input
							id="title"
							type="text"
							bind:value={title}
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>
					<div>
						<label for="employmentType" class="mb-1 block text-sm font-medium text-app-text">
							Employment type
						</label>
						<Select
							id="employmentType"
							value={employmentType}
							options={jobEmploymentTypeOptions}
							onChange={(value) => (employmentType = value)}
						/>
					</div>
				</div>
			</Surface>

			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Description</h2>
				<div class="space-y-4">
					<div>
						<label for="description" class="mb-1 block text-sm font-medium text-app-text">
							Description
						</label>
						<RichTextarea
							id="description"
							value={description}
							placeholder="Brief description of the role..."
							maxLength={4000}
							toolbarHint="Describe the role with concise emphasis and lists."
							minHeightClass="min-h-40"
							onChange={(value) => (description = value)}
						/>
					</div>
					<div>
						<label for="requirements" class="mb-1 block text-sm font-medium text-app-text">
							Requirements
						</label>
						<RichTextarea
							id="requirements"
							value={requirements}
							placeholder="What skills and experience are required?"
							maxLength={3000}
							toolbarHint="List must-haves and nice-to-haves clearly."
							minHeightClass="min-h-32"
							onChange={(value) => (requirements = value)}
						/>
					</div>
					<div>
						<label for="responsibilities" class="mb-1 block text-sm font-medium text-app-text">
							Responsibilities
						</label>
						<RichTextarea
							id="responsibilities"
							value={responsibilities}
							placeholder="What will the candidate be doing?"
							maxLength={3000}
							toolbarHint="Use short bullets for recurring work and ownership."
							minHeightClass="min-h-32"
							onChange={(value) => (responsibilities = value)}
						/>
					</div>
				</div>
			</Surface>

			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Skills</h2>
				<JobSkillEditor skills={selectedSkills} onChange={(skills) => (selectedSkills = skills)} />
			</Surface>

			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Location & Remote</h2>
				<div class="space-y-4">
					<div>
						<label for="location" class="mb-1 block text-sm font-medium text-app-text">Location</label>
						<input
							id="location"
							type="text"
							bind:value={location}
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>
					<div class="flex items-center gap-2">
						<input
							id="remoteAllowed"
							type="checkbox"
							bind:checked={remoteAllowed}
							class="h-4 w-4 rounded border-app-border-soft text-brand-primary focus:ring-brand-accent"
						/>
						<label for="remoteAllowed" class="text-sm text-app-text">Remote allowed</label>
					</div>
				</div>
			</Surface>

			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Compensation</h2>
				<div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
					<div>
						<label for="salaryCurrency" class="mb-1 block text-sm font-medium text-app-text">
							Currency
						</label>
						<input
							id="salaryCurrency"
							type="text"
							bind:value={salaryCurrency}
							placeholder="EUR"
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>
					<div>
						<label for="salaryMin" class="mb-1 block text-sm font-medium text-app-text">Min</label>
						<input
							id="salaryMin"
							type="number"
							bind:value={salaryMin}
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>
					<div>
						<label for="salaryMax" class="mb-1 block text-sm font-medium text-app-text">Max</label>
						<input
							id="salaryMax"
							type="number"
							bind:value={salaryMax}
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>
				</div>
			</Surface>

			<JobActionRow
				allowedActions={job.allowedActions}
				loading={submitting}
				formId={jobFormId}
				align="right"
				onPublish={() => (pendingLifecycleAction = 'publish')}
				onClose={() => (pendingLifecycleAction = 'close')}
				onArchive={() => (pendingLifecycleAction = 'archive')}
			/>
		</form>
	{/if}
</div>

{#if lifecycleDialog}
	<ConfirmDialog
		open={pendingLifecycleAction !== null}
		title={lifecycleDialog.title}
		description={lifecycleDialog.description}
		confirmLabel={lifecycleDialog.confirmLabel}
		confirmColor={lifecycleDialog.confirmColor}
		loading={submitting}
		onConfirm={handleLifecycleConfirm}
		onCancel={() => (pendingLifecycleAction = null)}
	/>
{/if}
