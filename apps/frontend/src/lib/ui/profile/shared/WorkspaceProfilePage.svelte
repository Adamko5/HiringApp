<script lang="ts">
	import IconLayoutDashboard from '@tabler/icons-svelte/icons/layout-dashboard';
	import { page } from '$app/state';
	import type { Snippet } from 'svelte';

	import LogoutButton from '$ui/auth/LogoutButton.svelte';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Stack from '$ui/layout/Stack.svelte';
	import Surface from '$ui/Surface.svelte';

	import ProfileOverviewCard from './ProfileOverviewCard.svelte';
	import ProfileSectionHeading from './ProfileSectionHeading.svelte';
	import ProfileSettingsDisplay from './ProfileSettingsDisplay.svelte';
	import type { WorkspaceProfileModel } from './types';

	interface Props {
		model: WorkspaceProfileModel;
		settingsActions?: Snippet;
		settingsContent?: Snippet;
	}

	let { model, settingsActions, settingsContent }: Props = $props();

	const session = $derived(page.data.session);
	const currentUser = $derived(session.user);
	const roleSummary = $derived(currentUser?.roles.join(', ') || model.roleLabel.toUpperCase());
</script>

<Stack as="main" space="lg">
	<Surface tone="hero" className="relative overflow-hidden p-6 sm:p-8">
		<div class="relative">
			<div class="grid gap-6 lg:grid-cols-[minmax(0,1fr)_auto] lg:items-start">
				<div class="min-w-0">
					<p class="text-sm font-semibold tracking-[0.18em] text-brand-primary-soft uppercase">
						{model.profileEyebrow}
					</p>

					<div class="mt-4 grid gap-4 sm:grid-cols-[auto_minmax(0,1fr)] sm:items-start">
						<div class="min-w-0 pt-0.5">
							<p class="break-all text-4xl font-semibold tracking-tight text-app-text">
								{model.profileTitle}
							</p>

							<div class="mt-3 flex flex-wrap gap-2">
								<span
									class="inline-flex rounded-[var(--app-radius-pill)] border border-white/75 bg-white/72 px-3 py-1 text-sm font-semibold tracking-[0.14em] text-brand-primary uppercase"
								>
									{roleSummary}
								</span>
							</div>

							<p class="mt-4 max-w-3xl text-base leading-7 text-app-text-muted sm:text-lg">
								{model.accountDescription}
							</p>
						</div>
					</div>
				</div>

				<div class="flex w-full flex-col gap-3 sm:flex-row lg:w-auto lg:self-start lg:justify-end">
					<ButtonLink
						href={model.dashboardHref}
						color={UiColor.Brand}
						variant={ActionVariant.Solid}
						size={ActionSize.Large}
						className="w-full justify-center sm:w-auto"
					>
						<IconLayoutDashboard aria-hidden="true" size={22} stroke={1.9} />
						{model.dashboardLabel}
					</ButtonLink>

					<LogoutButton
						size={ActionSize.Large}
						containerClassName="w-full sm:w-auto"
						className="w-full justify-center sm:w-auto"
					/>
				</div>
			</div>

			<div class="mt-8 grid gap-4 md:grid-cols-3">
				{#each model.overviewCards as card (card.eyebrow)}
					<ProfileOverviewCard {card} />
				{/each}
			</div>
		</div>
	</Surface>

	<Surface className="relative overflow-hidden p-6 sm:p-8">
		<div
			aria-hidden="true"
			class="absolute top-[-2rem] right-[-1rem] h-28 w-28 rounded-full bg-sky-100 blur-3xl"
		></div>

		<div class="relative">
			<div class="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
				<ProfileSectionHeading
					eyebrow={model.settings.eyebrow}
					title={model.settings.title}
					description={model.settings.description}
				/>

				{#if settingsActions}
					<div class="lg:pt-1">
						{@render settingsActions()}
					</div>
				{/if}
			</div>

			<div class="mt-6">
				{#if settingsContent}
					{@render settingsContent()}
				{:else}
					<ProfileSettingsDisplay sections={model.settings.sections} />
				{/if}
			</div>
		</div>
	</Surface>
</Stack>
