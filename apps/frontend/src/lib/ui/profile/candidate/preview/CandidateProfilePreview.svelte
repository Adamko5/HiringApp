<script lang="ts">
	import type { CandidateProfileFormState } from '../editor';
	import { availabilityStatusOptions, profileVisibilityOptions } from '../editor';
	import { downloadCandidateFile } from '../uploads/upload';
	import RichTextareaDisplay from '$ui/generic/RichTextareaDisplay.svelte';

	interface Props {
		form: CandidateProfileFormState;
	}

	let { form }: Props = $props();

	let photoUrl = $state<string | null>(null);
	let loadedPhotoFileId = $state<string | null>(null);

	const availabilityLabel = $derived(
		availabilityStatusOptions.find((o) => o.value === form.availabilityStatus)?.label ??
			form.availabilityStatus
	);

	const visibilityLabel = $derived(
		profileVisibilityOptions.find((o) => o.value === form.profileVisibility)?.label ??
			form.profileVisibility
	);

	const locationText = $derived(
		[form.city, form.countryCode].filter(Boolean).join(', ') || 'Location not added yet'
	);

	const hasHeadline = $derived(form.headline.trim().length > 0);
	const hasSummary = $derived(form.summary.trim().length > 0);
	const hasSkills = $derived(form.skills.length > 0);

	const orderedRoles = $derived(
		[...form.previousRoles]
			.filter((r) => r.companyName.trim() || r.jobTitle.trim())
			.sort((a, b) => a.sortOrder - b.sortOrder)
	);
	const hasRoles = $derived(orderedRoles.length > 0);

	const formatExperience = $derived(
		form.yearsOfExperience.trim()
			? `${form.yearsOfExperience} year${form.yearsOfExperience !== '1' ? 's' : ''}`
			: null
	);

	const initials = $derived(
		form.fullName.trim()
			? form.fullName
					.trim()
					.split(/\s+/)
					.slice(0, 2)
					.map((part) => part[0].toUpperCase())
					.join('')
			: '?'
	);

	const revokePhotoUrl = () => {
		if (photoUrl) {
			URL.revokeObjectURL(photoUrl);
			photoUrl = null;
		}
	};

	const loadPhoto = async (fileId: string) => {
		try {
			const blob = await downloadCandidateFile(fileId);
			if (form.photoFileId !== fileId) {
				return;
			}

			revokePhotoUrl();
			photoUrl = URL.createObjectURL(blob);
			loadedPhotoFileId = fileId;
		} catch {
			if (form.photoFileId === fileId) {
				loadedPhotoFileId = fileId;
			}
		}
	};

	$effect(() => {
		if (!form.photoFileId) {
			loadedPhotoFileId = null;
			revokePhotoUrl();
			return;
		}

		if (loadedPhotoFileId === form.photoFileId) {
			return;
		}

		void loadPhoto(form.photoFileId);
	});

</script>

