<script lang="ts">
	import IconAlertTriangle from '@tabler/icons-svelte/icons/alert-triangle';
	import IconCircleCheck from '@tabler/icons-svelte/icons/circle-check';
	import IconInfoCircle from '@tabler/icons-svelte/icons/info-circle';
	import IconX from '@tabler/icons-svelte/icons/x';
	import { onDestroy, onMount } from 'svelte';

	import Button from '$ui/generic/Button.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';

	import { toast, type ToastItem as ToastItemModel, type ToastType } from './toast';

	interface Props {
		item: ToastItemModel;
	}

	let { item }: Props = $props();

	let remainingMs = $state(0);
	let paused = $state(false);
	let lastTickAt = Date.now();
	let intervalId: ReturnType<typeof setInterval> | null = null;

	const toneClassNames: Record<ToastType, string> = {
		success: 'border-emerald-200 bg-emerald-50 text-emerald-950',
		error: 'border-rose-200 bg-rose-50 text-rose-950',
		warning: 'border-amber-200 bg-amber-50 text-amber-950',
		info: 'border-sky-200 bg-sky-50 text-brand-primary'
	};

	const iconClassNames: Record<ToastType, string> = {
		success: 'text-emerald-600 bg-emerald-100',
		error: 'text-rose-600 bg-rose-100',
		warning: 'text-amber-600 bg-amber-100',
		info: 'text-sky-600 bg-sky-100'
	};

	const progressClassNames: Record<ToastType, string> = {
		success: 'bg-emerald-500',
		error: 'bg-rose-500',
		warning: 'bg-amber-500',
		info: 'bg-sky-500'
	};

	const actionColor = $derived.by(() =>
		item.type === 'error'
			? UiColor.Danger
			: item.type === 'success'
				? UiColor.Success
				: UiColor.Brand
	);
	const progressPercent = $derived.by(() =>
		item.persistent || item.durationMs <= 0
			? 100
			: Math.max(0, Math.min(100, (remainingMs / item.durationMs) * 100))
	);

	const pause = () => {
		paused = true;
	};

	const resume = () => {
		paused = false;
		lastTickAt = Date.now();
	};

	onMount(() => {
		remainingMs = item.durationMs;

		if (item.persistent) return;

		intervalId = setInterval(() => {
			if (paused) {
				lastTickAt = Date.now();
				return;
			}

			const now = Date.now();
			const elapsedMs = now - lastTickAt;
			lastTickAt = now;
			remainingMs = Math.max(0, remainingMs - elapsedMs);

			if (remainingMs <= 0) {
				toast.dismiss(item.id);
			}
		}, 100);
	});

	onDestroy(() => {
		if (intervalId) {
			clearInterval(intervalId);
		}
	});
</script>

<div
	class="pointer-events-auto relative overflow-hidden rounded-[var(--app-radius-md)] border p-4 shadow-panel backdrop-blur-md transition duration-200 {toneClassNames[item.type]}"
	role={item.type === 'error' || item.type === 'warning' ? 'alert' : 'status'}
	aria-live={item.type === 'error' || item.type === 'warning' ? 'assertive' : 'polite'}
	onmouseenter={pause}
	onmouseleave={resume}
	onfocusin={pause}
	onfocusout={resume}
>
	<div class="flex items-start gap-3">
		<span class="mt-0.5 inline-flex size-8 shrink-0 items-center justify-center rounded-full {iconClassNames[item.type]}">
			{#if item.type === 'success'}
				<IconCircleCheck size={19} stroke={2.2} />
			{:else if item.type === 'error'}
				<IconAlertTriangle size={19} stroke={2.2} />
			{:else if item.type === 'warning'}
				<IconAlertTriangle size={19} stroke={2.2} />
			{:else}
				<IconInfoCircle size={19} stroke={2.2} />
			{/if}
		</span>

		<div class="min-w-0 flex-1">
			<p class="text-sm font-semibold leading-5">{item.title}</p>
			{#if item.message}
				<p class="mt-1 text-sm leading-5 opacity-80">{item.message}</p>
			{/if}
			{#if item.action}
				<div class="mt-3">
					<Button
						size={ActionSize.Small}
						variant={ActionVariant.Outline}
						color={actionColor}
						onclick={item.action.run}
					>
						{item.action.label}
					</Button>
				</div>
			{/if}
		</div>

		{#if item.dismissible}
			<button
				type="button"
				class="-mr-1 -mt-1 inline-flex size-8 shrink-0 items-center justify-center rounded-lg text-current/60 transition hover:bg-white/60 hover:text-current focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/30"
				aria-label="Dismiss notification"
				onclick={() => toast.dismiss(item.id)}
			>
				<IconX size={18} stroke={2.2} />
			</button>
		{/if}
	</div>

	{#if !item.persistent}
		<div class="absolute inset-x-0 bottom-0 h-1 bg-black/5">
			<div
				class="h-full transition-[width] duration-100 ease-linear {progressClassNames[item.type]}"
				style={`width: ${progressPercent}%`}
			></div>
		</div>
	{/if}
</div>
