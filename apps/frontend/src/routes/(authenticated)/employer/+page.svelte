<script lang="ts">
	import IconBriefcase from '@tabler/icons-svelte/icons/briefcase';
	import IconClipboardList from '@tabler/icons-svelte/icons/clipboard-list';
	import IconEdit from '@tabler/icons-svelte/icons/edit';
	import IconSearch from '@tabler/icons-svelte/icons/search';
	import IconSend from '@tabler/icons-svelte/icons/send';
	import IconUsers from '@tabler/icons-svelte/icons/users';

	import {
		readEmployerDashboard,
		type EmployerDashboardResponse,
		type MatchingJobSummaryResponse
	} from '$api/matching';
	import { getFrontendErrorMessage } from '$api/problem';
	import { appConfig } from '$config/app';
	import { t } from '$i18n/messages';
	import Button from '$ui/generic/Button.svelte';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import LoadingState from '$ui/generic/LoadingState.svelte';
	import Tooltip from '$ui/generic/Tooltip.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Surface from '$ui/Surface.svelte';

	let dashboard = $state<EmployerDashboardResponse | null>(null);
	let loadingDashboard = $state(true);
	let dashboardError = $state<string | null>(null);

	const ready = $derived(
		dashboard?.discoveryAccessState === 'READY' && dashboard?.jobContextState === 'HAS_JOBS'
	);
	const primaryJob = $derived(dashboard?.jobs[0] ?? null);

	$effect(() => {
		void loadDashboard();
	});

	async function loadDashboard() {
		loadingDashboard = true;
		dashboardError = null;

		try {
			dashboard = await readEmployerDashboard();
		} catch (error) {
			dashboardError = getFrontendErrorMessage(error, t('common.error'));
		} finally {
			loadingDashboard = false;
		}
	}

	const searchHref = (job: MatchingJobSummaryResponse) =>
		`/employer/search?jobId=${encodeURIComponent(job.jobId)}`;

	const manageHref = (job: MatchingJobSummaryResponse) => `/employer/jobs/${job.jobId}`;

	const locationLabel = (job: MatchingJobSummaryResponse) =>
		job.remoteAllowed
			? t('employer.locationLabel')
			: (job.location ?? job.countryCode ?? t('employer.locationFlexible'));

	const accessMessage = (state: string) => {
		if (state === 'NO_COMPANY') return t('employer.noCompany');
		if (state === 'VIEWER_ONLY') return t('employer.viewerOnly');
		return t('employer.publishJob');
	};

	const setupHref = $derived(dashboard?.discoveryAccessState === 'NO_COMPANY' ? '/employer/setup' : '/employer/jobs');
	const setupCtaLabel = $derived(
		dashboard?.discoveryAccessState === 'NO_COMPANY'
			? t('employer.setupCompany')
			: t('employer.openJobWorkspace')
	);
</script>

