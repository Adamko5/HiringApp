<script lang="ts">
	import { ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Button from '$ui/generic/Button.svelte';
	import ButtonLink from '$ui/generic/ButtonLink.svelte';
	import type { JobAllowedActionsResponse } from '$api/employer-jobs';

	interface Props {
		allowedActions: JobAllowedActionsResponse;
		loading?: boolean;
		formId?: string;
		cancelHref?: string;
		align?: 'left' | 'right';
		onPublish: () => void;
		onClose: () => void;
		onArchive: () => void;
	}

	let {
		allowedActions,
		loading = false,
		formId,
		cancelHref = '/employer/jobs',
		align = 'left',
		onPublish,
		onClose,
		onArchive
	}: Props = $props();

	const hasAnyAction = $derived(
		Boolean(cancelHref) ||
			allowedActions.canEdit ||
			allowedActions.canPublish ||
			allowedActions.canClose ||
			allowedActions.canArchive
	);
</script>

{#if hasAnyAction}
	<div class="flex flex-wrap gap-3 {align === 'right' ? 'justify-end' : 'justify-start'}">
		{#if cancelHref}
			<ButtonLink
				href={cancelHref}
				color={UiColor.Brand}
				variant={ActionVariant.Outline}
				disabled={loading}
			>
				Cancel changes
			</ButtonLink>
		{/if}

		{#if allowedActions.canEdit}
			<Button
				color={UiColor.Brand}
				variant={ActionVariant.Solid}
				loading={loading}
				type="submit"
				form={formId}
			>
				Save changes
			</Button>
		{/if}

		{#if allowedActions.canPublish}
			<Button
				color={UiColor.Success}
				variant={ActionVariant.Solid}
				loading={loading}
				onclick={onPublish}
			>
				Publish
			</Button>
		{/if}

		{#if allowedActions.canClose}
			<Button
				color={UiColor.Danger}
				variant={ActionVariant.Solid}
				loading={loading}
				onclick={onClose}
			>
				Close job
			</Button>
		{/if}

		{#if allowedActions.canArchive}
			<Button
				color={UiColor.Danger}
				variant={ActionVariant.Outline}
				loading={loading}
				onclick={onArchive}
			>
				Archive
			</Button>
		{/if}
	</div>
{/if}
