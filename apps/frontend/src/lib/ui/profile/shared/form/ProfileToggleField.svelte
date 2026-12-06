<script lang="ts">
	interface Props {
		label: string;
		description: string;
		checked: boolean;
		disabled?: boolean;
		onChange?: (value: boolean) => void;
	}

	let { label, description, checked, disabled = false, onChange }: Props = $props();

	const handleToggle = () => {
		if (disabled) {
			return;
		}

		onChange?.(!checked);
	};
</script>

<button
	type="button"
	role="switch"
	aria-checked={checked}
	disabled={disabled}
	class={`flex w-full items-start justify-between gap-4 rounded-[var(--app-radius-md)] border px-4 py-4 text-left shadow-soft transition ${
		checked
			? 'border-brand-primary/25 bg-sky-50/80'
			: 'border-app-border-soft bg-white/88 hover:border-brand-primary/18 hover:bg-sky-50/45'
	} ${disabled ? 'cursor-not-allowed opacity-70' : 'cursor-pointer'}`.trim()}
	onclick={handleToggle}
>
	<span class="min-w-0">
		<span class="block text-lg font-semibold tracking-tight text-app-text">{label}</span>
		<span class="mt-2 block text-lg leading-6 text-app-text-muted">{description}</span>
	</span>

	<span
		class={`relative mt-1 inline-flex h-7 w-12 shrink-0 rounded-full transition ${
			checked ? 'bg-brand-primary' : 'bg-slate-300'
		}`.trim()}
		aria-hidden="true"
	>
		<span
			class={`absolute top-1 h-5 w-5 rounded-full bg-white shadow transition ${
				checked ? 'left-6' : 'left-1'
			}`.trim()}
		></span>
	</span>
</button>
