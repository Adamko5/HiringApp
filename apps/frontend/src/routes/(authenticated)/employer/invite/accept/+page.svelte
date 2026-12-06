<script lang="ts">
	import { t } from '$i18n/messages';
	import { acceptInvite } from '$api/companies';
	import { getFrontendErrorMessage } from '$api/problem';
	import { appConfig } from '$config/app';
	import { routes } from '$config/routes';
	import { resolve } from '$app/paths';
	import Surface from '$ui/Surface.svelte';
	import { goto } from '$app/navigation';
	import { page } from '$app/state';

	let accepting = $state(true);
	let error = $state<string | null>(null);

	$effect(() => {
		const token = page.url.searchParams.get('token');
		if (!token) {
			error = t('company.missingInviteToken');
			accepting = false;
			return;
		}

		acceptInvite({ token })
			.then(() => {
				goto(resolve(routes.employer));
			})
			.catch((err) => {
				error = getFrontendErrorMessage(err, t('company.acceptInviteError'));
				accepting = false;
			});
	});
</script>

<svelte:head>
	<title>{t('company.acceptInviteTitle')} | {appConfig.name}</title>
</svelte:head>

<div class="mx-auto max-w-lg pt-12">
	<Surface tone="default" className="p-8 text-center">
		{#if accepting}
			<p class="text-lg text-app-text-muted">{t('common.loading')}</p>
		{:else if error}
			<p class="text-lg text-rose-700">{error}</p>
			<a
				href={resolve(routes.employer)}
				class="mt-4 inline-block text-sm font-medium text-brand-primary hover:text-brand-primary/80"
			>
				{t('error.goHome')}
			</a>
		{/if}
	</Surface>
</div>
