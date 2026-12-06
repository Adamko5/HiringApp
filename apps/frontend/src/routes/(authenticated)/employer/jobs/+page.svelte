<script lang="ts">
	import { appConfig } from '$config/app';
	import {
		readJobWorkspace,
		type JobWorkspaceResponse
	} from '$api/employer-jobs';
	import { getFrontendErrorMessage } from '$api/problem';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import Surface from '$ui/Surface.svelte';
	import JobState from '$ui/employer/jobs/JobState.svelte';
	import JobCard from '$ui/employer/jobs/JobCard.svelte';

	let workspace: JobWorkspaceResponse | null = $state(null);
	let loading = $state(true);
	let error = $state<string | null>(null);

	$effect(() => {
		readJobWorkspace()
			.then((data) => {
				workspace = data;
				loading = false;
			})
			.catch((e) => {
				error = getFrontendErrorMessage(e, 'Failed to load workspace.');
				loading = false;
			});
	});
</script>

<svelte:head>
	<title>Jobs | Employer workspace | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto max-w-4xl">
	<div class="mb-6 flex items-center justify-between">
		<div>
			<h1 class="text-2xl font-semibold tracking-tight text-app-text">Jobs</h1>
			<p class="mt-1 text-sm text-app-text-muted">Manage your job postings and draft new roles</p>
		</div>

		{#if workspace && workspace.companies.some((c) => c.canCreate)}
			<ButtonLink
				href="/employer/jobs/new"
				color={UiColor.Brand}
				variant={ActionVariant.Solid}
			>
				Create job
			</ButtonLink>
		{/if}
	</div>

	<JobState {workspace} {loading} {error} />

	{#if workspace && workspace.activeJobs.length > 0}
		<div class="mt-6 space-y-4">
			<h2 class="text-lg font-medium text-app-text">
				Active jobs
				<span class="ml-2 text-sm text-app-text-muted">({workspace.activeJobCount})</span>
			</h2>

			{#each workspace.activeJobs as job (job.jobId)}
				<JobCard {job} />
			{/each}
		</div>
	{:else if workspace && !loading && workspace.companies.some((c) => c.canCreate)}
		<Surface tone="subtle" className="mt-6 p-8 text-center">
			<p class="text-lg text-app-text-muted">No active jobs yet</p>
			<p class="mt-2 text-sm text-app-text-muted">Create your first job posting to get started.</p>
			{#if workspace.companies.some((c) => c.canCreate)}
				<div class="mt-4">
					<ButtonLink
						href="/employer/jobs/new"
						color={UiColor.Brand}
						variant={ActionVariant.Solid}
					>
						Create your first job
					</ButtonLink>
				</div>
			{/if}
		</Surface>
	{/if}
</div>
