<script lang="ts">
	import type { JobSummaryResponse } from '$api/employer-jobs';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import Surface from '$ui/Surface.svelte';

	interface Props {
		job: JobSummaryResponse;
	}

	let { job }: Props = $props();

	const statusBadge = $derived.by(() => {
		switch (job.status) {
			case 'DRAFT':
				return { label: 'Draft', className: 'bg-amber-100 text-amber-800' };
			case 'PUBLISHED':
				return { label: 'Published', className: 'bg-emerald-100 text-emerald-800' };
			case 'CLOSED':
				return { label: 'Closed', className: 'bg-slate-100 text-slate-600' };
			case 'ARCHIVED':
				return { label: 'Archived', className: 'bg-rose-100 text-rose-700' };
			default:
				return { label: job.status, className: 'bg-slate-100 text-slate-600' };
		}
	});

	const nextAction = $derived.by(() => {
		if (job.canEdit) return { href: `/employer/jobs/${job.jobId}`, label: 'Edit' };
		return { href: `/employer/jobs/${job.jobId}`, label: 'View' };
	});

	const locationLabel = $derived(job.remoteAllowed && !job.location ? 'Remote' : job.location ?? '-');
</script>

<Surface tone="default" className="p-5">
	<div class="flex items-start justify-between gap-4">
		<div class="min-w-0 flex-1">
			<div class="flex items-center gap-3">
				<h3 class="truncate text-lg font-semibold text-app-text">{job.title}</h3>
				<span
					class="inline-flex shrink-0 items-center rounded-full px-2.5 py-0.5 text-xs font-medium {statusBadge.className}"
				>
					{statusBadge.label}
				</span>
			</div>

			<p class="mt-1 text-sm text-app-text-muted">{job.companyName}</p>

			<div class="mt-2 flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-app-text-muted">
				<span>{job.employmentType.replace('_', ' ')}</span>
				<span>{locationLabel}</span>
				{#if job.remoteAllowed}
					<span class="text-sky-600">Remote OK</span>
				{/if}
			</div>

			{#if job.requiredSkillNames.length > 0}
				<div class="mt-2 flex flex-wrap gap-1.5">
					{#each job.requiredSkillNames.slice(0, 4) as skillName (skillName)}
						<span
							class="inline-flex items-center rounded-full bg-sky-50 px-2 py-0.5 text-xs font-medium text-sky-700"
						>
							{skillName}
						</span>
					{/each}
					{#if job.requiredSkillNames.length > 4}
						<span class="text-xs text-app-text-muted">+{job.requiredSkillNames.length - 4} more</span>
					{/if}
				</div>
			{/if}

			<div class="mt-2 text-xs text-app-text-muted">
				Updated {new Date(job.updatedAt).toLocaleDateString()}
				{#if job.publishedAt}
					/ Published {new Date(job.publishedAt).toLocaleDateString()}
				{/if}
			</div>
		</div>

		<div class="shrink-0">
			<ButtonLink
				href={nextAction.href}
				color={UiColor.Brand}
				variant={ActionVariant.Outline}
				size="small"
			>
				{nextAction.label}
			</ButtonLink>
		</div>
	</div>
</Surface>
