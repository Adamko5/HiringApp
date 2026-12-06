<script lang="ts">
	import { page } from '$app/state';
	import IconBriefcase from '@tabler/icons-svelte/icons/briefcase';
	import IconSearch from '@tabler/icons-svelte/icons/search';
	import IconUsers from '@tabler/icons-svelte/icons/users';
	import { untrack } from 'svelte';

	import {
		listJobCandidates,
		readEmployerDashboard,
		type CandidateCardResponse,
		type CandidateSearchResultPage,
		type EmployerDashboardResponse
	} from '$api/matching';
	import { getFrontendErrorMessage } from '$api/problem';
	import { appConfig } from '$config/app';
	import { t } from '$i18n/messages';
	import CandidateManagementActions from '$ui/employer/candidates/CandidateManagementActions.svelte';
	import Button from '$ui/generic/Button.svelte';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import LoadingState from '$ui/generic/LoadingState.svelte';
	import Select, { type SelectOption } from '$ui/generic/Select.svelte';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Surface from '$ui/Surface.svelte';

	let dashboard = $state<EmployerDashboardResponse | null>(null);
	let candidatePage = $state<CandidateSearchResultPage | null>(null);
	let loadingDashboard = $state(true);
	let loadingCandidates = $state(false);
	let dashboardError = $state<string | null>(null);
	let candidateError = $state<string | null>(null);

	let selectedJobId = $state('');
	let query = $state('');
	let availabilityStatus = $state('');
	let countryCode = $state('');
	let minimumYearsOfExperience = $state<number | null>(null);
	let savedOnly = $state(false);
	let candidateRequestSequence = 0;

	const availabilityOptions: SelectOption[] = [
		{ value: '', label: t('search.anyAvailability') },
		{ value: 'ACTIVELY_LOOKING', label: t('candidate.activelyLooking') },
		{ value: 'OPEN_TO_OFFERS', label: t('candidate.openToOffers') },
		{ value: 'NOT_LOOKING', label: t('candidate.notLooking') }
	];

	const jobOptions = $derived<SelectOption[]>(
		dashboard?.jobs.map((job) => ({
			value: job.jobId,
			label: job.title,
			description: job.remoteAllowed ? t('employer.locationLabel') : (job.location ?? job.countryCode ?? '')
		})) ?? []
	);

	const selectedJob = $derived(dashboard?.jobs.find((job) => job.jobId === selectedJobId) ?? null);
	const ready = $derived(
		dashboard?.discoveryAccessState === 'READY' && dashboard?.jobContextState === 'HAS_JOBS'
	);
	const savedInCurrentResults = $derived(
		candidatePage?.candidates.filter((candidate) => candidate.saved).length ?? 0
	);

	$effect(() => {
		loadDashboard();
	});

	$effect(() => {
		if (!ready || !selectedJobId) return;
		void untrack(() => loadCandidates(selectedJobId));
	});

	async function loadDashboard() {
		loadingDashboard = true;
		dashboardError = null;

		try {
			const data = await readEmployerDashboard();
			dashboard = data;
			const requestedJobId = page.url.searchParams.get('jobId');
			const requestedJob = data.jobs.find((job) => job.jobId === requestedJobId);
			selectedJobId = requestedJob?.jobId ?? data.defaultJobId ?? data.jobs[0]?.jobId ?? '';
		} catch (error) {
			dashboardError = getFrontendErrorMessage(error, t('employer.loadJobError'));
		} finally {
			loadingDashboard = false;
		}
	}

	async function loadCandidates(jobId = selectedJobId) {
		const requestSequence = ++candidateRequestSequence;
		loadingCandidates = true;
		candidateError = null;

		try {
			const page = await listJobCandidates(jobId, {
				query,
				availabilityStatus: availabilityStatus || undefined,
				countryCode: countryCode || undefined,
				minimumYearsOfExperience: minimumYearsOfExperience ?? undefined,
				savedOnly,
				limit: 48,
				offset: 0
			});
			if (requestSequence !== candidateRequestSequence || jobId !== selectedJobId) return;
			candidatePage = page;
		} catch (error) {
			if (requestSequence !== candidateRequestSequence || jobId !== selectedJobId) return;
			candidateError = getFrontendErrorMessage(error, t('employer.loadCandidatesError'));
		} finally {
			if (requestSequence === candidateRequestSequence) {
				loadingCandidates = false;
			}
		}
	}

	function setCandidateSaved(candidateUserId: string, saved: boolean) {
		const previousSaved = candidatePage?.candidates.find((candidate) => candidate.candidateUserId === candidateUserId)?.saved;
		if (candidatePage) {
			candidatePage = {
				...candidatePage,
				candidates: candidatePage.candidates.map((candidate) =>
					candidate.candidateUserId === candidateUserId ? { ...candidate, saved } : candidate
				)
			};
		}
		if (dashboard) {
			if (previousSaved !== saved) {
				dashboard = {
					...dashboard,
					savedCandidateCount: Math.max(0, dashboard.savedCandidateCount + (saved ? 1 : -1))
				};
			}
		}
	}

	const detailHref = (candidate: CandidateCardResponse) =>
		`/employer/candidates/${candidate.candidateUserId}?jobId=${encodeURIComponent(selectedJobId)}`;

	const locationLabel = (candidate: CandidateCardResponse) =>
		[candidate.city, candidate.countryCode].filter(Boolean).join(', ') || t('search.locationNotListed');

	const formatStatus = (value: string) =>
		t(`candidate.availability.${value}`);
