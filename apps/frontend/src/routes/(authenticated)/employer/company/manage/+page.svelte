<script lang="ts">
	import { t } from '$i18n/messages';
	import {
		getCurrentCompany,
		updateCompany,
		inviteEmployer,
		listPendingInvites,
		cancelInvite,
		type CompanyResponse,
		type InviteResponse
	} from '$api/companies';
	import { getFrontendErrorMessage } from '$api/problem';
	import { appConfig } from '$config/app';
	import Button from '$ui/generic/Button.svelte';
	import RichTextarea from '$ui/generic/RichTextarea.svelte';
	import Select from '$ui/generic/Select.svelte';
	import Surface from '$ui/Surface.svelte';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { toast } from '$ui/generic/toast/toast';

	const COMPANY_SIZE_OPTIONS = [
		{ value: '1-10', label: t('company.size.1_10') },
		{ value: '11-50', label: t('company.size.11_50') },
		{ value: '51-200', label: t('company.size.51_200') },
		{ value: '201-500', label: t('company.size.201_500') },
		{ value: '501-1000', label: t('company.size.501_1000') },
		{ value: '1001+', label: t('company.size.1001_plus') }
	];

	let loading = $state(true);
	let company = $state<CompanyResponse | null>(null);
	let invites = $state<InviteResponse[]>([]);

	// Edit form state
	let companyName = $state('');
	let description = $state('');
	let website = $state('');
	let industry = $state('');
	let sizeRange = $state('');
	let location = $state('');
	let countryCode = $state('');

	// Invite form state
	let inviteEmail = $state('');
	let inviting = $state(false);

	let saving = $state(false);
	let error = $state<string | null>(null);

	const disabledFieldClass =
		'disabled:cursor-not-allowed disabled:bg-slate-50 disabled:text-app-text-muted disabled:opacity-70';

	$effect(() => {
		loadData();
	});

	async function loadData() {
		loading = true;
		error = null;
		try {
			const c = await getCurrentCompany();
			if (!c) {
				error = t('company.notFound');
				loading = false;
				return;
			}
			company = c;
			companyName = c.companyName;
			description = c.description ?? '';
			website = c.website ?? '';
			industry = c.industry ?? '';
			sizeRange = c.sizeRange ?? '';
			location = c.location ?? '';
			countryCode = c.countryCode ?? '';

			const pending = await listPendingInvites(c.companyId);
			invites = pending;
		} catch (err) {
			error = getFrontendErrorMessage(err, t('common.error'));
		} finally {
			loading = false;
		}
	}

	const canSave = $derived(companyName.trim().length > 0 && !saving);
	const isAdmin = $derived(company?.role === 'ADMIN');

	async function handleSave(e: Event) {
		e.preventDefault();
		if (!canSave || !company) return;

		saving = true;
		error = null;
		try {
			const updated = await updateCompany({
				companyName: companyName.trim() || null,
				description: description.trim() || null,
				website: website.trim() || null,
				industry: industry.trim() || null,
				sizeRange: sizeRange || null,
				location: location.trim() || null,
				countryCode: countryCode.trim().toUpperCase() || null
			});
			company = updated;
			toast.success(t('company.updated'), { message: t('company.updatedMessage'), dedupeKey: 'company:update' });
		} catch (err) {
			error = getFrontendErrorMessage(err, t('common.error'));
		} finally {
			saving = false;
		}
	}

	async function handleInvite(e: Event) {
		e.preventDefault();
		if (!inviteEmail.trim() || !company || inviting) return;

		inviting = true;
		try {
			const result = await inviteEmployer(company.companyId, { email: inviteEmail.trim() });
			invites = [...invites, result];
			inviteEmail = '';
			toast.success(t('company.inviteSent'), { dedupeKey: `invite:${result.inviteId}` });
		} catch (err) {
			toast.fromError(err, t('company.inviteError'), { dedupeKey: 'invite:error' });
		} finally {
			inviting = false;
		}
	}

	async function handleCancelInvite(inviteId: string) {
		if (!company) return;
		try {
			await cancelInvite(company.companyId, inviteId);
			invites = invites.filter((i) => i.inviteId !== inviteId);
			toast.success(t('company.inviteCancelled'), { dedupeKey: `invite:cancel:${inviteId}` });
		} catch (err) {
			toast.fromError(err, t('company.inviteCancelError'), { dedupeKey: 'invite:cancel:error' });
		}
	}

	const inviteLink = (invite: InviteResponse) =>
		`${window.location.origin}/employer/invite/accept?token=${encodeURIComponent(invite.inviteToken)}`;

	async function copyInviteLink(invite: InviteResponse) {
		try {
			await navigator.clipboard.writeText(inviteLink(invite));
			toast.success(t('company.inviteLinkCopied'), { dedupeKey: `invite:copy:${invite.inviteId}` });
		} catch {
			toast.info(inviteLink(invite), { dedupeKey: `invite:copy:fallback:${invite.inviteId}` });
		}
	}
</script>

