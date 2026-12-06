export const SUPPORTED_LANGUAGES = ['en', 'sk'] as const;
export type Language = (typeof SUPPORTED_LANGUAGES)[number];

export const DEFAULT_LANGUAGE: Language = 'en';

export const isSupportedLanguage = (value: string | null | undefined): value is Language =>
	SUPPORTED_LANGUAGES.includes(value as Language);

export interface LanguageInfo {
	code: Language;
	displayName: string;
	flag: string;
	flagLabel: string;
}

export const languageInfo: Record<Language, LanguageInfo> = {
	en: {
		code: 'en',
		displayName: 'English',
		flag: '\u{1F1EC}\u{1F1E7}',
		flagLabel: 'United Kingdom flag'
	},
	sk: {
		code: 'sk',
		displayName: 'Slovenčina',
		flag: '\u{1F1F8}\u{1F1F0}',
		flagLabel: 'Slovakia flag'
	}
};

export const detectLanguage = (
	acceptLanguage: string | null,
	cookieLang: string | null | undefined
): Language => {
	if (isSupportedLanguage(cookieLang)) return cookieLang;

	if (acceptLanguage) {
		const acceptedLanguages = acceptLanguage
			.split(',')
			.map((entry) => {
				const [tag = '', quality = 'q=1'] = entry.trim().split(';');
				const q = quality.trim().startsWith('q=') ? Number(quality.trim().slice(2)) : 1;
				return {
					tag: tag.toLowerCase(),
					quality: Number.isFinite(q) ? q : 0
				};
			})
			.sort((a, b) => b.quality - a.quality);

		for (const { tag } of acceptedLanguages) {
			const baseTag = tag.split('-')[0] ?? '';
			if (isSupportedLanguage(tag)) return tag;
			if (isSupportedLanguage(baseTag)) return baseTag;
		}
	}

	return DEFAULT_LANGUAGE;
};
