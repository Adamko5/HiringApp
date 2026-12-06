<script lang="ts">
	import type { JobWorkspaceResponse } from '$api/employer-jobs';
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import Surface from '$ui/Surface.svelte';

	interface Props {
		workspace: JobWorkspaceResponse | null;
		loading: boolean;
		error: string | null;
	}

	let { workspace, loading, error }: Props = $props();
</script>

{#if loading}
	<Surface tone="subtle" className="p-8 text-center">
		<p class="text-lg text-app-text-muted">Loading your workspace...</p>
	</Surface>
{:else if error}
	<Surface tone="subtle" className="p-8 text-center">
		<p class="text-lg text-rose-600">{error}</p>
		<p class="mt-2 text-sm text-app-text-muted">Please try refreshing the page.</p>
	</Surface>
{:else if workspace}
	{@const companyList = workspace.companies}

	{#if workspace.state === 'NO_COMPANY'}
		<Surface tone="hero" className="p-8">
			<h2 class="text-2xl font-semibold tracking-tight">No company access</h2>
			<p class="mt-2 text-app-text-muted">
				Set up your company profile before creating jobs.
			</p>
			<div class="mt-4">
				<ButtonLink
					href="/employer/setup"
					color={UiColor.Brand}
					variant={ActionVariant.Solid}
				>
					Set up company
				</ButtonLink>
			</div>
		</Surface>
	{:else if workspace.state === 'VIEWER_ONLY'}
		<Surface tone="hero" className="p-8">
			<h2 class="text-2xl font-semibold tracking-tight">Viewer access</h2>
			<p class="mt-2 text-app-text-muted">
				You have viewer-only access to your company. Contact your company admin to request edit permissions.
			</p>
		</Surface>
	{/if}
{/if}