</script>

<svelte:head>
	<title>{t('search.pageTitle')} | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto grid max-w-7xl gap-6">
	<div class="grid gap-4 lg:grid-cols-[minmax(0,1fr)_auto] lg:items-end">
		<div>
			<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary uppercase">
				{t('employer.searchCandidates')}
			</p>
			<h1 class="mt-2 text-3xl font-semibold tracking-tight text-app-text">
				{t('search.heading')}
			</h1>
			<p class="mt-2 max-w-3xl text-base leading-6 text-app-text-muted">
				{t('search.subtitle')}
			</p>
		</div>
		<ButtonLink href="/employer" color={UiColor.Brand} variant={ActionVariant.Outline}>
			{t('common.back')}
		</ButtonLink>
	</div>

	{#if loadingDashboard}
		<Surface tone="subtle" className="p-8">
			<LoadingState
				title={t('employer.loadingDashboard')}
				message={t('employer.preparingWorkspace')}
			/>
		</Surface>
	{:else if dashboardError}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-rose-700">{dashboardError}</p>
		</Surface>
	{:else if dashboard}
		<Surface tone="hero" className="p-5">
			<div class="grid gap-4 md:grid-cols-4">
				<div class="md:col-span-2">
					<p class="text-sm font-semibold tracking-[0.16em] text-brand-primary uppercase">
						{dashboard.company?.companyName ?? t('employer.needsSetup')}
					</p>
					<p class="mt-2 text-2xl font-semibold text-app-text">
						{ready ? selectedJob?.title : t('employer.needsSetup')}
					</p>
					<p class="mt-1 text-sm text-app-text-muted">
						{#if ready}
							{selectedJob?.remoteAllowed ? t('employer.locationLabel') : t('employer.locationFlexible')}
						{:else if dashboard.discoveryAccessState === 'NO_COMPANY'}
							{t('employer.noCompany')}
						{:else if dashboard.discoveryAccessState === 'VIEWER_ONLY'}
							{t('employer.viewerOnly')}
						{:else}
							{t('employer.publishJob')}
						{/if}
					</p>
				</div>
				<div class="rounded-[var(--app-radius-md)] border bg-white/70 p-4">
					<div class="flex items-center gap-2 text-brand-primary">
						<IconBriefcase class="size-5" />
						<span class="text-sm font-medium">{t('employer.publishedJobs')}</span>
					</div>
					<p class="mt-2 text-3xl font-semibold">{dashboard.jobs.length}</p>
				</div>
				<div class="rounded-[var(--app-radius-md)] border bg-white/70 p-4">
					<div class="flex items-center gap-2 text-brand-primary">
						<IconUsers class="size-5" />
						<span class="text-sm font-medium">{t('employer.discoverableCount')}</span>
					</div>
					<p class="mt-2 text-3xl font-semibold">
						{dashboard.totalDiscoverableCandidateCount ?? '-'}
					</p>
				</div>
			</div>
		</Surface>

		{#if !ready}
			<Surface tone="default" className="p-8 text-center">
				<p class="text-xl font-semibold text-app-text">
					{dashboard.jobContextState === 'NO_MANAGED_JOBS'
						? t('employer.noManagedJobs')
						: t('employer.searchNotAvailable')}
				</p>
				<p class="mx-auto mt-2 max-w-2xl text-base leading-6 text-app-text-muted">
					{t('employer.searchScoped')}
				</p>
				<div class="mt-5">
					<ButtonLink
						href={dashboard.discoveryAccessState === 'NO_COMPANY' ? '/employer/setup' : '/employer/jobs'}
						color={UiColor.Brand}
						variant={ActionVariant.Solid}
					>
						{dashboard.discoveryAccessState === 'NO_COMPANY'
							? t('employer.setupCompany')
							: t('employer.openJobWorkspace')}
					</ButtonLink>
				</div>
			</Surface>
		{:else}
			<div class="grid gap-6 xl:grid-cols-[19rem_minmax(0,1fr)]">
				<Surface tone="default" className="h-fit p-5">
					<div class="grid gap-4">
						<div>
							<label for="job-select" class="mb-1 block text-sm font-medium text-app-text">{t('employer.jobTitle')}</label>
							<Select id="job-select" value={selectedJobId} options={jobOptions} onChange={(value) => (selectedJobId = value)} />
						</div>
						<div>
							<label for="candidate-query" class="mb-1 block text-sm font-medium text-app-text">{t('common.search')}</label>
							<div class="relative">
								<IconSearch class="pointer-events-none absolute left-3 top-3 size-5 text-app-text-muted" />
								<input
									id="candidate-query"
									bind:value={query}
									placeholder={t('search.roleSkillSummary')}
									class="w-full rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/90 py-2.5 pl-10 pr-3 text-sm text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
									onkeydown={(event) => {
										if (event.key === 'Enter') void loadCandidates();
									}}
								/>
							</div>
						</div>
						<div>
							<label for="availability" class="mb-1 block text-sm font-medium text-app-text">{t('candidateCard.availability')}</label>
							<Select id="availability" value={availabilityStatus} options={availabilityOptions} onChange={(value) => (availabilityStatus = value)} />
						</div>
						<div class="grid grid-cols-2 gap-3">
							<div>
								<label for="country" class="mb-1 block text-sm font-medium text-app-text">{t('candidateCard.location')}</label>
								<input id="country" bind:value={countryCode} maxlength="2" placeholder={t('job.countryCodePlaceholder')} class="w-full rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm uppercase text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20" />
							</div>
							<div>
								<label for="experience" class="mb-1 block text-sm font-medium text-app-text">{t('search.minYears')}</label>
								<input id="experience" bind:value={minimumYearsOfExperience} min="0" type="number" class="w-full rounded-[var(--app-radius-md)] border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20" />
							</div>
						</div>
						<label class="flex items-center gap-2 text-sm font-medium text-app-text">
							<input type="checkbox" bind:checked={savedOnly} class="size-4 rounded border-app-border-soft text-brand-primary focus:ring-brand-accent" />
							{t('search.savedOnly')}
						</label>
						<Button color={UiColor.Brand} variant={ActionVariant.Solid} onclick={() => loadCandidates()}>
							{t('search.applyFilters')}
						</Button>
						<div class="border-t border-app-border-soft pt-4">
							<p class="text-lg font-semibold text-app-text">
								{t('search.results')}
								<span class="text-sm font-normal text-app-text-muted">({candidatePage?.total ?? 0})</span>
							</p>
							<p class="mt-1 text-sm text-app-text-muted">{t('search.savedInResults', { count: savedInCurrentResults })}</p>
						</div>
					</div>
				</Surface>

				<div class="grid gap-4">
					{#if loadingCandidates}
						<Surface tone="subtle" className="p-8">
							<LoadingState
								title={t('employer.scoringCandidates')}
								message={t('employer.comparingProfiles')}
							/>
						</Surface>
					{:else if candidateError}
						<Surface tone="subtle" className="p-8 text-center">
							<p class="text-lg text-rose-700">{candidateError}</p>
						</Surface>
					{:else if candidatePage && candidatePage.candidates.length === 0}
						<Surface tone="subtle" className="p-8 text-center">
							<p class="text-lg font-semibold text-app-text">{t('search.noResults')}</p>
							<p class="mt-1 text-sm text-app-text-muted">{t('search.noResultsHint')}</p>
						</Surface>
					{:else}
						{#each candidatePage?.candidates ?? [] as candidate (candidate.candidateUserId)}
							<Surface tone="default" className="p-5">
								<div class="flex gap-4">
									<div class="flex size-12 shrink-0 items-center justify-center rounded-full bg-brand-primary text-lg font-semibold text-white">
										{candidate.identityMode === 'ANONYMOUS' ? '?' : candidate.displayLabel.slice(0, 1)}
									</div>
									<div class="min-w-0 flex-1">
										<div class="flex flex-wrap items-start justify-between gap-3">
											<div class="min-w-0">
												<p class="truncate text-lg font-semibold text-app-text">{candidate.displayLabel}</p>
												<p class="text-sm text-app-text-muted">{candidate.primaryRoleTitle ?? candidate.headline ?? t('search.roleFocusNotListed')}</p>
											</div>
											<div class="rounded-[var(--app-radius-pill)] bg-emerald-50 px-3 py-1 text-sm font-semibold text-emerald-700">
												{candidate.relevanceScore}% {t('candidateCard.score')}
											</div>
										</div>
										<p class="mt-2 text-sm text-app-text-muted">
											{locationLabel(candidate)} &middot; {t('candidateCard.years', { years: candidate.yearsOfExperience ?? 0 })} &middot; {formatStatus(candidate.availabilityStatus)}
										</p>
										<div class="mt-3 flex flex-wrap gap-2">
											{#each candidate.topSkills as skill (skill.name)}
												<span class="rounded-full bg-sky-50 px-2.5 py-1 text-xs font-medium text-brand-primary">{skill.name}</span>
											{/each}
										</div>
										<div class="mt-3 flex flex-wrap gap-2 text-xs text-app-text-muted">
											{#each candidate.scoreFactors as factor (factor)}
												<span>{factor}</span>
											{/each}
										</div>
										<div class="mt-4">
											<CandidateManagementActions
												{candidate}
												jobId={selectedJobId}
												detailHref={detailHref(candidate)}
												compact
												onSavedChange={(saved) => setCandidateSaved(candidate.candidateUserId, saved)}
											/>
										</div>
									</div>
								</div>
							</Surface>
						{/each}
					{/if}
				</div>
			</div>
		{/if}
	{/if}
</div>
