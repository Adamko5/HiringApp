<script lang="ts">
	import { appConfig } from '$config/app';
	import { readJobWorkspace, createJob, type JobWorkspaceResponse } from '$api/employer-jobs';
	import { getFrontendErrorMessage } from '$api/problem';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Button from '$ui/generic/Button.svelte';
	import RichTextarea from '$ui/generic/RichTextarea.svelte';
	import Select from '$ui/generic/Select.svelte';
	import Surface from '$ui/Surface.svelte';
	import { jobEmploymentTypeOptions, salaryPeriodOptions } from '$ui/employer/jobs/job-form-options';
	import JobSkillEditor from '$ui/employer/jobs/JobSkillEditor.svelte';
	import { toJobSkillRequest, type JobSkillEntry } from '$ui/employer/jobs/job-skill-editor';
	import { toast } from '$ui/generic/toast/toast';
	import { goto } from '$app/navigation';

	let workspace: JobWorkspaceResponse | null = $state(null);
	let loading = $state(true);
	let submitting = $state(false);
	let error = $state<string | null>(null);

	// Form state
	let companyId = $state('');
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

	let formError = $state<string | null>(null);

	$effect(() => {
		readJobWorkspace()
			.then((data) => {
				workspace = data;
				loading = false;
				// Default to first company the employer can create jobs for
				const createable = data.companies.find((c: { canCreate: boolean }) => c.canCreate);
				if (createable) {
					companyId = createable.companyId;
				}
			})
			.catch((e) => {
				error = getFrontendErrorMessage(e, 'Failed to load workspace.');
				loading = false;
			});
	});

	const hasCreateAccess = $derived.by(() =>
		workspace?.companies?.some((c: { canCreate: boolean }) => c.canCreate) ?? false
	);
	const createableCompanyOptions = $derived.by(() => {
		const currentWorkspace = workspace;
		return currentWorkspace
			? currentWorkspace.companies
			.filter((company) => company.canCreate)
			.map((company) => ({
				value: company.companyId,
				label: company.companyName,
				description: company.verificationStatus
			}))
			: [];
	});

	async function handleSubmit(event: SubmitEvent) {
		event.preventDefault();
		formError = null;

		if (!title.trim()) {
			formError = 'Title is required.';
			return;
		}
		if (!description.trim()) {
			formError = 'Description is required.';
			return;
		}
		if (!employmentType) {
			formError = 'Employment type is required.';
			return;
		}

		submitting = true;
		try {
			const result = await createJob({
				companyId,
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
			toast.success('Draft created', {
				message: 'Your job draft is ready to edit.',
				dedupeKey: `job:${result.jobId}:created`
			});
			goto(`/employer/jobs/${result.jobId}`);
		} catch (e: unknown) {
			toast.fromError(e, 'Failed to create job.', {
				dedupeKey: 'job:create-error'
			});
		} finally {
			submitting = false;
		}
	}
</script>

<svelte:head>
	<title>Create job | Employer workspace | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto max-w-3xl">
	<div class="mb-6">
		<h1 class="text-2xl font-semibold tracking-tight text-app-text">Create job</h1>
		<p class="mt-1 text-sm text-app-text-muted">Define a new role for your company</p>
	</div>

	{#if loading}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-app-text-muted">Loading...</p>
		</Surface>
	{:else if error}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-rose-600">{error}</p>
		</Surface>
	{:else if !hasCreateAccess}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-app-text-muted">You do not have permission to create jobs.</p>
		</Surface>
	{:else}
		<form onsubmit={handleSubmit} class="space-y-6">
			<!-- Basics -->
			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Basics</h2>

				<div class="space-y-4">
					<div>
						<label for="title" class="mb-1 block text-sm font-medium text-app-text">Title *</label>
						<input
							id="title"
							type="text"
							bind:value={title}
							placeholder="e.g. Senior Frontend Engineer"
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
							required
						/>
					</div>

					<div>
						<label for="employmentType" class="mb-1 block text-sm font-medium text-app-text"
							>Employment type *</label
						>
						<Select
							id="employmentType"
							value={employmentType}
							options={jobEmploymentTypeOptions}
							onChange={(value) => (employmentType = value)}
						/>
					</div>

					{#if workspace && workspace.companies.length > 1}
						<div>
							<label for="company" class="mb-1 block text-sm font-medium text-app-text">Company</label>
							<Select
								id="company"
								value={companyId}
								options={createableCompanyOptions}
								onChange={(value) => (companyId = value)}
							/>
						</div>
					{/if}
				</div>
			</Surface>

			<!-- Role description -->
			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Role description</h2>

				<div class="space-y-4">
					<div>
						<label for="description" class="mb-1 block text-sm font-medium text-app-text"
							>Description *</label
						>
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
						<label for="requirements" class="mb-1 block text-sm font-medium text-app-text"
							>Requirements</label
						>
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
						<label for="responsibilities" class="mb-1 block text-sm font-medium text-app-text"
							>Responsibilities</label
						>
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

			<!-- Skills -->
			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Skills</h2>
				<JobSkillEditor skills={selectedSkills} onChange={(skills) => (selectedSkills = skills)} />
			</Surface>

			<!-- Location -->
			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Location</h2>

				<div class="space-y-4">
					<div>
						<label for="location" class="mb-1 block text-sm font-medium text-app-text"
							>Location</label
						>
						<input
							id="location"
							type="text"
							bind:value={location}
							placeholder="e.g. Bratislava, Slovakia"
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>

					<div class="flex items-center gap-6">
						<div class="flex-1">
							<label for="countryCode" class="mb-1 block text-sm font-medium text-app-text"
								>Country code</label
							>
							<input
								id="countryCode"
								type="text"
								bind:value={countryCode}
								placeholder="e.g. SK"
								maxlength={2}
								class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
							/>
						</div>
						<div class="flex items-center gap-2 pt-5">
							<input
								id="remoteAllowed"
								type="checkbox"
								bind:checked={remoteAllowed}
								class="h-4 w-4 rounded border-app-border-soft text-brand-primary focus:ring-brand-accent"
							/>
							<label for="remoteAllowed" class="text-sm text-app-text">Remote allowed</label>
						</div>
					</div>
				</div>
			</Surface>

			<!-- Compensation -->
			<Surface tone="default" className="p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">Compensation</h2>

				<div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
					<div>
						<label for="salaryCurrency" class="mb-1 block text-sm font-medium text-app-text"
							>Currency</label
						>
						<input
							id="salaryCurrency"
							type="text"
							bind:value={salaryCurrency}
							placeholder="e.g. EUR, USD"
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>

					<div>
						<label for="salaryMin" class="mb-1 block text-sm font-medium text-app-text">Min</label>
						<input
							id="salaryMin"
							type="number"
							bind:value={salaryMin}
							placeholder="40000"
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>

					<div>
						<label for="salaryMax" class="mb-1 block text-sm font-medium text-app-text">Max</label>
						<input
							id="salaryMax"
							type="number"
							bind:value={salaryMax}
							placeholder="80000"
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>
				</div>

				<div class="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2">
					<div>
						<label for="salaryPeriod" class="mb-1 block text-sm font-medium text-app-text"
							>Period</label
						>
						<Select
							id="salaryPeriod"
							value={salaryPeriod}
							options={salaryPeriodOptions}
							onChange={(value) => (salaryPeriod = value)}
						/>
					</div>

					<div>
						<label for="expiresAt" class="mb-1 block text-sm font-medium text-app-text"
							>Expires at</label
						>
						<input
							id="expiresAt"
							type="date"
							bind:value={expiresAt}
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>
				</div>
			</Surface>

			<!-- Errors & actions -->
			{#if formError}
				<Surface tone="default" className="border-rose-200 bg-rose-50 p-4">
					<p class="text-sm text-rose-700">{formError}</p>
				</Surface>
			{/if}

			<div class="flex items-center justify-end gap-3">
				<a
					href="/employer/jobs"
					class="rounded-lg px-4 py-2.5 text-sm font-medium text-app-text-muted hover:text-app-text"
				>
					Cancel
				</a>
				<Button
					color={UiColor.Brand}
					variant={ActionVariant.Solid}
					loading={submitting}
					type="submit"
				>
					Save as draft
				</Button>
			</div>
		</form>
	{/if}
</div>
