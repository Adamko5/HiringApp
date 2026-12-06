<script lang="ts">
	import IconArrowDown from '@tabler/icons-svelte/icons/arrow-down';
	import IconArrowUp from '@tabler/icons-svelte/icons/arrow-up';
	import IconChevronDown from '@tabler/icons-svelte/icons/chevron-down';
	import IconPlus from '@tabler/icons-svelte/icons/plus';
	import IconX from '@tabler/icons-svelte/icons/x';
	import { onDestroy } from 'svelte';
	import { cleanupSkillSearch } from '../skills/skill-editor';
	import Button from '$ui/generic/Button.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import IconButton from '$ui/generic/IconButton.svelte';
	import PreviousRoleForm from './PreviousRoleForm.svelte';

	import {
		addRole,
		removeRole,
		updateRole,
		moveRoleUp,
		moveRoleDown,
		validatePreviousRoleForm,
		type PreviousRolesListState,
		type PreviousRoleFormData
	} from './previous-role-editor';

	interface Props {
		list: PreviousRolesListState;
		onChange: (list: PreviousRolesListState) => void;
		onValidation: (errors: Record<number, boolean>) => void;
	}

	let { list, onChange, onValidation }: Props = $props();

	let expandedRoles = $state<Set<number>>(new Set([]));
	let roleErrors = $state<Record<number, Record<string, string>>>({});

	$effect(() => {
		if (list.roles.length === 1 && expandedRoles.size === 0) {
			expandedRoles = new Set([0]);
		}
	});

	const innerRoles = $derived(list.roles);

	const toggleRole = (index: number) => {
		const next = new Set(expandedRoles);
		if (next.has(index)) {
			next.delete(index);
		} else {
			next.add(index);
		}
		expandedRoles = next;
	};

	const handleRoleChange = (index: number, role: PreviousRoleFormData) => {
		const newList = updateRole(list, index, role);

		const errors = validatePreviousRoleForm(role);

		const updatedErrors = { ...roleErrors, [index]: errors };
		roleErrors = updatedErrors;

		const validationMap: Record<number, boolean> = {};
		for (const key of Object.keys(updatedErrors)) {
			const numKey = Number(key);
			validationMap[numKey] = Object.keys(updatedErrors[numKey]).length > 0;
		}
		onValidation(validationMap);

		onChange(newList);
	};

	const handleAddRole = () => {
		const newList = addRole(list);
		const newIndex = newList.roles.length - 1;
		expandedRoles = new Set([...expandedRoles, newIndex]);
		onChange(newList);
	};

	const handleRemoveRole = (index: number) => {
		const newList = removeRole(list, index);
		const next = new Set(expandedRoles);
		next.delete(index);

		const shifted: Record<number, Record<string, string>> = {};
		for (const entry of Object.entries(roleErrors)) {
			const keyNum = Number(entry[0]);
			const val = entry[1];
			if (keyNum < index) {
				shifted[keyNum] = val;
			} else if (keyNum > index) {
				shifted[keyNum - 1] = val;
			}
		}
		roleErrors = shifted;

		expandedRoles = next;
		onChange(newList);
	};

	const handleMoveUp = (index: number) => {
		const newList = moveRoleUp(list, index);
		onChange(newList);
	};

	const handleMoveDown = (index: number) => {
		const newList = moveRoleDown(list, index);
		onChange(newList);
	};

	const summary = $derived(
		innerRoles.length === 0
			? 'No previous roles added yet.'
			: `${innerRoles.length} role${innerRoles.length > 1 ? 's' : ''} recorded.`
	);

	onDestroy(() => {
		cleanupSkillSearch();
	});
</script>

<div class="grid gap-4">
	<p class="text-lg leading-6 text-app-text-muted">{summary}</p>

	{#if innerRoles.length === 0}
		<div class="rounded-[var(--app-radius-md)] border border-dashed border-app-border-strong bg-white/70 px-4 py-4">
			<p class="text-base font-medium text-app-text">No role history yet</p>
			<p class="mt-1 text-base leading-5 text-app-text-muted">
				Add recent roles that explain scope, impact, and the kind of work employers should expect.
			</p>
		</div>
	{/if}

	{#if innerRoles.length > 0}
		<div class="grid gap-4">
			{#each innerRoles as role, index (role.id || 'new-' + index)}
				{@const isExpanded = expandedRoles.has(index)}
				{@const errors = roleErrors[index] ?? {}}
				{@const hasErrors = Object.keys(errors).length > 0}

				<div
					class="rounded-[var(--app-radius-lg)] border {hasErrors && !isExpanded
						? 'border-rose-200 bg-rose-50/30'
						: 'border-app-border-strong bg-white'} overflow-hidden transition-colors"
				>
					<!-- svelte-ignore a11y_no_static_element_interactions -->
					<div
						role="button"
						tabindex="0"
						onclick={() => toggleRole(index)}
						onkeydown={(e) => { if (e.key === 'Enter' || e.key === ' ') toggleRole(index); }}
						class="flex w-full items-center justify-between gap-3 px-4 py-3 transition-colors hover:bg-app-bg-subtle focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-brand-accent/20"
					>
						<div class="min-w-0 flex-1">
					<p class="text-lg font-medium text-app-text">
								{role.companyName || role.jobTitle
									? `${role.jobTitle || 'New role'}${role.companyName ? ` at ${role.companyName}` : ''}`
									: 'New role'}
							</p>
							<p class="mt-0.5 text-base text-app-text-muted">
								{role.startDate || 'No start date'} - {role.endDate || 'Present'}
								{hasErrors && !isExpanded ? ' - Has validation errors' : ''}
							</p>
						</div>

						<!-- svelte-ignore a11y_click_events_have_key_events -->
						<div class="flex shrink-0 items-center gap-0.5" onclick={(e) => e.stopPropagation()}>
							{#if index > 0}
								<IconButton
									label="Move role up"
									size="sm"
									color="brand"
									onclick={() => handleMoveUp(index)}
								>
									<IconArrowUp aria-hidden="true" stroke={2.2} />
								</IconButton>
							{/if}

							{#if index < innerRoles.length - 1}
								<IconButton
									label="Move role down"
									size="sm"
									color="brand"
									onclick={() => handleMoveDown(index)}
								>
									<IconArrowDown aria-hidden="true" stroke={2.2} />
								</IconButton>
							{/if}

							<IconButton
								label="Remove role"
								size="sm"
								color="danger"
								onclick={() => handleRemoveRole(index)}
							>
								<IconX aria-hidden="true" stroke={2.2} />
							</IconButton>

							<IconChevronDown
								aria-hidden="true"
								class="size-6 text-app-text-muted transition-transform {isExpanded ? 'rotate-180' : ''}"
								stroke={2.2}
							/>
						</div>
					</div>

					{#if isExpanded}
						<div class="border-t border-app-border-strong px-4 py-4">
							<PreviousRoleForm
								role={role}
								errors={errors}
								onChange={(updated) => handleRoleChange(index, updated)}
							/>
						</div>
					{/if}
				</div>
			{/each}
		</div>
	{/if}

	<Button
		color={UiColor.Brand}
		variant={ActionVariant.Outline}
		size={ActionSize.Small}
		type="button"
		onclick={handleAddRole}
	>
	<IconPlus aria-hidden="true" class="mr-1.5 size-6" stroke={2.2} />
		Add previous role
	</Button>
</div>
