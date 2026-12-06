<script lang="ts">
	import IconBrandGithub from '@tabler/icons-svelte/icons/brand-github';
	import IconBrandLinkedin from '@tabler/icons-svelte/icons/brand-linkedin';
	import IconBrandX from '@tabler/icons-svelte/icons/brand-x';
	import IconMail from '@tabler/icons-svelte/icons/mail';
	import IconPhone from '@tabler/icons-svelte/icons/phone';
	import { base } from '$app/paths';

	import { footerModel, type FooterIconName } from '$ui/footer/footer';
	import AppLogo from '$ui/AppLogo.svelte';
	import AutoGrid from '$ui/layout/AutoGrid.svelte';
	import Stack from '$ui/layout/Stack.svelte';

	interface Props {
		pathname?: string;
	}

	const normalizePathname = (value: string) => value.replace(/\/+$/, '') || '/';

	const extractInternalPathname = (href: string) => {
		if (!href.startsWith('/')) {
			return null;
		}

		const delimiterIndex = href.search(/[?#]/);
		return normalizePathname(delimiterIndex === -1 ? href : href.slice(0, delimiterIndex));
	};

	const toHref = (href: string) => (href.startsWith('/') ? `${base}${href}` : href);

	const isCurrentInternalHref = (href: string, currentPathname: string) => {
		const targetPathname = extractInternalPathname(href);
		return targetPathname !== null && targetPathname === currentPathname;
	};

	let { pathname = '/' }: Props = $props();

	const currentPathname = $derived(normalizePathname(pathname));

	const footerIcons = {
		mail: IconMail,
		phone: IconPhone,
		linkedin: IconBrandLinkedin,
		x: IconBrandX,
		github: IconBrandGithub
	} satisfies Record<FooterIconName, typeof IconMail>;

	const visiblePrimaryAction = $derived(
		isCurrentInternalHref(footerModel.primaryAction.href, currentPathname)
			? null
			: footerModel.primaryAction
	);
	const visibleSecondaryAction = $derived(
		isCurrentInternalHref(footerModel.secondaryAction.href, currentPathname)
			? null
			: footerModel.secondaryAction
	);
	const visibleMetaLinks = $derived(
		footerModel.metaLinks.filter((link) => !isCurrentInternalHref(link.href, currentPathname))
	);
	const currentYear = new Date().getFullYear();
</script>

<footer
	class="mt-[var(--app-space-page-y)] overflow-hidden border-y border-brand-primary-soft/35 bg-[radial-gradient(circle_at_top_left,_rgba(56,189,248,0.22),transparent_28rem),linear-gradient(180deg,_#173863_0%,_#0f2747_100%)] text-app-text-inverse shadow-panel"
>
	<div class="app-layout-content">
		<div class="border-b border-white/10 py-8 sm:py-10">
			<div class="grid gap-10 lg:grid-cols-[minmax(0,1.2fr)_minmax(0,1.5fr)]">
				<Stack space="lg" className="content-start">

					<div>
						<AppLogo inverted={true} />
					</div>

					<p class="max-w-xl text-base leading-7 text-white/74">
						{footerModel.description}
					</p>

					<div class="flex flex-wrap gap-3">
						{#if visiblePrimaryAction}
							<a
								href={toHref(visiblePrimaryAction.href)}
								class="inline-flex items-center justify-center rounded-[var(--app-radius-sm)] bg-white px-4 py-2.5 text-base font-medium text-brand-primary transition hover:bg-app-canvas"
							>
								{visiblePrimaryAction.label}
							</a>
						{/if}

						{#if visibleSecondaryAction}
							<a
								href={toHref(visibleSecondaryAction.href)}
								class="inline-flex items-center justify-center rounded-[var(--app-radius-sm)] border border-white/18 bg-white/6 px-4 py-2.5 text-base font-medium text-white transition hover:bg-white/10"
							>
								{visibleSecondaryAction.label}
							</a>
						{/if}
					</div>
				</Stack>

				<AutoGrid minColumnWidth="12rem" gap="lg">
					{#each footerModel.groups as group (group.title)}
						<Stack space="sm" className="content-start">
							<p class="text-sm font-semibold tracking-[0.18em] text-white/62 uppercase pl-3">
								{group.title}
							</p>

							<Stack space="sm">
								{#each group.links as link (link.label)}
									{#if group.display === 'compact'}
										<a
											href={toHref(link.href)}
											class="inline-flex items-center gap-3 rounded-[var(--app-radius-sm)] border border-transparent px-3 py-2 text-base font-medium text-white/92 transition hover:border-white/10 hover:bg-white/6 hover:text-white"
										>
											<span class="inline-flex h-8 w-8 items-center justify-center rounded-full border border-white/14 bg-white/8 text-white/72">
												{#if link.icon}
													{@const Icon = footerIcons[link.icon]}
													<Icon size={24} stroke={1.8} />
												{/if}
											</span>
											<span>{link.label}</span>
										</a>
									{:else}
										<a
											href={toHref(link.href)}
											class="rounded-[var(--app-radius-sm)] border border-transparent px-3 py-2 transition hover:border-white/10 hover:bg-white/6"
										>
											<div class="text-base font-medium text-white">{link.label}</div>
											{#if link.description}
												<div class="mt-1 text-sm leading-5 text-white/62">
													{link.description}
												</div>
											{/if}
										</a>
									{/if}
								{/each}
							</Stack>
						</Stack>
					{/each}
				</AutoGrid>
			</div>
		</div>

		<div class="py-4">
			<div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
				<p class="text-sm leading-6 text-white/62">
					&copy; {currentYear} HiringApp. {footerModel.note}
				</p>

				{#if visibleMetaLinks.length > 0}
					<div class="flex flex-wrap items-center gap-3">
						{#each visibleMetaLinks as link (link.href)}
							<a
								href={toHref(link.href)}
								class="text-sm font-medium text-white/68 transition hover:text-white"
							>
								{link.label}
							</a>
						{/each}
					</div>
				{/if}
			</div>
		</div>
	</div>
</footer>
