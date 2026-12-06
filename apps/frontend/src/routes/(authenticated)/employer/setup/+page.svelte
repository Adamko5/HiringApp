<script lang="ts">
	import { t } from '$i18n/messages';
	import { createCompany, type CreateCompanyRequest } from '$api/companies';
	import { getFrontendErrorMessage } from '$api/problem';
	import { appConfig } from '$config/app';
	import { routes } from '$config/routes';
	import Button from '$ui/generic/Button.svelte';
	import RichTextarea from '$ui/generic/RichTextarea.svelte';
	import Select from '$ui/generic/Select.svelte';
	import Surface from '$ui/Surface.svelte';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import { goto } from '$app/navigation';

	const COMPANY_SIZE_OPTIONS = [
		{ value: '1-10', label: t('company.size.1_10') },
		{ value: '11-50', label: t('company.size.11_50') },
		{ value: '51-200', label: t('company.size.51_200') },
		{ value: '201-500', label: t('company.size.201_500') },
		{ value: '501-1000', label: t('company.size.501_1000') },
		{ value: '1001+', label: t('company.size.1001_plus') }
	];

	let companyName = $state('');
	let description = $state('');
	let website = $state('');
	let industry = $state('');
	let sizeRange = $state('');
	let location = $state('');
	let countryCode = $state('');

	let submitting = $state(false);
	let error = $state<string | null>(null);

	const canSubmit = $derived(companyName.trim().length > 0 && !submitting);

	async function handleSubmit(e: Event) {
		e.preventDefault();
		if (!canSubmit) return;

		submitting = true;
		error = null;

		try {
			const request: CreateCompanyRequest = {
				companyName: companyName.trim(),
				description: description.trim() || null,
				website: website.trim() || null,
				industry: industry.trim() || null,
				sizeRange: sizeRange || null,
				location: location.trim() || null,
				countryCode: countryCode.trim().toUpperCase() || null
			};

			await createCompany(request);
			await goto(routes.employer);
		} catch (err) {
			error = getFrontendErrorMessage(err, t('common.error'));
		} finally {
			submitting = false;
		}
	}
</script>

<svelte:head>
	<title>{t('company.setup')} | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto max-w-2xl">
	<div class="mb-8">
		<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary uppercase">
			{t('company.setup')}
		</p>
		<h1 class="mt-2 text-3xl font-semibold tracking-tight text-app-text">
			{t('company.createTitle')}
		</h1>
		<p class="mt-2 text-base leading-6 text-app-text-muted">
			{t('company.createSubtitle')}
		</p>
	</div>

	<form onsubmit={handleSubmit}>
		<Surface tone="default" className="space-y-6 p-6">
			<div>
				<label for="companyName" class="mb-1 block text-sm font-medium text-app-text">
					{t('company.name')} *
				</label>
				<input
					id="companyName"
					type="text"
					bind:value={companyName}
					required
					placeholder={t('company.namePlaceholder')}
					class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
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
					placeholder={t('company.industryPlaceholder')}
					class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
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
					placeholder={t('company.locationPlaceholder')}
					class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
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
					placeholder={t('company.countryCodePlaceholder')}
					class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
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
					placeholder={t('company.websitePlaceholder')}
					class="w-full rounded-lg border border-app-border-soft bg-white/90 px-3 py-2.5 text-sm text-app-text placeholder:text-app-text-muted/50 focus:border-brand-accent focus:outline-none focus:ring-2 focus:ring-brand-accent/20"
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
				/>
			</div>

			{#if error}
				<p class="text-sm text-rose-700">{error}</p>
			{/if}

			<div class="flex justify-end gap-3">
				<a
					href={routes.employer}
					class="rounded-lg px-4 py-2.5 text-sm font-medium text-app-text-muted hover:text-app-text"
				>
					{t('common.cancel')}
				</a>
				<Button
					type="submit"
					color={UiColor.Brand}
					variant={ActionVariant.Solid}
					disabled={!canSubmit}
					loading={submitting}
				>
					{t('company.createButton')}
				</Button>
			</div>
		</Surface>
	</form>
</div>
