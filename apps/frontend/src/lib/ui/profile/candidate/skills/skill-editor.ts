import { searchSkillsSdk, type CandidateSkill } from '$api/candidate';

export type SkillSuggestion = CandidateSkill;

export type SkillEditorState = {
	selectedSkills: CandidateSkill[];
	query: string;
	suggestions: SkillSuggestion[];
	isSearching: boolean;
	searchError: string | null;
};

export const createEmptySkillEditorState = (): SkillEditorState => ({
	selectedSkills: [],
	query: '',
	suggestions: [],
	isSearching: false,
	searchError: null
});

export const createSkillEditorState = (skills: CandidateSkill[]): SkillEditorState => ({
	selectedSkills: [...skills],
	query: '',
	suggestions: [],
	isSearching: false,
	searchError: null
});

let searchAbortController: AbortController | null = null;
let searchDebounceTimer: ReturnType<typeof setTimeout> | null = null;

export const searchSkillsAction = async (
	query: string,
	onResults: (suggestions: SkillSuggestion[]) => void,
	onSearching: (isSearching: boolean) => void,
	onError: (error: string | null) => void
): Promise<void> => {
	if (searchDebounceTimer) {
		clearTimeout(searchDebounceTimer);
	}

	if (searchAbortController) {
		searchAbortController.abort();
	}

	if (query.trim().length < 2) {
		onResults([]);
		onSearching(false);
		onError(null);
		return;
	}

	searchDebounceTimer = setTimeout(async () => {
		onSearching(true);
		onError(null);

		searchAbortController = new AbortController();

		try {
			const { data } = await searchSkillsSdk({
				query: { q: query.trim() },
				signal: searchAbortController.signal,
				throwOnError: true
			});

			onResults(data?.skills ?? []);
			onError(null);
		} catch (error) {
			if (error instanceof DOMException && error.name === 'AbortError') {
				return;
			}

			onResults([]);
			onError('Skill search failed. Please try again.');
		} finally {
			onSearching(false);
		}
	}, 200);
};

export const cleanupSkillSearch = (): void => {
	if (searchDebounceTimer) {
		clearTimeout(searchDebounceTimer);
		searchDebounceTimer = null;
	}

	if (searchAbortController) {
		searchAbortController.abort();
		searchAbortController = null;
	}
};

export const isSkillSelected = (
	state: SkillEditorState,
	skillId: string
): boolean => state.selectedSkills.some((s) => s.id === skillId);

export const addSkill = (state: SkillEditorState, skill: CandidateSkill): SkillEditorState => {
	if (isSkillSelected(state, skill.id)) {
		return state;
	}

	return {
		...state,
		selectedSkills: [...state.selectedSkills, skill],
		query: '',
		suggestions: []
	};
};

export const removeSkill = (state: SkillEditorState, skillId: string): SkillEditorState => ({
	...state,
	selectedSkills: state.selectedSkills.filter((s) => s.id !== skillId)
});
