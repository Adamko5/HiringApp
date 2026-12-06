import { UiColor, type UiColor as UiColorValue } from './theme';

export const ActionVariant = {
	Solid: 'solid',
	Outline: 'outline',
	Ghost: 'ghost'
} as const;

export type ActionVariant = (typeof ActionVariant)[keyof typeof ActionVariant];

export const ActionSize = {
	Small: 'small',
	Medium: 'medium',
	Large: 'large',
	Icon: 'icon'
} as const;

export type ActionSize = (typeof ActionSize)[keyof typeof ActionSize];

export const ActionWidth = {
	Auto: 'auto',
	Full: 'full'
} as const;

export type ActionWidth = (typeof ActionWidth)[keyof typeof ActionWidth];

type ActionClassNameInput = {
	className?: string;
	color?: UiColorValue;
	disabled?: boolean;
	size?: ActionSize;
	variant?: ActionVariant;
	width?: ActionWidth;
};

const actionBaseClassName = [
	'inline-flex cursor-pointer items-center justify-center gap-2 whitespace-nowrap',
	'rounded-[var(--app-radius-md)] font-medium transition',
	'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-accent/35 focus-visible:ring-offset-2'
].join(' ');

const actionColorVariantClassNames: Record<ActionVariant, Record<UiColorValue, string>> = {
	solid: {
		brand:
			'border border-transparent bg-brand-primary text-app-text-inverse hover:bg-brand-primary-soft',
		neutral:
			'border border-transparent bg-app-text text-app-text-inverse hover:bg-slate-700',
		success: 'border border-transparent bg-emerald-600 text-white hover:bg-emerald-700',
		danger: 'border border-transparent bg-rose-600 text-white hover:bg-rose-700'
	},
	outline: {
		brand: 'border border-brand-primary/20 bg-white/88 text-brand-primary hover:bg-sky-100',
		neutral:
			'border border-app-border-soft bg-white/76 text-app-text-muted hover:bg-app-surface hover:bg-sky-100',
		success: 'border border-emerald-200 bg-white/88 text-emerald-700 hover:bg-emerald-50',
		danger: 'border border-rose-200 bg-white/88 text-rose-700 hover:bg-rose-50'
	},
	ghost: {
		brand: 'border border-transparent bg-transparent text-brand-primary hover:bg-sky-50',
		neutral:
			'border border-transparent bg-transparent text-app-text-muted hover:bg-app-canvas-strong hover:text-app-text',
		success: 'border border-transparent bg-transparent text-emerald-700 hover:bg-emerald-50',
		danger: 'border border-transparent bg-transparent text-rose-700 hover:bg-rose-50'
	}
};

const disabledActionColorVariantClassNames: Record<
	ActionVariant,
	Record<UiColorValue, string>
> = {
	solid: {
		brand: 'bg-brand-primary-soft/55',
		neutral: 'bg-slate-500/60',
		success: 'bg-emerald-300',
		danger: 'bg-rose-300'
	},
	outline: {
		brand: 'opacity-65',
		neutral: 'opacity-65',
		success: 'opacity-65',
		danger: 'opacity-65'
	},
	ghost: {
		brand: 'opacity-65',
		neutral: 'opacity-65',
		success: 'opacity-65',
		danger: 'opacity-65'
	}
};

const actionSizeClassNames: Record<ActionSize, string> = {
	small: 'px-3 py-2 text-base',
	medium: 'px-4 py-2.5 text-base',
	large: 'px-4 py-3 text-base',
	icon: 'h-11 w-11 p-0 text-base'
};

const actionWidthClassNames: Record<ActionWidth, string> = {
	auto: '',
	full: 'w-full'
};

const joinClassNames = (...classNames: Array<string | null | undefined | false>) =>
	classNames.filter(Boolean).join(' ');

export const buildActionClassName = ({
	color = UiColor.Neutral,
	variant = ActionVariant.Outline,
	size = ActionSize.Medium,
	width = ActionWidth.Auto,
	disabled = false,
	className = ''
}: ActionClassNameInput = {}) =>
	joinClassNames(
		actionBaseClassName,
		actionColorVariantClassNames[variant][color],
		actionSizeClassNames[size],
		actionWidthClassNames[width],
		disabled && 'cursor-not-allowed',
		disabled && disabledActionColorVariantClassNames[variant][color],
		className
	);
