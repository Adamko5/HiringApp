import type { CandidateProfileFormState } from '../editor';

export type ProfileStrengthLevel = 'empty' | 'weak' | 'fair' | 'strong' | 'complete';

export type ProfileStrengthTip = {
	key: string;
	label: string;
	met: boolean;
	detail: string;
};

export type ProfileStrengthResult = {
	score: number;
	maxScore: number;
	percent: number;
	level: ProfileStrengthLevel;
	label: string;
	color: string;
	tips: ProfileStrengthTip[];
};

const levelConfig: Record<
	ProfileStrengthLevel,
	{ label: string; color: string; minPercent: number }
> = {
	empty: { label: 'Empty profile', color: 'bg-app-text-muted/30', minPercent: 0 },
	weak: { label: 'Needs work', color: 'bg-rose-400', minPercent: 1 },
	fair: { label: 'Getting there', color: 'bg-amber-400', minPercent: 35 },
	strong: { label: 'Strong profile', color: 'bg-emerald-400', minPercent: 70 },
	complete: { label: 'Complete', color: 'bg-emerald-500', minPercent: 95 }
};

const deriveLevel = (percent: number): ProfileStrengthLevel => {
	const entries = Object.entries(levelConfig) as [ProfileStrengthLevel, typeof levelConfig['empty']][];
	let matched: ProfileStrengthLevel = 'empty';

	for (const [key, config] of entries) {
		if (percent >= config.minPercent) {
			matched = key;
		}
	}

	return matched;
};

