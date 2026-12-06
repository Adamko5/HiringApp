export const UiColor = {
	Brand: 'brand',
	Neutral: 'neutral',
	Success: 'success',
	Danger: 'danger'
} as const;

export type UiColor = (typeof UiColor)[keyof typeof UiColor];
