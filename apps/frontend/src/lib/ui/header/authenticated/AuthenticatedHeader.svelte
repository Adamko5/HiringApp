<script lang="ts">
	import { Role, hasRole } from '$lib/auth/roles';
	import type { CurrentUser } from '$lib/auth/session';

	import CandidateHeaderProfileButton from '$ui/header/authenticated/candidate/CandidateHeaderProfileButton.svelte';
	import EmployerHeaderProfileButton from '$ui/header/authenticated/employer/EmployerHeaderProfileButton.svelte';
	import { authenticatedHeaderModel } from '$ui/header/authenticated/navigation';
	import { t } from '$i18n/messages';
	import LanguageSwitcher from '$i18n/LanguageSwitcher.svelte';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import {
		isCurrentInternalHref,
		normalizeHeaderPathname,
		toHeaderHref
	} from '$ui/header/shared/links';
	import AppLogo from '$ui/AppLogo.svelte';
	import NotificationBell from '$ui/notifications/NotificationBell.svelte';

	interface Props {

		currentUser?: CurrentUser | null;
		pathname?: string;
	}

	let { currentUser = null, pathname = '/' }: Props = $props();

	const currentPathname = $derived(normalizeHeaderPathname(pathname));
	const visibleNavigationItems = $derived(
		authenticatedHeaderModel.navigation.filter(
			(item) => !isCurrentInternalHref(item.href, currentPathname)
		)
	);
	const showEmployerProfileAction = $derived(hasRole(currentUser, Role.Employer));
	const showCandidateProfileAction = $derived(hasRole(currentUser, Role.Candidate));
</script>

<header class="border-y border-app-border-soft bg-white/76 shadow-soft backdrop-blur-xl">
	<div class="app-layout-content">
		<div class="flex items-center justify-between gap-4 py-6">
			<div class="min-w-0">
				<AppLogo />
			</div>

			<div class="flex shrink-0 items-center gap-2 sm:gap-3">
				{#each visibleNavigationItems as item (item.href)}
					<ButtonLink
						href={toHeaderHref(item.href)}
						color={UiColor.Neutral}
						variant={ActionVariant.Outline}
					>
						{t(item.label)}
					</ButtonLink>
				{/each}

				<LanguageSwitcher />

				<NotificationBell />

				{#if currentUser}

					{#if showEmployerProfileAction}
						<EmployerHeaderProfileButton email={currentUser.email} />
					{:else if showCandidateProfileAction}
						<CandidateHeaderProfileButton email={currentUser.email} />
					{/if}
				{/if}
			</div>
		</div>
	</div>
</header>