<svelte:head>
	<title>{t('company.manageTitle')} | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto max-w-2xl">
	<div class="mb-8">
		<h1 class="text-2xl font-semibold tracking-tight text-app-text">
			{t('company.manageTitle')}
		</h1>
		<p class="mt-1 text-sm text-app-text-muted">
			{t('company.manageSubtitle')}
		</p>
	</div>

	{#if loading}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-app-text-muted">{t('common.loading')}</p>
		</Surface>
	{:else if error && !company}
		<Surface tone="subtle" className="p-8 text-center">
			<p class="text-lg text-rose-600">{error}</p>
		</Surface>
	{:else if company}
		<!-- Company details form -->
		<form onsubmit={handleSave}>
			<Surface tone="default" className="space-y-6 p-6">
				<h2 class="text-lg font-medium text-app-text">{t('company.details')}</h2>

				<div>
					<label for="companyName" class="mb-1 block text-sm font-medium text-app-text">
						{t('company.name')} *
					</label>
					<input
						id="companyName"
						type="text"
						bind:value={companyName}
						required
						disabled={!isAdmin}
						placeholder={t('company.namePlaceholder')}
						class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20 {disabledFieldClass}"
					/>
				</div>

				<div>
					<label for="industry" class="mb-1 block text-sm font-medium text-app-text">
						{t('company.industry')}
					</label>
					<input
						id="industry"
						type="text"
						bind:value={industry}
						disabled={!isAdmin}
						placeholder={t('company.industryPlaceholder')}
						class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20 {disabledFieldClass}"
					/>
				</div>

				<div>
					<label for="sizeRange" class="mb-1 block text-sm font-medium text-app-text">
						{t('company.size')}
					</label>
					<Select
						id="sizeRange"
						value={sizeRange}
						options={COMPANY_SIZE_OPTIONS}
						onChange={(value) => (sizeRange = value)}
						placeholder={t('company.sizePlaceholder')}
						disabled={!isAdmin}
					/>
				</div>

				<div>
					<label for="location" class="mb-1 block text-sm font-medium text-app-text">
						{t('company.location')}
					</label>
					<input
						id="location"
						type="text"
						bind:value={location}
						disabled={!isAdmin}
						placeholder={t('company.locationPlaceholder')}
						class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20 {disabledFieldClass}"
					/>
				</div>

				<div>
					<label for="countryCode" class="mb-1 block text-sm font-medium text-app-text">
						{t('company.countryCode')}
					</label>
					<input
						id="countryCode"
						type="text"
						bind:value={countryCode}
						maxlength="2"
						disabled={!isAdmin}
						placeholder={t('company.countryCodePlaceholder')}
						class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20 {disabledFieldClass}"
					/>
				</div>

				<div>
					<label for="website" class="mb-1 block text-sm font-medium text-app-text">
						{t('company.website')}
					</label>
					<input
						id="website"
						type="url"
						bind:value={website}
						disabled={!isAdmin}
						placeholder={t('company.websitePlaceholder')}
						class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20 {disabledFieldClass}"
					/>
				</div>

				<div>
					<label for="description" class="mb-1 block text-sm font-medium text-app-text">
						{t('company.description')}
					</label>
					<RichTextarea
						id="description"
						value={description}
						onChange={(value) => (description = value)}
						placeholder={t('company.descriptionPlaceholder')}
						maxLength={2000}
						minHeightClass="min-h-36"
						toolbarHint={t('company.descriptionToolbarHint')}
						disabled={!isAdmin}
					/>
				</div>

				<div class="flex items-center gap-2">
					<span class="inline-flex items-center gap-1.5 rounded-full border border-app-border-soft bg-white/60 px-2.5 py-0.5 text-xs font-medium text-app-text-muted">
						<span class="size-1.5 rounded-full {company.verificationStatus === 'VERIFIED' ? 'bg-emerald-500' : 'bg-amber-500'}"></span>
						{company.verificationStatus === 'VERIFIED' ? t('company.verified') : t('company.unverified')}
					</span>
					<span class="text-xs text-app-text-muted">{t('company.role')}: {company.role}</span>
				</div>

				{#if error}
					<p class="text-sm text-rose-700">{error}</p>
				{/if}

				{#if isAdmin}
					<div class="flex justify-end gap-3">
						<Button
							type="submit"
							color={UiColor.Brand}
							variant={ActionVariant.Solid}
							disabled={!canSave}
							loading={saving}
						>
							{t('company.saveButton')}
						</Button>
					</div>
				{/if}
			</Surface>
		</form>

		<!-- Team management -->
		{#if isAdmin}
			<Surface tone="default" className="mt-8 p-6">
				<h2 class="mb-4 text-lg font-medium text-app-text">{t('company.team')}</h2>

				<form onsubmit={handleInvite} class="mb-6 flex items-end gap-3">
					<div class="flex-1">
						<label for="inviteEmail" class="mb-1 block text-sm font-medium text-app-text">
							{t('company.inviteEmail')}
						</label>
						<input
							id="inviteEmail"
							type="email"
							bind:value={inviteEmail}
							placeholder="recruiter@example.com"
							class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
						/>
					</div>
					<Button
						type="submit"
						color={UiColor.Brand}
						variant={ActionVariant.Outline}
						disabled={!inviteEmail.trim()}
						loading={inviting}
					>
						{t('company.inviteButton')}
					</Button>
				</form>

				{#if invites.length === 0}
					<p class="text-sm text-app-text-muted">{t('company.noPendingInvites')}</p>
				{:else}
					<ul class="space-y-2">
						{#each invites as invite (invite.inviteId)}
							<li class="flex items-center justify-between rounded-lg border border-app-border-soft bg-white/60 px-3 py-2">
								<div>
									<p class="text-sm font-medium text-app-text">{invite.invitedEmail}</p>
									<p class="text-xs text-app-text-muted">
										{t('company.invitedBy')}: {invite.invitedByUserId.slice(0, 8)}...
									</p>
								</div>
								<div class="flex items-center gap-3">
									<button
										type="button"
										onclick={() => copyInviteLink(invite)}
										class="text-sm font-medium text-brand-primary hover:text-brand-primary/80"
									>
										{t('company.copyInviteLink')}
									</button>
									<button
										type="button"
										onclick={() => handleCancelInvite(invite.inviteId)}
										class="text-sm font-medium text-rose-600 hover:text-rose-700"
									>
										{t('common.cancel')}
									</button>
								</div>
							</li>
						{/each}
					</ul>
				{/if}
			</Surface>
		{/if}
	{/if}
</div>
