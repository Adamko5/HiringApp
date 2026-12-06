<script lang="ts">
	import { goto } from '$app/navigation';
	import { base } from '$app/paths';
	import { page } from '$app/state';
	import { createMutation } from '@tanstack/svelte-query';

	import { getFrontendErrorMessage } from '$api/problem';
	import { signInMutation } from '$lib/api/auth';
	import { appConfig } from '$config/app';
	import { routes } from '$config/routes';
	import { resolveAuthorizedRoute } from '$config/routes';

	import Button from '$ui/generic/Button.svelte';
	import { ActionSize, ActionVariant } from '$ui/generic/action';
	import { UiColor } from '$ui/generic/theme';
	import Stack from '$ui/layout/Stack.svelte';
	import Surface from '$ui/Surface.svelte';

	const login = createMutation(() => signInMutation());

	let email = $state('');
	let password = $state('');
	let formError = $state<string | null>(null);

	const nextDestination = $derived(page.url.searchParams.get('next'));
	const wasDeactivated = $derived(page.url.searchParams.get('deactivated') === 'true');
	const session = $derived(page.data.session);
	const authUnavailable = $derived(session.status === 'unavailable');
	const authUnavailableReason = $derived(
		session.status === 'unavailable' ? session.reason : null
	);

	type DeactivationRole = 'candidate' | 'employer';

	const deactivatedRole = $derived(
		(page.url.searchParams.get('deactivatedRole') as DeactivationRole | null) ?? ''
	);

	const deactivatedMessage = $derived.by(() => {
		if (!wasDeactivated) {
			return null;
		}

		if (deactivatedRole === 'employer') {
			return 'Your employer profile has been deactivated and you have been signed out. You can sign in again at any time, but your profile data is no longer visible to candidates through the app.';
		}

		return 'Your candidate profile has been deactivated and you have been signed out. You can sign in again at any time, but your profile data is no longer visible to employers through the app.';
	});

	const navigateAfterSignIn = async (roles: ReadonlyArray<string>) => {
		await goto(`${base}${resolveAuthorizedRoute(roles, nextDestination)}`, {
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
			const user = await login.mutateAsync({
				body: {
					email,
					password
				}
			});

			await navigateAfterSignIn(user.roles);
		} catch (error) {
			formError = getFrontendErrorMessage(error, 'Unable to sign in with those credentials.');
		}
	};
</script>

<svelte:head>
	<title>Sign in | {appConfig.name}</title>
</svelte:head>

<main class="app-content-narrow">
	<Surface tone="subtle" className="p-6 sm:p-8">
		<Stack space="lg">
			<div>
				<p class="text-4xl font-semibold tracking-tight text-app-text sm:text-5xl">Sign in</p>
				<p class="mt-3 max-w-2xl text-base leading-6 text-app-text-muted">
					Single sign-in screen for both candidates and employers. This page now talks
					directly to the generated auth client and starts the session cookie flow.
				</p>
			</div>

			{#if authUnavailable}
				<p class="rounded-[var(--app-radius-md)] border border-amber-200 bg-amber-50 px-4 py-3 text-base text-amber-800">
					{authUnavailableReason}
				</p>
			{/if}

			{#if deactivatedMessage}
				<p class="rounded-[var(--app-radius-md)] border border-amber-200 bg-amber-50 px-4 py-3 text-base text-amber-800">
					{deactivatedMessage}
				</p>
			{/if}

			<form class="grid gap-4" onsubmit={handleSubmit}>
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
						autocomplete="current-password"
						class="rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/90 px-4 py-3 text-app-text transition placeholder:text-app-text-muted focus:border-brand-accent outline-none"
						required
						type="password"
						placeholder="Enter your password"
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
					disabled={login.isPending || authUnavailable}
					type="submit"
				>
					{#if login.isPending}Signing in...{:else}Sign in{/if}
				</Button>
			</form>

			<p class="text-center text-base text-app-text-muted">
				Don&rsquo;t have an account yet?
				<a
					href={`${base}${routes.register}`}
					class="font-medium text-brand-primary transition hover:text-brand-primary-soft"
				>
					Create one
				</a>
			</p>
		</Stack>
	</Surface>
</main>