<div class="grid gap-4">
	<!-- Header -->
	<div class="flex items-start gap-4">
		{#if photoUrl}
			<img
				src={photoUrl}
				alt=""
				class="size-14 shrink-0 rounded-full border border-app-border-strong object-cover"
			/>
		{:else}
			<div
				class="flex size-14 shrink-0 items-center justify-center rounded-full bg-brand-primary/12 text-xl font-semibold tracking-tight text-brand-primary"
			>
				{initials}
			</div>
		{/if}

		<div class="min-w-0">
			<p class="text-lg font-semibold tracking-tight text-app-text">
				{form.fullName.trim() || 'Full name not set'}
			</p>
			{#if hasHeadline}
				<p class="mt-0.5 text-base text-app-text-muted">{form.headline.trim()}</p>
			{/if}
			<div class="mt-1.5 flex flex-wrap items-center gap-x-3 gap-y-1 text-base text-app-text-muted">
				<span class="truncate">{locationText}</span>
				{#if form.primaryRoleTitle.trim()}
					<span class="truncate">{form.primaryRoleTitle.trim()}</span>
				{/if}
				{#if formatExperience}
					<span class="truncate">{formatExperience}</span>
				{/if}
				<span
					class="inline-flex items-center gap-1 rounded-[var(--app-radius-pill)] bg-app-bg-subtle px-2 py-0.5 font-medium"
				>
					<span
						class="size-1.5 rounded-full {form.availabilityStatus === 'ACTIVELY_LOOKING'
							? 'bg-emerald-500'
							: form.availabilityStatus === 'OPEN_TO_OFFERS'
								? 'bg-amber-400'
								: 'bg-app-text-muted/40'}"
					></span>
					{availabilityLabel}
				</span>
			</div>
		</div>
	</div>

	<!-- Summary -->
	<div
		class="rounded-[var(--app-radius-md)] border {hasSummary ? 'border-app-border-strong bg-white/92' : 'border-dashed border-app-border-strong bg-white/60'} px-4 py-3"
	>
		<p class="mb-1.5 text-sm font-semibold tracking-[0.12em] text-app-text-muted uppercase">
			Professional summary
		</p>
		{#if hasSummary}
			<RichTextareaDisplay value={form.summary} />
		{:else}
			<p class="text-base italic text-app-text-muted/60">No professional summary added yet.</p>
		{/if}
	</div>

	<!-- Skills -->
	<div
		class="rounded-[var(--app-radius-md)] border {hasSkills ? 'border-app-border-strong bg-white/92' : 'border-dashed border-app-border-strong bg-white/60'} px-4 py-3"
	>
		<p class="mb-2 text-sm font-semibold tracking-[0.12em] text-app-text-muted uppercase">
			Skills{hasSkills ? ` (${form.skills.length})` : ''}
		</p>
		{#if hasSkills}
			<div class="flex flex-wrap gap-1.5">
				{#each form.skills as skill (skill.id)}
					<span
						class="inline-flex items-center rounded-[var(--app-radius-pill)] border border-brand-primary/15 bg-brand-accent/6 px-2.5 py-0.5 text-sm font-medium text-brand-secondary"
					>
						{skill.name}
					</span>
				{/each}
			</div>
		{:else}
			<p class="text-base italic text-app-text-muted/60">No skills selected yet.</p>
		{/if}
	</div>

	<!-- Previous roles -->
	<div
		class="rounded-[var(--app-radius-md)] border {hasRoles ? 'border-app-border-strong bg-white/92' : 'border-dashed border-app-border-strong bg-white/60'} px-4 py-3"
	>
		<p class="mb-2 text-sm font-semibold tracking-[0.12em] text-app-text-muted uppercase">
			Work history{hasRoles ? ` (${orderedRoles.length})` : ''}
		</p>
		{#if hasRoles}
			<div class="grid gap-3">
				{#each orderedRoles as role, index (role.id || 'new-' + index)}
					<div
						class="grid gap-1 {index > 0 ? 'border-t border-app-border-strong pt-3' : ''}"
					>
						<div class="flex items-start justify-between gap-3">
							<div class="min-w-0">
								<p class="text-base font-medium text-app-text">
									{role.jobTitle.trim() || 'Role title'}
									{#if role.companyName.trim()}
										<span class="font-normal text-app-text-muted">
											at {role.companyName.trim()}
										</span>
									{/if}
								</p>
								<p class="text-sm text-app-text-muted">
									{role.startDate || 'Start date'} - {role.endDate || 'Present'}
								</p>
							</div>
							{#if role.employmentType}
								<span
									class="shrink-0 rounded-[var(--app-radius-pill)] bg-app-bg-subtle px-2 py-0.5 text-sm text-app-text-muted"
								>
									{role.employmentType.replace(/_/g, ' ').toLowerCase()}
								</span>
							{/if}
						</div>
						{#if role.description?.trim()}
							<RichTextareaDisplay value={role.description} className="text-app-text-muted" />
						{/if}
						{#if role.skills.length > 0}
							<div class="mt-0.5 flex flex-wrap gap-1">
								{#each role.skills as skill (skill.id)}
									<span
										class="inline-flex items-center rounded-[var(--app-radius-pill)] bg-brand-accent/6 px-2 py-0.5 text-sm text-brand-secondary"
									>
										{skill.name}
									</span>
								{/each}
							</div>
						{/if}
					</div>
				{/each}
			</div>
		{:else}
			<p class="text-base italic text-app-text-muted/60">No work history added yet.</p>
		{/if}
	</div>

	<!-- Visibility summary -->
	<div class="rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/92 px-4 py-3">
		<p class="mb-1.5 text-sm font-semibold tracking-[0.12em] text-app-text-muted uppercase">
			Visibility
		</p>
		<div class="flex flex-wrap gap-2 text-base text-app-text-muted">
			<span class="rounded-[var(--app-radius-pill)] bg-app-bg-subtle px-2 py-0.5">
				{visibilityLabel}
			</span>
			<span class="rounded-[var(--app-radius-pill)] bg-app-bg-subtle px-2 py-0.5">
				{form.anonymous ? 'Anonymous' : 'Named profile'}
			</span>
			<span class="rounded-[var(--app-radius-pill)] bg-app-bg-subtle px-2 py-0.5">
				{form.discoverable ? 'Discoverable' : 'Hidden from search'}
			</span>
			<span class="rounded-[var(--app-radius-pill)] bg-app-bg-subtle px-2 py-0.5">
				{form.allowDirectMessages ? 'DMs open' : 'DMs closed'}
			</span>
		</div>
	</div>
</div>