export const computeProfileStrength = (form: CandidateProfileFormState): ProfileStrengthResult => {
	const tips: ProfileStrengthTip[] = [];

	// Identity (20 pts): full name + headline + location
	let identityScore = 0;
	const identityMax = 20;

	if (form.fullName.trim().length >= 2) {
		identityScore += 8;
		tips.push({
			key: 'name',
			label: 'Full name set',
			met: true,
			detail: 'A real name helps employers identify you.'
		});
	} else {
		tips.push({
			key: 'name',
			label: 'Add your full name',
			met: false,
			detail: 'Employers search for candidates by name. A complete name builds trust.'
		});
	}

	if (form.headline.trim().length >= 10) {
		identityScore += 6;
		tips.push({
			key: 'headline',
			label: 'Headline written',
			met: true,
			detail: 'Your headline gives a quick professional snapshot.'
		});
	} else {
		tips.push({
			key: 'headline',
			label: 'Write a strong headline',
			met: false,
			detail: 'A 10+ character headline helps employers understand your focus at a glance.'
		});
	}

	if (form.city.trim() || form.countryCode.trim()) {
		identityScore += 6;
		tips.push({
			key: 'location',
			label: 'Location added',
			met: true,
			detail: 'Employers filter by location. Adding yours increases discoverability.'
		});
	} else {
		tips.push({
			key: 'location',
			label: 'Add your location',
			met: false,
			detail: 'Even just a city or country code helps employers find relevant local candidates.'
		});
	}

	// Summary (20 pts)
	let summaryScore = 0;
	const summaryMax = 20;

	if (form.summary.trim().length > 0) {
		summaryScore += 10;
	}

	if (form.summary.trim().length >= 100) {
		summaryScore += 10;
	}

	if (form.summary.trim().length === 0) {
		tips.push({
			key: 'summary',
			label: 'Write a professional summary',
			met: false,
			detail: 'A summary is your chance to tell your story. Aim for at least 100 characters to make an impact.'
		});
	} else if (form.summary.trim().length < 100) {
		tips.push({
			key: 'summary',
			label: 'Expand your summary',
			met: false,
			detail: `You have ${form.summary.trim().length} characters. Try to write at least 100 to give employers a fuller picture.`
		});
	} else {
		tips.push({
			key: 'summary',
			label: 'Summary looks great',
			met: true,
			detail: `Your ${form.summary.trim().length}-character summary gives employers a solid narrative.`
		});
	}

	// Skills (20 pts)
	let skillsScore = 0;
	const skillsMax = 20;

	if (form.skills.length > 0) {
		skillsScore += 8;
	}

	if (form.skills.length >= 5) {
		skillsScore += 6;
	}

	if (form.skills.length >= 10) {
		skillsScore += 6;
	}

	if (form.skills.length === 0) {
		tips.push({
			key: 'skills',
			label: 'Add skills from the catalog',
			met: false,
			detail: 'Skills are the primary matching signal. Start by adding a few key technologies or competencies.'
		});
	} else {
		tips.push({
			key: 'skills',
			label: `${form.skills.length} skill${form.skills.length !== 1 ? 's' : ''} selected`,
			met: form.skills.length >= 5,
			detail:
				form.skills.length >= 5
					? 'A strong set of 5+ skills makes your profile more findable in searches.'
					: 'Try adding at least 5 skills to improve matching and discovery.'
		});
	}

	// Work history (20 pts)
	let historyScore = 0;
	const historyMax = 20;

	const validRoles = form.previousRoles.filter(
		(r) => r.companyName.trim() || r.jobTitle.trim()
	);

	if (validRoles.length > 0) {
		historyScore += 6;
	}

	if (validRoles.length >= 2) {
		historyScore += 4;
	}

	const rolesWithDescription = validRoles.filter((r) => (r.description?.trim().length ?? 0) >= 20);
	if (rolesWithDescription.length > 0) {
		historyScore += 6;
	}

	const rolesWithSkills = validRoles.filter((r) => r.skills.length > 0);
	if (rolesWithSkills.length > 0) {
		historyScore += 4;
	}

	if (validRoles.length === 0) {
		tips.push({
			key: 'history',
			label: 'Add your work history',
			met: false,
			detail: 'Previous roles show your career trajectory. Start with your most recent position.'
		});
	} else if (validRoles.length < 2) {
		tips.push({
			key: 'history',
			label: 'Add more roles',
			met: false,
			detail: 'Adding 2+ roles gives employers a better sense of your career progression.'
		});
	} else {
		tips.push({
			key: 'history',
			label: `${validRoles.length} role${validRoles.length !== 1 ? 's' : ''} recorded`,
			met: rolesWithDescription.length >= validRoles.length / 2,
			detail:
				rolesWithDescription.length < validRoles.length
					? 'Add descriptions to each role to explain your responsibilities and impact.'
					: 'All roles have descriptions — well done.'
		});
	}

	// Settings (20 pts)
	let settingsScore = 0;
	const settingsMax = 20;

	if (form.availabilityStatus !== 'NOT_LOOKING') {
		settingsScore += 6;
	}

	if (form.profileVisibility !== 'PRIVATE') {
		settingsScore += 6;
	}

	if (form.allowDirectMessages) {
		settingsScore += 4;
	}

	if (form.discoverable) {
		settingsScore += 4;
	}

	const hasClosedSettings = form.availabilityStatus === 'NOT_LOOKING' || form.profileVisibility === 'PRIVATE';
	if (hasClosedSettings) {
		tips.push({
			key: 'visibility',
			label: 'Adjust visibility settings',
			met: false,
			detail:
				form.availabilityStatus === 'NOT_LOOKING'
					? 'Setting availability to "Actively looking" or "Open to offers" signals readiness to employers.'
					: 'Setting visibility to "Public" or "Limited" helps employers find and contact you.'
		});
	} else {
		tips.push({
			key: 'visibility',
			label: 'Visibility is well configured',
			met: true,
			detail: `Status: ${form.availabilityStatus}. Visibility: ${form.profileVisibility}. DMs: ${form.allowDirectMessages ? 'enabled' : 'disabled'}.`
		});
	}

	const totalScore = identityScore + summaryScore + skillsScore + historyScore + settingsScore;
	const maxScore = identityMax + summaryMax + skillsMax + historyMax + settingsMax;
	const percent = Math.round((totalScore / maxScore) * 100);
	const level = deriveLevel(percent);
	const { label, color } = levelConfig[level];

	return { score: totalScore, maxScore, percent, level, label, color, tips };
};
