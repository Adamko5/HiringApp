<script lang="ts">
	import { appConfig } from '$config/app';
	import { profileRoutes } from '$config/routes';
	import { t } from '$i18n/messages';

	import WorkspaceHomeHero from '$ui/workspace/shared/WorkspaceHomeHero.svelte';
</script>

<svelte:head>
	<title>{t('candidate.title')} | {appConfig.name}</title>
</svelte:head>

<WorkspaceHomeHero
	eyebrow={t('candidate.title')}
	title={t('candidate.home')}
	description={t('candidate.homeDescription')}
	actionHref={profileRoutes.candidate}
	actionLabel={t('candidate.openProfile')}
	note={t('candidate.homeNote')}
/>
