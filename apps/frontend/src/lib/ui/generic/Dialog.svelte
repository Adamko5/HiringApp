<script module lang="ts">
	export const DialogSize = {
		Small: 'small',
		Medium: 'medium',
		Large: 'large'
	} as const;

	export type DialogSize = (typeof DialogSize)[keyof typeof DialogSize];
</script>

<script lang="ts">
	import type { Snippet } from 'svelte';

	interface Props {
		open: boolean;
		title: string;
		description?: string;
		size?: DialogSize;
		onClose?: () => void;
		children?: Snippet;
		footer?: Snippet;
	}

	let {
		open,
		title,
		description = '',
		size = DialogSize.Medium,
		onClose,
		children,
		footer
	}: Props = $props();

	const titleId = 'app-dialog-title';
	const sizeClassName = $derived(
		({
			small: 'max-w-sm',
			medium: 'max-w-md',
			large: 'max-w-2xl'
		})[size]
	);
</script>

{#if open}
	<!-- svelte-ignore a11y_interactive_supports_focus -->
	<div
		class="fixed inset-0 z-50 flex items-center justify-center bg-black/35 px-4 py-6 backdrop-blur-sm"
		role="dialog"
		aria-modal="true"
		aria-labelledby={titleId}
		onclick={onClose}
		onkeydown={(event: KeyboardEvent) => {
			if (event.key === 'Escape') onClose?.();
		}}
	>
		<!-- svelte-ignore a11y_no_noninteractive_element_interactions -->
		<section
			class="w-full {sizeClassName} rounded-[var(--app-radius-lg)] border border-app-border-soft bg-white p-6 shadow-panel"
			role="document"
			onclick={(event: MouseEvent) => event.stopPropagation()}
			onkeydown={(event: KeyboardEvent) => event.stopPropagation()}
		>
			<div class="grid gap-4">
				<div>
					<h2
						id={titleId}
						class="text-xl font-semibold tracking-tight text-app-text"
					>
						{title}
					</h2>

					{#if description}
						<p class="mt-2 text-base leading-6 text-app-text-muted">{description}</p>
					{/if}
				</div>

				{#if children}
					<div class="text-base leading-6 text-app-text-muted">
						{@render children()}
					</div>
				{/if}

				{#if footer}
					<div class="flex flex-col-reverse gap-3 sm:flex-row sm:justify-end">
						{@render footer()}
					</div>
				{/if}
			</div>
		</section>
	</div>
{/if}
