<script lang="ts">
	import { page } from '$app/state';
	import IconArrowLeft from '@tabler/icons-svelte/icons/arrow-left';
	import IconBriefcase from '@tabler/icons-svelte/icons/briefcase';
	import IconFileCv from '@tabler/icons-svelte/icons/file-cv';
	import IconMapPin from '@tabler/icons-svelte/icons/map-pin';
	import IconShieldLock from '@tabler/icons-svelte/icons/shield-lock';

	import {
		readJobCandidate,
		type CandidateDetailResponse,
		type CandidatePreviousRoleResponse
	} from '$api/matching';
	import { getFrontendErrorMessage } from '$api/problem';
	import { appConfig } from '$config/app';
	import { t } from '$i18n/messages';
	import CandidateManagementActions from '$ui/employer/candidates/CandidateManagementActions.svelte';
	import CandidateActivityTimeline from '$ui/employer/candidates/CandidateActivityTimeline.svelte';
	import CandidateAssignmentPanel from '$ui/employer/candidates/CandidateAssignmentPanel.svelte';
	import CandidateInvitationPanel from '$ui/employer/candidates/CandidateInvitationPanel.svelte';
	import CandidateNotesPanel from '$ui/employer/candidates/CandidateNotesPanel.svelte';
	import CandidateStatusPanel from '$ui/employer/candidates/CandidateStatusPanel.svelte';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import LoadingState from '$ui/generic/LoadingState.svelte';
	import RichTextareaDisplay from '$ui/generic/RichTextareaDisplay.svelte';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Surface from '$ui/Surface.svelte';

	let detail = $state<CandidateDetailResponse | null>(null);
	let loading = $state(true);
	let error = $state<string | null>(null);

	const candidateUserId = $derived(page.params.candidateUserId);
	const jobId = $derived(page.url.searchParams.get('jobId') ?? '');
	const backHref = $derived(jobId ? `/employer/search?jobId=${encodeURIComponent(jobId)}` : '/employer/search');

	$effect(() => {
		void loadCandidate();
	});

	async function loadCandidate() {
		if (!jobId) {
			loading = false;
			error = t('detail.needsJobContext');
			return;
		}
		if (!candidateUserId) {
			loading = false;
			error = t('detail.missingCandidateId');
			return;
		}

		loading = true;
		error = null;

		try {
			detail = await readJobCandidate(jobId, candidateUserId);
		} catch (caught) {
			error = getFrontendErrorMessage(caught, t('detail.unableToLoad'));
		} finally {
			loading = false;
		}
	}

	function setSaved(saved: boolean) {
		if (!detail) return;
		detail = {
			...detail,
			candidate: {
				...detail.candidate,
				saved
			}
		};
	}

	const formatStatus = (value: string) =>
		t(`candidate.availability.${value}`);

	const formatEmploymentType = (value: string) =>
		t(`job.employmentType.${value}`);

	const locationLabel = (candidate: CandidateDetailResponse['candidate']) =>
		[candidate.city, candidate.countryCode].filter(Boolean).join(', ') || t('search.locationNotListed');

	const roleDates = (role: CandidatePreviousRoleResponse) =>
		`${role.startDate} - ${role.endDate ?? t('common.current')}`;
</script>

