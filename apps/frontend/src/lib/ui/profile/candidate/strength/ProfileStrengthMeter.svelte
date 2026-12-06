<script lang="ts">
	import IconChevronDown from '@tabler/icons-svelte/icons/chevron-down';
	import IconCircle from '@tabler/icons-svelte/icons/circle';
	import IconCircleCheckFilled from '@tabler/icons-svelte/icons/circle-check-filled';

	import {
		computeProfileStrength,
		type ProfileStrengthResult
	} from './profile-strength';
	import type { CandidateProfileFormState } from '../editor';
	import IconButton from '$ui/generic/IconButton.svelte';

	interface Props {
		form: CandidateProfileFormState;
		embedded?: boolean;
	}

	let { form, embedded = false }: Props = $props();

	const strength = $derived(computeProfileStrength(form));
	let showDetails = $state(false);
	let hasOpened = $state(false);

	const strengthRingColor = $derived(
		strength.level === 'empty' || strength.level === 'weak'
			? '#e11d48'
			: strength.level === 'fair'
				? '#d97706'
				: '#059669'
	);
	const strengthRingBgColor = $derived(
		strength.level === 'empty' || strength.level === 'weak'
			? '#fecdd3'
			: strength.level === 'fair'
				? '#fde68a'
				: '#a7f3d0'
	);
	const strengthRingStyle = $derived(
		`background: conic-gradient(${strengthRingColor} ${strength.percent}%, ${strengthRingBgColor} 0);`
	);

	const completedCount = $derived(strength.tips.filter((t) => t.met).length);
	const totalCount = $derived(strength.tips.length);
</script>

<div class={embedded ? '' : 'rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/92 px-4 py-3'}>
	<div class="flex items-start gap-3">
		<div class="relative size-12 shrink-0 rounded-full p-[3.5px]" style={strengthRingStyle}>
			<div class="size-full rounded-full bg-white"></div>
			<span
				class="absolute inset-0 flex items-center justify-center text-sm font-bold tabular-nums tracking-tight {strength.level === 'empty' || strength.level === 'weak'
					? 'text-rose-600'
					: strength.level === 'fair'
						? 'text-amber-600'
						: 'text-emerald-600'}"
			>
				{strength.percent}%
			</span>
		</div>

		<div class="min-w-0 flex-1">
			<div class="flex items-center justify-between gap-2">
				<div class="min-w-0">
					<p class="text-lg font-semibold text-app-text">Profile strength</p>
					<p class="mt-0.5 text-base text-app-text-muted">
						{strength.label} &middot; {completedCount}/{totalCount} tips done
					</p>
				</div>

				<IconButton
					label={showDetails ? 'Hide tips' : 'Show tips'}
					size="sm"
					onclick={() => {
						showDetails = !showDetails;
						hasOpened = true;
					}}
				>
					<IconChevronDown
						aria-hidden="true"
						class="transition-transform {showDetails ? 'rotate-180' : ''}"
						stroke={2.2}
					/>
				</IconButton>
			</div>
		</div>
	</div>

	<div class="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-app-border-strong">
		<div
			class="h-full rounded-full transition-all duration-500 ease-out {strength.color}"
			style="width: {strength.percent}%"
		></div>
	</div>

	{#if showDetails}
		<div class="mt-3 grid gap-2.5 border-t border-app-border-strong pt-3">
			{#each strength.tips as tip (tip.key)}
				<div class="flex items-start gap-2.5">
					<div class="mt-0.5 shrink-0">
						{#if tip.met}
							<IconCircleCheckFilled aria-hidden="true" class="size-5 text-emerald-500" />
						{:else}
							<IconCircle aria-hidden="true" class="size-5 text-app-text-muted/50" stroke={0} />
						{/if}
					</div>

					<div class="min-w-0">
						<p class="text-base font-medium {tip.met ? 'text-app-text' : 'text-app-text-muted'}">
							{tip.label}
						</p>
						{#if tip.detail}
							<p class="mt-0.5 text-base leading-5 text-app-text-muted">{tip.detail}</p>
						{/if}
					</div>
				</div>
			{/each}
		</div>
	{/if}
</div>