<svelte:head>
	<title>{t('employer.dashboard')} | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto grid max-w-7xl gap-6">
	<div class="grid gap-4 lg:grid-cols-[minmax(0,1fr)_auto] lg:items-end">
		<div>
			<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary uppercase">
				{t('employer.dashboard')}
			</p>
			<h1 class="mt-2 text-3xl font-semibold tracking-tight text-app-text">
				{t('employer.jobsNeedingAttention')}
			</h1>
			<p class="mt-2 max-w-3xl text-base leading-6 text-app-text-muted">
				{t('employer.dashboardSubtitle')}
			</p>
		</div>
		<div class="flex flex-wrap gap-2">
			<ButtonLink href="/employer/search" color={UiColor.Brand} variant={ActionVariant.Solid}>
				<IconSearch class="size-4" />
				{t('employer.searchCandidates')}
			</ButtonLink>
			<ButtonLink href="/employer/jobs" color={UiColor.Brand} variant={ActionVariant.Outline}>
				<IconBriefcase class="size-4" />
				{t('employer.manageJobs')}
			</ButtonLink>
			<ButtonLink href="/employer/company/manage" color={UiColor.Neutral} variant={ActionVariant.Outline}>
				<IconUsers class="size-4" />
				{t('company.manageTitle')}
			</ButtonLink>
		</div>
	</div>

	{#if loadingDashboard}
		<Surface tone="subtle" className="p-8">
			<LoadingState
				title={t('employer.loadingDashboard')}
				message={t('employer.collectingDashboard')}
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
						{dashboard.company?.companyName ?? t('common.loading')}
					</p>
					<p class="mt-2 text-2xl font-semibold text-app-text">
						{ready ? t('employer.ready') : t('employer.needsSetup')}
					</p>
					<p class="mt-1 text-sm text-app-text-muted">
						{#if ready}
							{primaryJob
								? t('employer.nextRole', { title: primaryJob.title })
								: t('employer.publishedReady')}
						{:else if dashboard.jobContextState === 'NO_MANAGED_JOBS'}
							{t('employer.publishJob')}
						{:else}
							{accessMessage(dashboard.discoveryAccessState)}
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
						<Tooltip content={t('tooltip.discoverable')} placement="bottom" />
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
					<ButtonLink href={setupHref} color={UiColor.Brand} variant={ActionVariant.Solid}>
						{setupCtaLabel}
					</ButtonLink>
				</div>
			</Surface>
		{:else}
			<div class="grid gap-6 lg:grid-cols-[minmax(0,1fr)_20rem]">
				<div class="grid gap-4">
					<div class="flex flex-wrap items-center justify-between gap-3">
						<div>
							<h2 class="text-xl font-semibold text-app-text">{t('employer.jobsNeedingAttention')}</h2>
							<p class="mt-1 text-sm text-app-text-muted">
								{t('employer.jobsSubtitle')}
							</p>
						</div>
						<ButtonLink href="/employer/jobs/new" color={UiColor.Brand} variant={ActionVariant.Outline}>
							{t('employer.createJob')}
						</ButtonLink>
					</div>

					{#each dashboard.jobs as job (job.jobId)}
						<Surface tone="default" className="p-5">
							<div class="grid gap-4 md:grid-cols-[minmax(0,1fr)_auto] md:items-start">
								<div class="min-w-0">
									<div class="flex flex-wrap items-center gap-2">
										<p class="truncate text-xl font-semibold text-app-text">{job.title}</p>
										<span class="rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-semibold text-emerald-700">
											{t(`job.status.${job.status}`)}
										</span>
									</div>
									<p class="mt-1 text-sm text-app-text-muted">
										{job.companyName} - {locationLabel(job)}
									</p>
									<div class="mt-4 flex flex-wrap gap-2 text-sm text-app-text-muted">
										<span class="rounded-full bg-sky-50 px-3 py-1 text-brand-primary">
											{t('employer.matchingSkills', { count: job.skillCount })}
										</span>
										<span class="rounded-full bg-white px-3 py-1">
											{t('employer.jobSearchReady')}
										</span>
									</div>
								</div>
								<div class="flex flex-wrap gap-2 md:justify-end">
									<ButtonLink
										href={searchHref(job)}
										size={ActionSize.Small}
										color={UiColor.Brand}
										variant={ActionVariant.Solid}
									>
										<IconSearch class="size-4" />
										{t('common.search')}
									</ButtonLink>
									<ButtonLink
										href={manageHref(job)}
										size={ActionSize.Small}
										color={UiColor.Neutral}
										variant={ActionVariant.Outline}
									>
										<IconEdit class="size-4" />
										{t('common.manage')}
									</ButtonLink>
								</div>
							</div>
						</Surface>
					{/each}
				</div>

				<div class="grid h-fit gap-4">
					<Surface tone="default" className="p-5">
						<h2 class="text-lg font-semibold text-app-text">{t('employer.today')}</h2>
						<div class="mt-4 grid gap-3">
							<ButtonLink href="/employer/search" color={UiColor.Brand} variant={ActionVariant.Solid}>
								<IconSearch class="size-4" />
								{t('employer.searchCandidates')}
							</ButtonLink>
							<Button color={UiColor.Neutral} variant={ActionVariant.Outline} disabled>
								<IconSend class="size-4" />
								{t('employer.todoInvitations')}
							</Button>
							<Button color={UiColor.Neutral} variant={ActionVariant.Outline} disabled>
								<IconClipboardList class="size-4" />
								{t('employer.todoPipelineReview')}
							</Button>
						</div>
					</Surface>

					<Surface tone="default" className="p-5">
						<h2 class="text-lg font-semibold text-app-text">{t('employer.shortlist')}</h2>
						<p class="mt-3 text-3xl font-semibold text-app-text">{dashboard.savedCandidateCount}</p>
						<p class="mt-1 text-sm leading-6 text-app-text-muted">
							{t('employer.shortlistDescription')}
						</p>
					</Surface>
				</div>
			</div>
		{/if}
	{/if}
</div>