<svelte:head>
	<title>{t('detail.pageTitle')} | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto grid max-w-6xl gap-6">
	<ButtonLink href={backHref} color={UiColor.Neutral} variant={ActionVariant.Ghost} className="w-fit">
		<IconArrowLeft class="size-4" />
		{t('detail.backToSearch')}
	</ButtonLink>

	{#if loading}
		<Surface tone="default" className="p-8">
			<LoadingState
				title={t('detail.loading')}
				message={t('detail.buildingView')}
			/>
		</Surface>
	{:else if error}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-rose-700">{error}</p>
		</Surface>
	{:else if detail}
		<div class="grid gap-6">
			<Surface tone="hero" className="p-6">
				<div class="grid gap-5 lg:grid-cols-[minmax(0,1fr)_auto] lg:items-start">
					<div class="min-w-0">
						<div class="flex flex-wrap items-center gap-3">
							<div class="flex size-14 shrink-0 items-center justify-center rounded-full bg-brand-primary text-xl font-semibold text-white">
								{detail.candidate.identityMode === 'ANONYMOUS' ? '?' : detail.candidate.displayLabel.slice(0, 1)}
							</div>
							<div class="min-w-0">
								<p class="truncate text-3xl font-semibold tracking-tight text-app-text">
									{detail.candidate.displayLabel}
								</p>
								<p class="mt-1 text-base text-app-text-muted">
									{detail.candidate.headline ?? detail.candidate.primaryRoleTitle ?? t('search.roleFocusNotListed')}
								</p>
							</div>
						</div>
						<div class="mt-5 flex flex-wrap gap-2 text-sm text-app-text-muted">
							<span class="inline-flex items-center gap-1 rounded-full bg-white/70 px-3 py-1">
								<IconMapPin class="size-4" />
								{locationLabel(detail.candidate)}
							</span>
							<span class="inline-flex items-center gap-1 rounded-full bg-white/70 px-3 py-1">
								<IconBriefcase class="size-4" />
								{t('candidateCard.years', { years: detail.candidate.yearsOfExperience ?? 0 })}
							</span>
							<span class="rounded-full bg-white/70 px-3 py-1">
								{formatStatus(detail.candidate.availabilityStatus)}
							</span>
							<span class="rounded-full bg-emerald-50 px-3 py-1 font-semibold text-emerald-700">
								{detail.candidate.relevanceScore}% {t('candidateCard.match')}
							</span>
						</div>
					</div>

					<CandidateManagementActions
						candidate={detail.candidate}
						{jobId}
						onSavedChange={setSaved}
					/>
				</div>
			</Surface>

			<div class="grid gap-6 lg:grid-cols-[minmax(0,1fr)_20rem]">
				<div class="grid gap-6">
					<Surface tone="default" className="p-6">
						<h2 class="text-xl font-semibold text-app-text">{t('detail.summary')}</h2>
						<div class="mt-3 text-base leading-7 text-app-text-muted">
							<RichTextareaDisplay value={detail.summary ?? t('detail.noSummary')} />
						</div>
					</Surface>

					<Surface tone="default" className="p-6">
						<h2 class="text-xl font-semibold text-app-text">{t('detail.previousRoles')}</h2>
						<div class="mt-4 grid gap-4">
							{#each detail.previousRoles as role (role.startDate + role.jobTitle)}

								<div class="rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/70 p-4">
									<div class="flex flex-wrap items-start justify-between gap-3">
										<div>
											<p class="text-base font-semibold text-app-text">{role.jobTitle}</p>
											<p class="mt-1 text-sm text-app-text-muted">
												{role.companyName ?? t('detail.companyHidden')} - {roleDates(role)}
											</p>
										</div>
										<span class="rounded-full bg-sky-50 px-2.5 py-1 text-xs font-medium text-brand-primary">
											{formatEmploymentType(role.employmentType)}
										</span>
									</div>
									{#if role.description}
										<p class="mt-3 text-sm leading-6 text-app-text-muted">{role.description}</p>
									{/if}
									{#if role.skills.length > 0}
										<div class="mt-3 flex flex-wrap gap-2">
											{#each role.skills as skill (skill.name)}

												<span class="rounded-full bg-white px-2.5 py-1 text-xs font-medium text-app-text-muted">
													{skill.name}
												</span>
											{/each}
										</div>
									{/if}
								</div>
							{/each}
						</div>
					</Surface>
				</div>

				<div class="grid h-fit gap-6">
					<Surface tone="default" className="p-5">
						<h2 class="text-lg font-semibold text-app-text">{t('detail.scoreExplanation')}</h2>
						<div class="mt-3 grid gap-2">
							{#each detail.candidate.scoreFactors as factor (factor)}

								<span class="rounded-[var(--app-radius-md)] bg-emerald-50 px-3 py-2 text-sm font-medium text-emerald-700">
									{factor}
								</span>
							{/each}
						</div>
					</Surface>

					<Surface tone="default" className="p-5">
						<h2 class="text-lg font-semibold text-app-text">{t('detail.skills')}</h2>
						<div class="mt-3 flex flex-wrap gap-2">
							{#each detail.skills as skill (skill.name)}

								<span class="rounded-full bg-sky-50 px-2.5 py-1 text-xs font-medium text-brand-primary">
									{skill.name}
								</span>
							{/each}
						</div>
					</Surface>

					<Surface tone="default" className="p-5">
						<h2 class="text-lg font-semibold text-app-text">{t('detail.access')}</h2>
						<div class="mt-3 grid gap-3 text-sm leading-6 text-app-text-muted">
							<p class="flex gap-2">
								<IconShieldLock class="mt-0.5 size-4 shrink-0 text-brand-primary" />
								{detail.candidate.identityMode === 'ANONYMOUS'
									? t('detail.identityAnonymous')
									: t('detail.identityVisible')}
							</p>
							<p class="flex gap-2">
								<IconFileCv class="mt-0.5 size-4 shrink-0 text-brand-primary" />
								{detail.hasCv
									? t('detail.cvAvailable')
									: t('detail.noCv')}
							</p>
						</div>
					</Surface>
				</div>

			{#if jobId && candidateUserId}
				<div class="grid gap-6 lg:col-span-2">
					<CandidateStatusPanel {jobId} {candidateUserId} />
					<CandidateActivityTimeline {jobId} {candidateUserId} />
					<CandidateAssignmentPanel {jobId} {candidateUserId} />
					<CandidateInvitationPanel {jobId} {candidateUserId} />
					<CandidateNotesPanel {jobId} {candidateUserId} />
				</div>
			{/if}
			</div>
		</div>
	{/if}
</div>
