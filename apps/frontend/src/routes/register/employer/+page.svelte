<script lang="ts">
	import { goto } from '$app/navigation';
	import { base } from '$app/paths';
	import { page } from '$app/state';
	import { createMutation } from '@tanstack/svelte-query';

	import { getFrontendErrorMessage } from '$api/problem';
	import { signUpMutation } from '$lib/api/auth';
	import { Role } from '$lib/auth/roles';
	import { appConfig } from '$config/app';
	import { resolvePostLoginRoute } from '$config/routes';

	import Button from '$ui/generic/Button.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Stack from '$ui/layout/Stack.svelte';
	import Surface from '$ui/Surface.svelte';

	const register = createMutation(() => signUpMutation());

	let displayName = $state('');
	let email = $state('');
	let companyName = $state('');
	let password = $state('');
	let formError = $state<string | null>(null);

	const session = $derived(page.data.session);
	const authUnavailable = $derived(session.status === 'unavailable');
	const authUnavailableReason = $derived(
		session.status === 'unavailable' ? session.reason : null
	);

	const navigateAfterSignUp = async () => {
		await goto(`${base}${resolvePostLoginRoute([Role.Employer])}`, {
			invalidateAll: true
		});
	};

	const handleSubmit = async (event: SubmitEvent) => {
		event.preventDefault();
		formError = null;

		if (authUnavailable) {
			formError = authUnavailableReason;
			return;
		}

		try {
			await register.mutateAsync({
				body: {
					displayName: companyName ? `${displayName} (${companyName})` : displayName,
					email,
					password,
					role: Role.Employer
				}
			});

			await navigateAfterSignUp();
		} catch (error) {
			formError = getFrontendErrorMessage(error, 'Unable to create an account right now.');
		}
	};
</script>

<svelte:head>
	<title>Register as an Employer | {appConfig.name}</title>
</svelte:head>

<main class="app-content-narrow">
	<Surface tone="subtle" className="p-6 sm:p-8">
		<Stack space="lg">
			<div>
				<p class="text-4xl font-semibold tracking-tight text-app-text sm:text-5xl">
					Create your employer account
				</p>
				<p class="mt-3 max-w-2xl text-base leading-6 text-app-text-muted">
					Discover candidates, manage pipelines, and find the right talent for your
					organisation.
				</p>
			</div>

			{#if authUnavailable}
				<p class="rounded-[var(--app-radius-md)] border border-amber-200 bg-amber-50 px-4 py-3 text-base text-amber-800">
					{authUnavailableReason}
				</p>
			{/if}

			<form class="grid gap-4" onsubmit={handleSubmit}>
				<label class="grid gap-2 text-base text-app-text">
					<span>Your name</span>
					<input
						bind:value={displayName}
						autocomplete="name"
						class="rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/90 px-4 py-3 text-app-text transition placeholder:text-app-text-muted focus:border-brand-accent outline-none"
						required
						type="text"
						placeholder="Jane Smith"
					/>
				</label>

				<label class="grid gap-2 text-base text-app-text">
					<span>Company name</span>
					<input
						bind:value={companyName}
						autocomplete="organization"
						class="rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/90 px-4 py-3 text-app-text transition placeholder:text-app-text-muted focus:border-brand-accent outline-none"
						type="text"
						placeholder="Acme Inc."
					/>
				</label>

				<label class="grid gap-2 text-base text-app-text">
					<span>Work email</span>
					<input
						bind:value={email}
						autocomplete="email"
						class="rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/90 px-4 py-3 text-app-text transition placeholder:text-app-text-muted focus:border-brand-accent outline-none"
						required
						type="email"
						placeholder="name@example.com"
					/>
				</label>

				<label class="grid gap-2 text-base text-app-text">
					<span>Password</span>
					<input
						bind:value={password}
						autocomplete="new-password"
						class="rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/90 px-4 py-3 text-app-text transition placeholder:text-app-text-muted focus:border-brand-accent outline-none"
						required
						type="password"
						minlength={1}
						placeholder="Create a password"
					/>
				</label>

				{#if formError}
					<p class="rounded-[var(--app-radius-md)] border border-rose-200 bg-rose-50 px-4 py-3 text-base text-rose-700">
						{formError}
					</p>
				{/if}

				<Button
					color={UiColor.Brand}
					variant={ActionVariant.Solid}
					size={ActionSize.Large}
					className="mt-2"
					disabled={register.isPending || authUnavailable}
					type="submit"
				>
					{#if register.isPending}Creating account...{:else}Create account{/if}
				</Button>
			</form>

			<p class="text-center text-base text-app-text-muted">
				Already have an account?
				<a
					href={`${base}/sign-in`}
					class="font-medium text-brand-primary transition hover:text-brand-primary-soft"
				>
					Sign in
				</a>
			</p>
		</Stack>
	</Surface>
</main>
