export type AboutHighlight = {
	description: string;
	title: string;
};

export const aboutOverviewHighlights: AboutHighlight[] = [
	{
		title: 'Candidate-first by design',
		description:
			'The product starts from professional profiles, not job posts, so job seekers can present themselves with more structure and control.'
	},
	{
		title: 'Structured discovery for teams',
		description:
			'Employers search and filter profile signals directly instead of relying only on inbound applications.'
	},
	{
		title: 'Built for matching later',
		description:
			'The long-term direction leaves room for stronger ranking, fit evaluation, and AI-assisted workflows without making the early product noisy.'
	}
];

export const candidateHighlights: AboutHighlight[] = [
	{
		title: 'Structured profiles',
		description:
			'Candidates can present skills, experience, goals, and expectations in a cleaner format than a plain resume alone.'
	},
	{
		title: 'Privacy-aware discoverability',
		description:
			'People should be visible to the right employers without giving up control over how much they reveal up front.'
	},
	{
		title: 'Clearer career intent',
		description:
			'Availability, compensation expectations, and work preferences become explicit signals rather than guesswork.'
	},
	{
		title: 'Room for richer profile data',
		description:
			'CV parsing, enrichment, and stronger profile completeness can be layered in over time without changing the core model.'
	}
];

export const employerHighlights: AboutHighlight[] = [
	{
		title: 'Searchable candidate signals',
		description:
			'Employers can work from structured profile data instead of depending entirely on applications or unstructured CV review.'
	},
	{
		title: 'Faster role-fit review',
		description:
			'Skills, experience, and expectations are easier to compare when they are captured consistently.'
	},
	{
		title: 'Lower-noise hiring flow',
		description:
			'The platform is aimed at reducing early-stage hiring chaos by making discovery and filtering more intentional.'
	},
	{
		title: 'Better foundations for matching',
		description:
			'As the product matures, structured data creates a stronger base for ranking, recommendations, and recruiter workflows.'
	}
];
