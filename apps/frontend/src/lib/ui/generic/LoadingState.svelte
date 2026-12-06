<script lang="ts">
	type Props = {
		title?: string;
		message?: string;
		className?: string;
	};

	let { title = 'Loading...', message = '', className = '' }: Props = $props();
</script>

<div class={`flex min-h-48 items-center justify-center rounded-[var(--app-radius-lg)] ${className}`} role="status" aria-live="polite">
	<div class="grid justify-items-center gap-4 text-center">
		<div class="loading-mark" aria-hidden="true">
			<span></span>
			<span></span>
			<span></span>
		</div>
		<div>
			<p class="text-lg font-semibold text-app-text">{title}</p>
			{#if message}
				<p class="mt-1 max-w-md text-sm leading-6 text-app-text-muted">{message}</p>
			{/if}
		</div>
	</div>
</div>

<style>
	.loading-mark {
		position: relative;
		display: grid;
		grid-template-columns: repeat(3, 0.75rem);
		gap: 0.45rem;
		align-items: end;
		height: 2rem;
	}

	.loading-mark span {
		display: block;
		width: 0.75rem;
		height: 0.75rem;
		border-radius: 999px;
		background: #0f3d73;
		animation: loading-pulse 900ms ease-in-out infinite;
	}

	.loading-mark span:nth-child(2) {
		background: #2f9ee8;
		animation-delay: 120ms;
	}

	.loading-mark span:nth-child(3) {
		background: #7dd3fc;
		animation-delay: 240ms;
	}

	@keyframes loading-pulse {
		0%,
		80%,
		100% {
			transform: translateY(0);
			opacity: 0.55;
		}

		40% {
			transform: translateY(-0.75rem);
			opacity: 1;
		}
	}

	@media (prefers-reduced-motion: reduce) {
		.loading-mark span {
			animation: none;
		}
	}
</style>
