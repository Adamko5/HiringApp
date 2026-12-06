export const profileFormControlClassName = [
	'w-full rounded-[var(--app-radius-md)] border border-app-border-strong bg-white/92 px-4 py-3',
	'text-lg text-app-text shadow-soft transition',
	'placeholder:text-app-text-muted/80',
	'focus:border-brand-accent focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/20'
].join(' ');

export const profileFormTextAreaClassName = `${profileFormControlClassName} min-h-32 resize-y`;

export const profileFormSelectClassName = `${profileFormControlClassName} pr-10`;
